package com.ekastore.dto;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
public final class AdministracionRequest {
    private AdministracionRequest() {}
    public record Proveedor(@NotBlank @Size(max=100) String nombre, @Size(max=30) String telefono, @Email @Size(max=100) String email) {}
    public record Reabastecimiento(@NotBlank String proveedorId, @NotBlank String codigoProducto, @NotNull @Min(1) @Max(1000000) Integer cantidad, @NotNull @DecimalMin("0.01") @Digits(integer=8,fraction=2) BigDecimal costoUnitario) {}
    public record Cuenta(@NotNull LocalDate fecha, @NotBlank @Pattern(regexp="INGRESO|EGRESO") String tipo, @NotBlank @Size(max=200) String concepto, @NotNull @DecimalMin("0.01") @Digits(integer=8,fraction=2) BigDecimal monto) {}
    public record Promocion(@NotBlank String codigoProducto, @NotBlank @Size(max=100) String nombre, @NotNull @DecimalMin("0.01") @DecimalMax("100.00") @Digits(integer=3,fraction=2) BigDecimal descuento, @NotNull LocalDate inicio, @NotNull LocalDate fin, boolean activa) {}
}
