package com.ekastore.service;

import com.ekastore.dto.*;
import com.ekastore.model.*;
import com.ekastore.repository.*;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;
import java.math.BigDecimal;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

class ReglasNegocioTest {
    final ProductoRepository productos = mock(ProductoRepository.class);
    final InventarioRepository stocks = mock(InventarioRepository.class);
    final MovimientoInventarioRepository movimientos = mock(MovimientoInventarioRepository.class);
    final PedidoRepository pedidos = mock(PedidoRepository.class);
    final PagoRepository pagos = mock(PagoRepository.class);
    final ClienteRepository clientes = mock(ClienteRepository.class);
    final InventarioService inventario = new InventarioService(stocks, movimientos, productos);
    final PagoService pagoService = new PagoService(pagos, pedidos);
    final PedidoService pedidoService = new PedidoService(pedidos, mock(DetallePedidoRepository.class), clientes, productos, stocks, movimientos);
    Inventario stock() {
        Inventario i = new Inventario("P001");
        i.setCantidad(5);
        when(productos.existsById("P001")).thenReturn(true);
        when(stocks.buscarParaActualizar("P001")).thenReturn(Optional.of(i));
        return i;
    }
    Pedido pedido() {
        Pedido p = new Pedido();
        p.setNroPedido("PE1"); p.setTotal(new BigDecimal("100")); p.setEstado("EN_PROCESO");
        p.setModalidadEntrega("ENTREGA_LOCAL");
        when(pedidos.buscarParaActualizar("PE1")).thenReturn(Optional.of(p));
        return p;
    }
    @Test void entradaAumentaStock() {
        Inventario i = stock();
        inventario.registrarMovimiento("P001", new MovimientoInventarioRequest("ENTRADA", 3, "Compra", null));
        assertEquals(8, i.getCantidad()); verify(movimientos).save(any(MovimientoInventario.class));
    }
    @Test void salidaReduceStock() {
        Inventario i = stock();
        inventario.registrarMovimiento("P001", new MovimientoInventarioRequest("SALIDA", 2, "Venta", null));
        assertEquals(3, i.getCantidad());
    }
    @Test void salidaSinStockSeRechaza() {
        Inventario i = stock();
        assertThrows(ResponseStatusException.class, () -> inventario.registrarMovimiento("P001", new MovimientoInventarioRequest("SALIDA", 6, "", null)));
        assertEquals(5, i.getCantidad()); verifyNoInteractions(movimientos);
    }
    @Test void cantidadNegativaSeRechaza() {
        stock();
        assertThrows(ResponseStatusException.class, () -> inventario.registrarMovimiento("P001", new MovimientoInventarioRequest("ENTRADA", -1, "", null)));
        verifyNoInteractions(movimientos);
    }
    @Test void pagoParcial() {
        Pedido p = pedido();
        when(pagos.findByNroPedidoOrderByFechaDesc("PE1")).thenReturn(List.of());
        pagoService.registrar(new PagoRequest("PE1", new BigDecimal("40"), "YAPE"));
        assertEquals("PARCIAL", p.getEstadoPago()); verify(pagos).save(any(Pago.class));
    }
    @Test void pagoCompleto() {
        Pedido p = pedido();
        when(pagos.findByNroPedidoOrderByFechaDesc("PE1")).thenReturn(List.of());
        pagoService.registrar(new PagoRequest("PE1", new BigDecimal("100"), "YAPE"));
        assertEquals("PAGADO", p.getEstadoPago());
    }
    @Test void sobrepagoSeRechaza() {
        pedido();
        when(pagos.findByNroPedidoOrderByFechaDesc("PE1")).thenReturn(List.of());
        assertThrows(ResponseStatusException.class, () -> pagoService.registrar(new PagoRequest("PE1", new BigDecimal("101"), "YAPE")));
        verify(pagos, never()).save(any(Pago.class));
    }
    @Test void pedidoSinClienteSeRechaza() {
        assertThrows(ResponseStatusException.class, () -> pedidoService.registrar(new PedidoRequest("12345678", "ENTREGA_LOCAL", List.of(new PedidoRequest.Linea("P001", 1)))));
        verifyNoInteractions(pedidos);
    }
    @Test void pedidoSinProductoSeRechaza() {
        when(clientes.existsById("12345678")).thenReturn(true);
        assertThrows(ResponseStatusException.class, () -> pedidoService.registrar(new PedidoRequest("12345678", "ENTREGA_LOCAL", List.of(new PedidoRequest.Linea("P001", 1)))));
        verifyNoInteractions(pedidos);
    }
    @Test void envioDePedidoLocalSeRechaza() {
        pedido();
        EnvioRepository envios = mock(EnvioRepository.class);
        assertThrows(ResponseStatusException.class, () -> new EnvioService(envios, pedidos, pedidoService).registrar(new EnvioRequest("PE1", "SHALOM", "ABC")));
        verifyNoInteractions(envios);
    }
    @Test void entregaDePedidoNacionalSeRechaza() {
        pedido().setModalidadEntrega("ENVIO_NACIONAL");
        EntregaRepository entregas = mock(EntregaRepository.class);
        assertThrows(ResponseStatusException.class, () -> new EntregaService(entregas, pedidos, pedidoService).programar(new EntregaRequest("PE1", java.time.LocalDate.now(), "Lima")));
        verifyNoInteractions(entregas);
    }
}
