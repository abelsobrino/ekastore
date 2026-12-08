package com.ekastore.controller;
import com.ekastore.dto.AdministracionRequest;
import com.ekastore.service.AdministracionService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
@RestController
@RequestMapping("/api")
public class AdministracionController {
    private final AdministracionService servicio;
    public AdministracionController(AdministracionService servicio) {this.servicio=servicio;}
    @GetMapping("/proveedores") public Object proveedores(){return servicio.proveedores();}
    @PostMapping("/proveedores") public Object crearProveedor(@Valid @RequestBody AdministracionRequest.Proveedor d){return servicio.guardarProveedor(null,d);}
    @PutMapping("/proveedores/{id}") public Object editarProveedor(@PathVariable String id,@Valid @RequestBody AdministracionRequest.Proveedor d){return servicio.guardarProveedor(id,d);}
    @GetMapping("/reabastecimientos") public Object reposiciones(){return servicio.reposiciones();}
    @PostMapping("/reabastecimientos") public Object reabastecer(@Valid @RequestBody AdministracionRequest.Reabastecimiento d){return servicio.reabastecer(d);}
    @GetMapping("/cuentas") public Object cuentas(){return servicio.movimientos();}
    @PostMapping("/cuentas") public Object registrarCuenta(@Valid @RequestBody AdministracionRequest.Cuenta d){return servicio.registrarCuenta(d);}
    @GetMapping("/promociones") public Object promociones(){return servicio.promociones();}
    @PostMapping("/promociones") public Object crearPromocion(@Valid @RequestBody AdministracionRequest.Promocion d){return servicio.guardarPromocion(null,d);}
    @PutMapping("/promociones/{id}") public Object editarPromocion(@PathVariable String id,@Valid @RequestBody AdministracionRequest.Promocion d){return servicio.guardarPromocion(id,d);}
    @GetMapping("/reportes") public Object reporte(@RequestParam LocalDate desde,@RequestParam LocalDate hasta){return servicio.reporte(desde,hasta);}
}
