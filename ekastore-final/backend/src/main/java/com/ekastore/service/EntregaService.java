
package com.ekastore.service;

import com.ekastore.dto.EntregaRequest;
import com.ekastore.model.Entrega;
import com.ekastore.model.Pedido;
import com.ekastore.repository.EntregaRepository;
import com.ekastore.repository.PedidoRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;

@Service
public class EntregaService {

    private static final ZoneId ZONA = ZoneId.of("America/Lima");

    private final EntregaRepository entregas;
    private final PedidoRepository pedidos;
    private final PedidoService pedidoService;

    public EntregaService(
            EntregaRepository entregas,
            PedidoRepository pedidos,
            PedidoService pedidoService) {

        this.entregas = entregas;
        this.pedidos = pedidos;
        this.pedidoService = pedidoService;
    }

    @Transactional(readOnly = true)
    public List<Entrega> listar() {
        return entregas.findAll();
    }

    @Transactional
    public Entrega programar(EntregaRequest datos) {

        String numero = datos.nroPedido().trim();

        Pedido pedido = pedidos.buscarParaActualizar(numero)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "El pedido no existe"));

        if (!"ENTREGA_LOCAL".equals(pedido.getModalidadEntrega())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El pedido no corresponde a entrega local");
        }

        if (!"PENDIENTE".equals(pedido.getEstado())
                && !"EN_PROCESO".equals(pedido.getEstado())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "El pedido no está disponible para programar entrega");
        }

        if (entregas.existsByNroPedido(numero)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Este pedido ya tiene una entrega registrada");
        }

        LocalDate fecha = datos.fecha() == null
                ? LocalDate.now(ZONA)
                : datos.fecha();

        if (fecha.isBefore(LocalDate.now(ZONA))) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "No se puede programar una fecha pasada");
        }

        Entrega entrega = new Entrega(
                generarCodigo(),
                numero,
                fecha,
                datos.lugar().trim(),
                "PROGRAMADA");

        return entregas.save(entrega);
    }

    @Transactional
    public Entrega confirmar(String nroEntrega) {

        Entrega entrega = entregas.findById(nroEntrega)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "La entrega no existe"));

        Pedido pedido = pedidos.buscarParaActualizar(entrega.getNroPedido())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "El pedido no existe"));

        if (!"ENTREGA_LOCAL".equals(pedido.getModalidadEntrega())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El pedido no corresponde a entrega local");
        }

        if (!"EN_PROCESO".equals(pedido.getEstado())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "El pedido debe estar EN_PROCESO");
        }

        // PedidoService conserva las reglas de inventario.
        pedidoService.cambiarEstado(
                pedido.getNroPedido(),
                "ENTREGADO");

        entrega.setEstado("CONFIRMADA");

        return entregas.save(entrega);
    }

    private String generarCodigo() {
        return "L" + UUID.randomUUID()
                .toString()
                .replace("-", "")
                .substring(0, 9)
                .toUpperCase();
    }
}
