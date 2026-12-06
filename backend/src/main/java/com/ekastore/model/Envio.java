
package com.ekastore.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "envio", schema = "public")
public class Envio {

    @Id
    @Column(name = "nro_envio", length = 10)
    private String nroEnvio;

    @Column(name = "nro_pedido", nullable = false, unique = true, length = 10)
    private String nroPedido;

    @Column(name = "fecha", nullable = false)
    private LocalDate fecha;

    @Column(name = "agencia", nullable = false, length = 50)
    private String agencia;

    @Column(name = "codigo_seguimiento", length = 50)
    private String codigoSeguimiento;

    @Column(name = "estado", nullable = false, length = 20)
    private String estado;

    protected Envio() {
    }

    public Envio(
            String nroEnvio,
            String nroPedido,
            LocalDate fecha,
            String agencia,
            String codigoSeguimiento,
            String estado) {

        this.nroEnvio = nroEnvio;
        this.nroPedido = nroPedido;
        this.fecha = fecha;
        this.agencia = agencia;
        this.codigoSeguimiento = codigoSeguimiento;
        this.estado = estado;
    }

    public String getNroEnvio() {
        return nroEnvio;
    }

    public String getNroPedido() {
        return nroPedido;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public String getAgencia() {
        return agencia;
    }

    public String getCodigoSeguimiento() {
        return codigoSeguimiento;
    }

    public String getEstado() {
        return estado;
    }

    public void setCodigoSeguimiento(String codigoSeguimiento) {
        this.codigoSeguimiento = codigoSeguimiento;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }
}
