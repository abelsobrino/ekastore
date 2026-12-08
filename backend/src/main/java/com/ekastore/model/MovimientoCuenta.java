package com.ekastore.model;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
@Entity
@Table(name = "eka_movimiento_cuenta", schema = "public")
public class MovimientoCuenta {
    @Column(name = "registrado_en", insertable = false, updatable = false)
    private java.time.Instant registradoEn;

    public java.time.Instant getRegistradoEn() { return registradoEn; }

    @Id
    @Column(length = 36)
    public String id;
    @Column(nullable = false)
    public LocalDate fecha;
    @Column(length = 10, nullable = false)
    public String tipo;
    @Column(length = 200, nullable = false)
    public String concepto;
    @Column(precision = 10, scale = 2, nullable = false)
    public BigDecimal monto;
}
