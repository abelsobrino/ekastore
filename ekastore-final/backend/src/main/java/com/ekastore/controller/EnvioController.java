
package com.ekastore.controller;

import com.ekastore.dto.EnvioRequest;
import com.ekastore.dto.SeguimientoRequest;
import com.ekastore.model.Envio;
import com.ekastore.service.EnvioService;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/envios")
public class EnvioController {

    private final EnvioService envioService;

    public EnvioController(EnvioService envioService) {
        this.envioService = envioService;
    }

    @GetMapping
    public List<Envio> listar() {
        return envioService.listar();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Envio registrar(@Valid @RequestBody EnvioRequest datos) {
        return envioService.registrar(datos);
    }

    @PutMapping("/{nroEnvio}/seguimiento")
    public Envio actualizarSeguimiento(
            @PathVariable String nroEnvio,
            @Valid @RequestBody SeguimientoRequest datos) {

        return envioService.actualizarSeguimiento(
                nroEnvio,
                datos.codigoSeguimiento());
    }

    @PostMapping("/{nroEnvio}/confirmar-recepcion")
    public Envio confirmarRecepcion(@PathVariable String nroEnvio) {
        return envioService.confirmarRecepcion(nroEnvio);
    }
}
