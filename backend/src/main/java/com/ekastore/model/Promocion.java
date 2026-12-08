package com.ekastore.model;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
@Entity
@Table(name = "eka_promocion", schema = "public")
public class Promocion {
    @Id
    @Column(length = 36)
    public String id;
    @Column(name = "codigo_producto", length = 10, nullable = false)
    public String codigoProducto;
    @Column(length = 100, nullable = false)
    public String nombre;
    @Column(precision = 5, scale = 2, nullable = false)
    public BigDecimal descuento;
    @Column(nullable = false)
    public LocalDate inicio;
    @Column(nullable = false)
    public LocalDate fin;
    @Column(nullable = false)
    public boolean activa;
}
