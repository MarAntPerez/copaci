package controller;

/**
 * Clase auxiliar para representar un bimestre pendiente de pago.
 * Se usa para ordenar cronológicamente los pagos progresivos.
 */
public class BimestrePendiente {
    private int anio;
    private int bimestre; // 1 o 2
    
    public BimestrePendiente(int anio, int bimestre) {
        this.anio = anio;
        this.bimestre = bimestre;
    }
    
    public int getAnio() { return anio; }
    public int getBimestre() { return bimestre; }
    
    @Override
    public String toString() {
        return anio + "-B" + bimestre;
    }
}