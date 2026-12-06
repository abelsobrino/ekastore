
package com.ekastore.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SeguimientoRequest(
        @NotBlank(message = "Ingresa el código de seguimiento") @Size(max = 50, message = "Máximo 50 caracteres") String codigoSeguimiento) {
}
