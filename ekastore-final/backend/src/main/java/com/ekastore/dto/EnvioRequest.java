
package com.ekastore.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record EnvioRequest(
        @NotBlank String nroPedido,
        @Size(max = 50) String agencia,
        @Size(max = 50) String codigoSeguimiento) {
}
