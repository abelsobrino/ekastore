
package com.ekastore.service;

import com.ekastore.dto.EnvioRequest;
import com.ekastore.model.Envio;
import com.ekastore.model.Pedido;
import com.ekastore.repository.EnvioRepository;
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
public class EnvioService {

    private static final ZoneId ZONA = ZoneId.of("America/Lima");

    private final EnvioRepository envios;
    private final PedidoRepository pedidos;
    private final PedidoService pedidoService;

    public EnvioService(
            EnvioRepository envios,
            PedidoRepository pedidos,
            PedidoService pedidoService) {

        this.envios = envios;
        this.pedidos = pedidos;
        this.pedidoService = pedidoService;
    }

    @Transactional(readOnly = true)
    public List<Envio> listar() {
        return envios.findAll();
    }

    @Transactional
    public Envio registrar(EnvioRequest datos) {

        String numero = datos.nroPedido().trim();

        Pedido pedido = pedidos.buscarParaActualizar(numero)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "El pedido no existe"));

        if (!"ENVIO_NACIONAL".equals(pedido.getModalidadEntrega())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El pedido no corresponde a envío nacional");
        }

        if (!"EN_PROCESO".equals(pedido.getEstado())
                && !"ENVIADO".equals(pedido.getEstado())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "El pedido debe estar en proceso o enviado");
        }

        if (envios.existsByNroPedido(numero)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Este pedido ya tiene un envío registrado");
        }

        String agencia = datos.agencia() == null
                || datos.agencia().isBlank()
                        ? "SHALOM"
                        : datos.agencia().trim();

        String seguimiento = datos.codigoSeguimiento();

        if (seguimiento != null) {
            seguimiento = seguimiento.trim();
            if (seguimiento.isEmpty()) {
                seguimiento = null;
            }
        }

        Envio envio = new Envio(
                generarCodigo(),
                numero,
                LocalDate.now(ZONA),
                agencia,
                seguimiento,
                "ENVIADO");

        // Reutilizamos las reglas existentes del pedido.
        if ("EN_PROCESO".equals(pedido.getEstado())) {
            pedidoService.cambiarEstado(numero, "ENVIADO");
        }

        return envios.save(envio);
    }

    @Transactional
    public Envio actualizarSeguimiento(
            String nroEnvio,
            String codigoSeguimiento) {

        Envio envio = envios.findById(nroEnvio)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "El envío no existe"));

        if ("ENTREGADO".equals(envio.getEstado())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "No se puede modificar un envío entregado");
        }

        if (codigoSeguimiento == null
                || codigoSeguimiento.isBlank()
                || codigoSeguimiento.trim().length() > 50) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Código de seguimiento inválido");
        }

        envio.setCodigoSeguimiento(codigoSeguimiento.trim());

        return envios.save(envio);
    }

    @Transactional
    public Envio confirmarRecepcion(String nroEnvio) {

        Envio envio = envios.findById(nroEnvio)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "El envío no existe"));

        Pedido pedido = pedidos.buscarParaActualizar(envio.getNroPedido())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "El pedido no existe"));

        if (!"ENVIADO".equals(pedido.getEstado())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "El pedido debe estar enviado");
        }

        pedidoService.cambiarEstado(
                pedido.getNroPedido(),
                "ENTREGADO");

        envio.setEstado("ENTREGADO");

        return envios.save(envio);
    }

    private String generarCodigo() {
        return "E" + UUID.randomUUID()
                .toString()
                .replace("-", "")
                .substring(0, 9)
                .toUpperCase();
    }
}
