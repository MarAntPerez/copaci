package model;

import java.util.Date;

/**
 * Modelo que representa la participación en una faena (trabajo comunitario).
 */
public class Faena {
    private int id;
    private int expedienteId;
    private String nombre;
    private String descripcion;
    private Date fecha;
    private int horas;
    private int cuota;

    // Constructor
    public Faena(int expedienteId, String nombre, String descripcion, Date fecha, int horas, int cuota) {
        this.expedienteId = expedienteId;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.fecha = fecha;
        this.horas = horas;
        this.cuota = cuota;
    }

    // --- Getters y Setters ---
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getExpedienteId() { return expedienteId; }
    public void setExpedienteId(int expedienteId) { this.expedienteId = expedienteId; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public Date getFecha() { return fecha; }
    public void setFecha(Date fecha) { this.fecha = fecha; }
    public int getHoras() { return horas; }
    public void setHoras(int horas) { this.horas = horas; }
    public int getCuota() { return cuota; }
    public void setCuota(int cuota) { this.cuota = cuota; }
}
