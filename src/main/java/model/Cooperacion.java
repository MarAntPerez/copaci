package model;

import java.math.BigDecimal;
import java.util.Date;

public class Cooperacion {
    private int id;
    private int expedienteId;
    private BigDecimal monto;
    private String tipo;    // "Castillo", "Música", "Paseo" o "Otras"
    private Date fechaPago;
    private String periodo; // "descripcion"

    // Constructor
    public Cooperacion(int expedienteId, BigDecimal monto, String tipo, Date fechaPago, String periodo) {
        this.expedienteId = expedienteId;
        this.monto = monto;
        this.tipo = tipo;
        this.fechaPago = fechaPago;
        this.periodo = periodo;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getExpedienteId() { return expedienteId; }
    public void setExpedienteId(int expedienteId) { this.expedienteId = expedienteId; }
    public BigDecimal getMonto() { return monto; }
    public void setMonto(BigDecimal monto) { this.monto = monto; }
    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }
    public Date getFechaPago() { return fechaPago; }
    public void setFechaPago(Date fechaPago) { this.fechaPago = fechaPago; }
    public String getPeriodo() { return periodo; }
    public void setPeriodo(String periodo) { this.periodo = periodo; }
}
