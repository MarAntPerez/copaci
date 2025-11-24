package model;

/**
 * Contenedor simple (DTO) para la deuda acumulada total
 * de un habitante desde que cumplió 18 años.
 */
public class DeudaTotal {
    private int totalCooperacionesPendientes;
    private int totalFaenasPendientes;

    public DeudaTotal() {
        this.totalCooperacionesPendientes = 0;
        this.totalFaenasPendientes = 0;
    }

    public DeudaTotal(int totalCooperacionesPendientes, int totalFaenasPendientes) {
        this.totalCooperacionesPendientes = totalCooperacionesPendientes;
        this.totalFaenasPendientes = totalFaenasPendientes;
    }

    // Getters y Setters
    public int getTotalCooperacionesPendientes() { return totalCooperacionesPendientes; }
    public int getTotalFaenasPendientes() { return totalFaenasPendientes; }
    
    // Métodos para agregar deuda (útiles en la iteración)
    public void sumarCooperaciones(int cantidad) {
        this.totalCooperacionesPendientes += cantidad;
    }
    public void sumarFaenas(int cantidad) {
        this.totalFaenasPendientes += cantidad;
    }
}