
package com.ekastore.controller;

import com.ekastore.dto.EntregaRequest;
import com.ekastore.model.Entrega;
import com.ekastore.service.EntregaService;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/entregas")
public class EntregaController {

    private final EntregaService entregaService;

    public EntregaController(EntregaService entregaService) {
        this.entregaService = entregaService;
    }

    @GetMapping
    public List<Entrega> listar() {
        return entregaService.listar();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Entrega programar(@Valid @RequestBody EntregaRequest datos) {
        return entregaService.programar(datos);
    }

    @PostMapping("/{nroEntrega}/confirmar")
    public Entrega confirmar(@PathVariable String nroEntrega) {
        return entregaService.confirmar(nroEntrega);
    }
}
