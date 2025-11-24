package model;

import java.math.BigDecimal;
import java.util.Date;

/**
 * Clase que representa una donación realizada por un habitante.
 */
public class Donacion {
    private int id;
    private int expedienteId;
    private String descripcion;
    private BigDecimal monto;
    private Date fechaDonacion;
    private Date fechaRegistro;

    // Constructor vacío
    public Donacion() {
    }

    // Constructor con parámetros principales
    public Donacion(int expedienteId, String descripcion, BigDecimal monto, Date fechaDonacion) {
        this.expedienteId = expedienteId;
        this.descripcion = descripcion;
        this.monto = monto;
        this.fechaDonacion = fechaDonacion;
    }

    // Getters y Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getExpedienteId() {
        return expedienteId;
    }

    public void setExpedienteId(int expedienteId) {
        this.expedienteId = expedienteId;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public BigDecimal getMonto() {
        return monto;
    }

    public void setMonto(BigDecimal monto) {
        this.monto = monto;
    }

    public Date getFechaDonacion() {
        return fechaDonacion;
    }

    public void setFechaDonacion(Date fechaDonacion) {
        this.fechaDonacion = fechaDonacion;
    }

    public Date getFechaRegistro() {
        return fechaRegistro;
    }

    public void setFechaRegistro(Date fechaRegistro) {
        this.fechaRegistro = fechaRegistro;
    }

    @Override
    public String toString() {
        return "Donacion{" +
                "id=" + id +
                ", expedienteId=" + expedienteId +
                ", descripcion='" + descripcion + '\'' +
                ", monto=" + monto +
                ", fechaDonacion=" + fechaDonacion +
                '}';
    }
}