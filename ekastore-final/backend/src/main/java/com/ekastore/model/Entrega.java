
package com.ekastore.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "entrega", schema = "public")
public class Entrega {

    @Id
    @Column(name = "nro_entrega", length = 10)
    private String nroEntrega;

    @Column(name = "nro_pedido", nullable = false, unique = true, length = 10)
    private String nroPedido;

    @Column(name = "fecha", nullable = false)
    private LocalDate fecha;

    @Column(name = "lugar", nullable = false, length = 100)
    private String lugar;

    @Column(name = "estado", nullable = false, length = 20)
    private String estado;

    protected Entrega() {
    }

    public Entrega(
            String nroEntrega,
            String nroPedido,
            LocalDate fecha,
            String lugar,
            String estado) {

        this.nroEntrega = nroEntrega;
        this.nroPedido = nroPedido;
        this.fecha = fecha;
        this.lugar = lugar;
        this.estado = estado;
    }

    public String getNroEntrega() {
        return nroEntrega;
    }

    public String getNroPedido() {
        return nroPedido;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public String getLugar() {
        return lugar;
    }

    public String getEstado() {
        return estado;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public void setLugar(String lugar) {
        this.lugar = lugar;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }
}