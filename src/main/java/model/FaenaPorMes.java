/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

/**
 * Clase auxiliar para representar las faenas de un mes específico.
 * Cada mes debe tener exactamente 1 faena (en horas o cuota mínima $100).
 */
public class FaenaPorMes {
    private int anio;
    private int mes; // 1-12
    private boolean completada; // true si tiene faena registrada
    private int horasTrabajadas; // Horas trabajadas en ese mes
    private int montoPagado; // Monto pagado en ese mes (si es cuota)
    private String tipoParticipacion; // "Horas" o "Cuota"
    private String nombreFaena; // Nombre de la faena realizada
    
    public FaenaPorMes(int anio, int mes) {
        this.anio = anio;
        this.mes = mes;
        this.completada = false;
        this.horasTrabajadas = 0;
        this.montoPagado = 0;
        this.tipoParticipacion = "";
        this.nombreFaena = "";
    }
    
    // Getters y Setters
    public int getAnio() { return anio; }
    public void setAnio(int anio) { this.anio = anio; }
    
    public int getMes() { return mes; }
    public void setMes(int mes) { this.mes = mes; }
    
    public boolean isCompletada() { return completada; }
    public void setCompletada(boolean completada) { this.completada = completada; }
    
    public int getHorasTrabajadas() { return horasTrabajadas; }
    public void setHorasTrabajadas(int horasTrabajadas) { 
        this.horasTrabajadas = horasTrabajadas;
        if (horasTrabajadas > 0) {
            this.completada = true;
            this.tipoParticipacion = "Horas";
        }
    }
    
    public int getMontoPagado() { return montoPagado; }
    public void setMontoPagado(int montoPagado) { 
        this.montoPagado = montoPagado;
        if (montoPagado >= 100) { // Mínimo $100
            this.completada = true;
            this.tipoParticipacion = "Cuota";
        }
    }
    
    public String getTipoParticipacion() { return tipoParticipacion; }
    public void setTipoParticipacion(String tipoParticipacion) { 
        this.tipoParticipacion = tipoParticipacion; 
    }
    
    public String getNombreFaena() { return nombreFaena; }
    public void setNombreFaena(String nombreFaena) { this.nombreFaena = nombreFaena; }
    
    /**
     * Retorna el estado en formato legible para la tabla.
     */
    public String getEstadoTexto() {
        if (!completada) {
            return "Pendiente";
        }
        
        if ("Horas".equals(tipoParticipacion)) {
            return horasTrabajadas + "h";
        } else if ("Cuota".equals(tipoParticipacion)) {
            return "$" + montoPagado;
        }
        
        return "✓";
    }
    
    /**
     * Retorna el nombre del mes en español.
     */
    public String getNombreMes() {
        String[] nombresMeses = {"", "Enero", "Febrero", "Marzo", "Abril", "Mayo", "Junio",
                                "Julio", "Agosto", "Septiembre", "Octubre", "Noviembre", "Diciembre"};
        return nombresMeses[mes];
    }
}