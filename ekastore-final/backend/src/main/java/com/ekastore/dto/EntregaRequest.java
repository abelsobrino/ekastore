
package com.ekastore.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record EntregaRequest(
        @NotBlank String nroPedido,
        LocalDate fecha,
        @NotBlank @Size(max = 100) String lugar) {
}
