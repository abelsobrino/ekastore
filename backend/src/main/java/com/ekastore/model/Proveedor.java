package com.ekastore.model;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
@Entity
@Table(name = "eka_proveedor", schema = "public")
public class Proveedor {
    @Id
    @Column(length = 36)
    public String id;
    @Column(length = 100, nullable = false)
    public String nombre;
    @Column(length = 30)
    public String telefono;
    @Column(length = 100)
    public String email;
}
