package com.ekastore.service;

import com.ekastore.dto.AdministracionRequest;
import com.ekastore.dto.MovimientoInventarioRequest;
import com.ekastore.model.*;
import com.ekastore.repository.*;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

class AdministracionServiceTest {
    final ProveedorRepository proveedores = mock(ProveedorRepository.class);
    final ReabastecimientoRepository compras = mock(ReabastecimientoRepository.class);
    final MovimientoCuentaRepository cuentas = mock(MovimientoCuentaRepository.class);
    final PromocionRepository promociones = mock(PromocionRepository.class);
    final ProductoRepository productos = mock(ProductoRepository.class);
    final PagoRepository pagos = mock(PagoRepository.class);
    final PedidoRepository pedidos = mock(PedidoRepository.class);
    final InventarioService inventario = mock(InventarioService.class);
    final AdministracionService servicio = new AdministracionService(proveedores, compras, cuentas, promociones, productos, pagos, pedidos, inventario);
    @Test void proveedorSeRegistra() {
        when(proveedores.save(any(Proveedor.class))).thenAnswer(i -> i.getArgument(0));
        var p = servicio.guardarProveedor(null, new AdministracionRequest.Proveedor(" Natura ", "", ""));
        assertEquals("Natura", p.nombre); assertNotNull(p.id);
    }
    @Test void reabastecimientoRegistraEntrada() {
        when(proveedores.existsById("PV1")).thenReturn(true);
        when(productos.existsById("P001")).thenReturn(true);
        when(compras.save(any(Reabastecimiento.class))).thenAnswer(i -> i.getArgument(0));
        var compra = servicio.reabastecer(new AdministracionRequest.Reabastecimiento("PV1", "P001", 4, new BigDecimal("10")));
        verify(inventario).registrarMovimiento(eq("P001"), argThat(m -> m.cantidad() == 4 && m.tipo().equals("ENTRADA")));
        assertEquals(4, compra.cantidad);
    }
    @Test void reabastecimientoSinProveedorSeRechaza() {
        assertThrows(ResponseStatusException.class, () -> servicio.reabastecer(new AdministracionRequest.Reabastecimiento("PV1", "P001", 4, BigDecimal.TEN)));
        verifyNoInteractions(compras, inventario);
    }
    @Test void promocionConFechasInvalidasSeRechaza() {
        var hoy = LocalDate.now();
        assertThrows(ResponseStatusException.class, () -> servicio.guardarPromocion(null, new AdministracionRequest.Promocion("P001", "Oferta", BigDecimal.TEN, hoy, hoy.minusDays(1), true)));
        verifyNoInteractions(promociones);
    }
    @Test void reporteSumaPagosYComprasSinDuplicar() {
        LocalDate fecha = LocalDate.of(2026, 1, 1);
        Pago p = new Pago(); p.setNroPago("PG1"); p.setFecha(fecha); p.setMonto(new BigDecimal("100"));
        Reabastecimiento r = new Reabastecimiento(); r.id="R1";r.fecha=fecha;r.cantidad=3;r.costoUnitario=BigDecimal.TEN;
        when(pagos.findAll()).thenReturn(List.of(p)); when(compras.findAll()).thenReturn(List.of(r));
        var reporte = servicio.reporte(fecha, fecha);
        assertEquals(0, new BigDecimal("70").compareTo(reporte.saldo()));
        assertEquals(2, reporte.movimientos().size());
    }
    @Test void periodoInvertidoSeRechaza() {
        var hoy = LocalDate.now();
        assertThrows(ResponseStatusException.class, () -> servicio.reporte(hoy, hoy.minusDays(1)));
    }
    @Test void movimientosDelMismoDiaOrdenadosPorHora() {
        LocalDate fecha = LocalDate.of(2026, 12, 8);
        Pago anterior = mock(Pago.class);
        Pago reciente = mock(Pago.class);
        when(anterior.getFecha()).thenReturn(fecha);
        when(reciente.getFecha()).thenReturn(fecha);
        when(anterior.getNroPago()).thenReturn("A");
        when(reciente.getNroPago()).thenReturn("Z");
        when(anterior.getRegistradoEn()).thenReturn(java.time.Instant.parse("2026-12-08T10:00:00Z"));
        when(reciente.getRegistradoEn()).thenReturn(java.time.Instant.parse("2026-12-08T11:00:00Z"));
        when(pagos.findAll()).thenReturn(List.of(anterior, reciente));
        assertEquals("Z", servicio.movimientos().get(0).id());
    }
}
