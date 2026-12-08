package com.ekastore.model;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
@Entity
@Table(name = "eka_reabastecimiento", schema = "public")
public class Reabastecimiento {
    @Column(name = "registrado_en", insertable = false, updatable = false)
    private java.time.Instant registradoEn;

    public java.time.Instant getRegistradoEn() { return registradoEn; }

    @Id
    @Column(length = 36)
    public String id;
    @Column(name = "proveedor_id", length = 36, nullable = false)
    public String proveedorId;
    @Column(name = "codigo_producto", length = 10, nullable = false)
    public String codigoProducto;
    @Column(nullable = false)
    public LocalDate fecha;
    @Column(nullable = false)
    public int cantidad;
    @Column(name = "costo_unitario", precision = 10, scale = 2, nullable = false)
    public BigDecimal costoUnitario;
}
