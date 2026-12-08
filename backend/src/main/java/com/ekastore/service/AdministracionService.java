package com.ekastore.service;
import com.ekastore.dto.AdministracionRequest;
import com.ekastore.dto.MovimientoInventarioRequest;
import com.ekastore.model.*;
import com.ekastore.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.*;

@Service
public class AdministracionService {
    private final ProveedorRepository proveedores;
    private final ReabastecimientoRepository reposiciones;
    private final MovimientoCuentaRepository cuentas;
    private final PromocionRepository promociones;
    private final ProductoRepository productos;
    private final PagoRepository pagos;
    private final PedidoRepository pedidos;
    private final InventarioService inventario;
    public AdministracionService(ProveedorRepository proveedores, ReabastecimientoRepository reposiciones,
        MovimientoCuentaRepository cuentas, PromocionRepository promociones, ProductoRepository productos,
        PagoRepository pagos, PedidoRepository pedidos, InventarioService inventario) {
        this.proveedores=proveedores; this.reposiciones=reposiciones; this.cuentas=cuentas;
        this.promociones=promociones; this.productos=productos; this.pagos=pagos; this.pedidos=pedidos; this.inventario=inventario;
    }
    private static String id() { return UUID.randomUUID().toString(); }
    private static LocalDate hoy() { return LocalDate.now(ZoneId.of("America/Lima")); }
    private static ResponseStatusException invalido(String mensaje) { return new ResponseStatusException(HttpStatus.BAD_REQUEST,mensaje); }
    private static ResponseStatusException noExiste(String mensaje) { return new ResponseStatusException(HttpStatus.NOT_FOUND,mensaje); }
    @Transactional(readOnly=true)
    public List<Proveedor> proveedores() { return proveedores.findAll().stream().sorted(Comparator.comparing(p->p.nombre)).toList(); }
    @Transactional
    public Proveedor guardarProveedor(String codigo, AdministracionRequest.Proveedor datos) {
        Proveedor p = codigo==null ? new Proveedor() : proveedores.findById(codigo).orElseThrow(()->noExiste("Proveedor no encontrado"));
        if(codigo==null) p.id=id();
        p.nombre=datos.nombre().trim(); p.telefono=datos.telefono(); p.email=datos.email();
        return proveedores.save(p);
    }
    @Transactional(readOnly=true)
    public List<Reabastecimiento> reposiciones() { return reposiciones.findAll().stream().sorted(Comparator.comparing((Reabastecimiento x)->x.fecha).reversed()).toList(); }
    @Transactional
    public Reabastecimiento reabastecer(AdministracionRequest.Reabastecimiento datos) {
        if (!proveedores.existsById(datos.proveedorId())) throw noExiste("Proveedor no encontrado");
        if (!productos.existsById(datos.codigoProducto())) throw noExiste("Producto no encontrado");
        Reabastecimiento r=new Reabastecimiento(); r.id=id(); r.proveedorId=datos.proveedorId();
        r.codigoProducto=datos.codigoProducto(); r.fecha=hoy(); r.cantidad=datos.cantidad(); r.costoUnitario=datos.costoUnitario();
        inventario.registrarMovimiento(r.codigoProducto,new MovimientoInventarioRequest("ENTRADA",r.cantidad,"Compra a proveedor "+r.id,null));
        return reposiciones.save(r);
    }
    @Transactional
    public MovimientoCuenta registrarCuenta(AdministracionRequest.Cuenta datos) {
        if(datos.fecha().isAfter(hoy())) throw invalido("La fecha no puede ser futura");
        MovimientoCuenta c=new MovimientoCuenta(); c.id=id(); c.fecha=datos.fecha(); c.tipo=datos.tipo(); c.concepto=datos.concepto().trim(); c.monto=datos.monto();
        return cuentas.save(c);
    }
    public record RegistroCuenta(String id, LocalDate fecha, String tipo, String concepto, BigDecimal monto, String origen, java.time.Instant registradoEn) {}
    @Transactional(readOnly=true)
    public List<RegistroCuenta> movimientos() {
        List<RegistroCuenta> registros=new ArrayList<>();
        cuentas.findAll().forEach(c->registros.add(new RegistroCuenta(c.id,c.fecha,c.tipo,c.concepto,c.monto,"MANUAL",c.getRegistradoEn())));
        pagos.findAll().forEach(p->registros.add(new RegistroCuenta(p.getNroPago(),p.getFecha(),"INGRESO","Pago pedido "+p.getNroPedido(),p.getMonto(),"PAGO",p.getRegistradoEn())));
        reposiciones.findAll().forEach(r->registros.add(new RegistroCuenta(r.id,r.fecha,"EGRESO","Compra producto "+r.codigoProducto,r.costoUnitario.multiply(BigDecimal.valueOf(r.cantidad)),"REABASTECIMIENTO",r.getRegistradoEn())));
        registros.sort(Comparator.comparing(RegistroCuenta::fecha).reversed().thenComparing(RegistroCuenta::registradoEn, Comparator.nullsLast(Comparator.reverseOrder())).thenComparing(RegistroCuenta::id));
        return registros;
    }
    @Transactional(readOnly=true)
    public List<Promocion> promociones() { return promociones.findAll().stream().sorted(Comparator.comparing((Promocion p)->p.inicio).reversed()).toList(); }
    @Transactional
    public Promocion guardarPromocion(String codigo, AdministracionRequest.Promocion datos) {
        if(datos.fin().isBefore(datos.inicio())) throw invalido("La fecha final debe ser igual o posterior a la inicial");
        if(!productos.existsById(datos.codigoProducto())) throw noExiste("Producto no encontrado");
        Promocion p=codigo==null?new Promocion():promociones.findById(codigo).orElseThrow(()->noExiste("Promoción no encontrada"));
        if(codigo==null) p.id=id();
        p.codigoProducto=datos.codigoProducto(); p.nombre=datos.nombre().trim(); p.descuento=datos.descuento();
        p.inicio=datos.inicio(); p.fin=datos.fin(); p.activa=datos.activa();
        return promociones.save(p);
    }
    public record Reporte(long pedidos, long entregados, BigDecimal ventas, BigDecimal ingresos, BigDecimal egresos, BigDecimal saldo,
        List<InventarioService.InventarioResumen> existencias, List<RegistroCuenta> movimientos) {}
    @Transactional(readOnly=true)
    public Reporte reporte(LocalDate desde, LocalDate hasta) {
        if(desde.isAfter(hasta)) throw invalido("Intervalo de fechas inválido");
        var lista=pedidos.findAll().stream().filter(p->enPeriodo(p.getFecha(),desde,hasta)).toList();
        var registros=movimientos().stream().filter(m->enPeriodo(m.fecha(),desde,hasta)).toList();
        BigDecimal ingresos=total(registros,"INGRESO"), egresos=total(registros,"EGRESO");
        return new Reporte(lista.size(),lista.stream().filter(p->"ENTREGADO".equals(p.getEstado())).count(),
            lista.stream().map(Pedido::getTotal).reduce(BigDecimal.ZERO,BigDecimal::add),ingresos,egresos,ingresos.subtract(egresos),inventario.listar(),registros);
    }
    static boolean enPeriodo(LocalDate fecha,LocalDate desde,LocalDate hasta) {return !fecha.isBefore(desde)&&!fecha.isAfter(hasta);}
    static BigDecimal total(List<RegistroCuenta> registros,String tipo) {return registros.stream().filter(m->tipo.equals(m.tipo())).map(RegistroCuenta::monto).reduce(BigDecimal.ZERO,BigDecimal::add);}
}
