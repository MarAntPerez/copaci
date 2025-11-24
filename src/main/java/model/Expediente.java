package model;

import java.util.Date;


public class Expediente {
    private int id;
    private String numeroExpediente;
    private Date fechaAlta;
    private String estado;
    private Habitante habitante; // Composición: un expediente "tiene un" habitante.


    public Expediente(Habitante habitante, String numeroExpediente, Date fechaAlta) {
        this.habitante = habitante;
        this.numeroExpediente = numeroExpediente;
        this.fechaAlta = fechaAlta;
        this.estado = "Activo"; // Estado por defecto al crear
    }


    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNumeroExpediente() { return numeroExpediente; }
    public void setNumeroExpediente(String numeroExpediente) { this.numeroExpediente = numeroExpediente; }
    public Date getFechaAlta() { return fechaAlta; }
    public void setFechaAlta(Date fechaAlta) { this.fechaAlta = fechaAlta; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public Habitante getHabitante() { return habitante; }
    public void setHabitante(Habitante habitante) { this.habitante = habitante; }
}
