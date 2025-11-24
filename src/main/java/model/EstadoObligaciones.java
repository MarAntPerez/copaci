package model;

import java.util.ArrayList;
import java.util.List;

/**
 * Clase que representa el estado ACUMULADO de las obligaciones 
 * (cooperaciones y faenas) de un habitante desde que cumplió 18 años.
 * 
 * REGLAS DE COOPERACIONES:
 * - Cada año se divide en 2 BIMESTRES: 
 *   * Primer bimestre: enero-junio
 *   * Segundo bimestre: julio-diciembre
 * - Por bimestre se debe pagar:
 *   * 1 Castillo ($400)
 *   * 1 Música ($400)
 *   * 1 Paseo ($250)
 * - Si cumple 18 en el primer bimestre (ene-jun): debe ambos bimestres ese año
 * - Si cumple 18 en el segundo bimestre (jul-dic): solo debe ese bimestre
 */
public class EstadoObligaciones {
    private int habitanteId;
    private boolean esMayorDeEdad;
    private int anioInicioObligaciones;
    private int mesInicioObligaciones; // Mes en que cumplió 18 años (1-12)
    private boolean tieneDescuento; // Madre soltera o estudiante (50% descuento)
    
    // Cooperaciones TOTALES realizadas (acumuladas desde inicio de obligaciones)
    private int cooperacionesCastilloRealizadas;
    private int cooperacionesMusicaRealizadas;
    private int cooperacionesPaseoRealizadas;
    
    // Faenas TOTALES realizadas (acumuladas desde inicio de obligaciones)
    private int faenasRealizadas;
    
    // Obligaciones esperadas hasta la fecha (calculadas por bimestre)
    private int cooperacionesCastilloEsperadas;
    private int cooperacionesMusicaEsperadas;
    private int cooperacionesPaseoEsperadas;
    private int faenasEsperadas;
    
    // Lista de meses pendientes de faenas
    private List<String> mesesPendientesFaenas;
    
    // Información adicional para mostrar detalle
    private int bimestresEsperados; // Total de bimestres transcurridos
    
    public EstadoObligaciones(int habitanteId, boolean esMayorDeEdad, 
                             int anioInicioObligaciones, int mesInicioObligaciones, boolean tieneDescuento) {
        this.habitanteId = habitanteId;
        this.esMayorDeEdad = esMayorDeEdad;
        this.anioInicioObligaciones = anioInicioObligaciones;
        this.mesInicioObligaciones = mesInicioObligaciones;
        this.tieneDescuento = tieneDescuento;
        this.cooperacionesCastilloRealizadas = 0;
        this.cooperacionesMusicaRealizadas = 0;
        this.cooperacionesPaseoRealizadas = 0;
        this.faenasRealizadas = 0;
        this.cooperacionesCastilloEsperadas = 0;
        this.cooperacionesMusicaEsperadas = 0;
        this.cooperacionesPaseoEsperadas = 0;
        this.faenasEsperadas = 0;
        this.mesesPendientesFaenas = new ArrayList<>();
        this.bimestresEsperados = 0;
    }
    
    // Verifica si aplican obligaciones
    public boolean aplicanObligaciones() {
        return esMayorDeEdad;
    }
    
    // Métodos para verificar estado de COOPERACIONES
    public int getPendientesCastillo() {
        return Math.max(0, cooperacionesCastilloEsperadas - cooperacionesCastilloRealizadas);
    }
    
    public int getPendientesMusica() {
        return Math.max(0, cooperacionesMusicaEsperadas - cooperacionesMusicaRealizadas);
    }
    
    public int getPendientesPaseo() {
        return Math.max(0, cooperacionesPaseoEsperadas - cooperacionesPaseoRealizadas);
    }
    
    public int getTotalCooperacionesPendientes() {
        return getPendientesCastillo() + getPendientesMusica() + getPendientesPaseo();
    }
    
    public boolean tieneCooperacionesPendientes() {
        return getTotalCooperacionesPendientes() > 0;
    }
    
    // Calcula el monto total de cooperaciones pendientes
    public double getMontoTotalPendiente() {
        double montoCastillo = getPendientesCastillo() * 400.0;
        double montoMusica = getPendientesMusica() * 400.0;
        double montoPaseo = getPendientesPaseo() * 250.0;
        double total = montoCastillo + montoMusica + montoPaseo;
        
        // Aplicar descuento del 50% si aplica
        if (tieneDescuento) {
            total = total * 0.5;
        }
        
        return total;
    }
    
    // Métodos para verificar estado de FAENAS
    public int getPendientesFaenas() {
        return Math.max(0, faenasEsperadas - faenasRealizadas);
    }
    
    public boolean tieneFaenasPendientes() {
        return getPendientesFaenas() > 0;
    }
    
    // Resumen específico para COOPERACIONES con indicador de descuento
    public String getResumenCooperaciones() {
        if (!esMayorDeEdad) {
            return "═══════════════════════════════════════\n" +
                   "  ESTADO: MENOR DE EDAD\n" +
                   "═══════════════════════════════════════\n" +
                   "Este habitante aún no tiene obligaciones\n" +
                   "de cooperación (menor de 18 años).\n" +
                   "═══════════════════════════════════════";
        }
        
        String[] meses = {"", "enero", "febrero", "marzo", "abril", "mayo", "junio",
                         "julio", "agosto", "septiembre", "octubre", "noviembre", "diciembre"};
        
        StringBuilder sb = new StringBuilder();
        sb.append("═══════════════════════════════════════\n");
        sb.append("  COOPERACIONES ACUMULADAS\n");
        if (tieneDescuento) {
            sb.append("  ★ DESCUENTO 50% APLICADO ★\n");
        }
        sb.append("═══════════════════════════════════════\n\n");
        sb.append("Obligaciones desde: ").append(meses[mesInicioObligaciones])
          .append(" ").append(anioInicioObligaciones).append("\n");
        sb.append("Bimestres transcurridos: ").append(bimestresEsperados).append("\n\n");
        
        sb.append("┌─────────────┬────────────┬────────────┐\n");
        sb.append("│ Tipo        │ Esperadas  │ Realizadas │\n");
        sb.append("├─────────────┼────────────┼────────────┤\n");
        sb.append(String.format("│ Castillo    │     %2d     │     %2d     │\n", 
            cooperacionesCastilloEsperadas, cooperacionesCastilloRealizadas));
        sb.append(String.format("│ Música      │     %2d     │     %2d     │\n", 
            cooperacionesMusicaEsperadas, cooperacionesMusicaRealizadas));
        sb.append(String.format("│ Paseo       │     %2d     │     %2d     │\n", 
            cooperacionesPaseoEsperadas, cooperacionesPaseoRealizadas));
        sb.append("├─────────────┼────────────┼────────────┤\n");
        sb.append(String.format("│ TOTAL       │     %2d     │     %2d     │\n",
            cooperacionesCastilloEsperadas + cooperacionesMusicaEsperadas + cooperacionesPaseoEsperadas,
            cooperacionesCastilloRealizadas + cooperacionesMusicaRealizadas + cooperacionesPaseoRealizadas));
        sb.append("└─────────────┴────────────┴────────────┘\n\n");
        
        if (!tieneCooperacionesPendientes()) {
            sb.append("✓ TODAS LAS COOPERACIONES AL CORRIENTE\n");
        } else {
            sb.append("⚠ COOPERACIONES PENDIENTES:\n");
            if (getPendientesCastillo() > 0) {
                double monto = getPendientesCastillo() * 400.0;
                if (tieneDescuento) monto *= 0.5;
                sb.append(String.format("  • Castillo: %d ($%.2f)\n", getPendientesCastillo(), monto));
            }
            if (getPendientesMusica() > 0) {
                double monto = getPendientesMusica() * 400.0;
                if (tieneDescuento) monto *= 0.5;
                sb.append(String.format("  • Música: %d ($%.2f)\n", getPendientesMusica(), monto));
            }
            if (getPendientesPaseo() > 0) {
                double monto = getPendientesPaseo() * 250.0;
                if (tieneDescuento) monto *= 0.5;
                sb.append(String.format("  • Paseo: %d ($%.2f)\n", getPendientesPaseo(), monto));
            }
            sb.append(String.format("\n  MONTO TOTAL A PAGAR: $%.2f\n", getMontoTotalPendiente()));
            if (tieneDescuento) {
                sb.append("  (Con descuento del 50% aplicado)\n");
            }
        }
        sb.append("═══════════════════════════════════════");
        
        return sb.toString();
    }
    
    // Resumen específico para FAENAS
    public String getResumenFaenas() {
        if (!esMayorDeEdad) {
            return "═══════════════════════════════════════\n" +
                   "  ESTADO: MENOR DE EDAD\n" +
                   "═══════════════════════════════════════\n" +
                   "Este habitante aún no tiene obligaciones\n" +
                   "de faena (menor de 18 años).\n" +
                   "═══════════════════════════════════════";
        }
        
        String[] meses = {"", "enero", "febrero", "marzo", "abril", "mayo", "junio",
                         "julio", "agosto", "septiembre", "octubre", "noviembre", "diciembre"};
        
        StringBuilder sb = new StringBuilder();
        sb.append("═══════════════════════════════════════\n");
        sb.append("  FAENAS ACUMULADAS\n");
        sb.append("═══════════════════════════════════════\n\n");
        sb.append("Obligaciones desde: ").append(meses[mesInicioObligaciones])
          .append(" ").append(anioInicioObligaciones).append("\n\n");
        
        sb.append("┌──────────────────────────────────────┐\n");
        sb.append(String.format("│ Faenas esperadas:       %3d          │\n", faenasEsperadas));
        sb.append(String.format("│ Faenas realizadas:      %3d          │\n", faenasRealizadas));
        sb.append(String.format("│ Faenas pendientes:      %3d          │\n", getPendientesFaenas()));
        sb.append("└──────────────────────────────────────┘\n\n");
        
        // Barra de progreso
        if (faenasEsperadas > 0) {
            int porcentaje = (int)((faenasRealizadas * 100.0) / faenasEsperadas);
            int barraCompleta = (int)((faenasRealizadas * 30.0) / faenasEsperadas);
            sb.append("Progreso: [");
            for (int i = 0; i < 30; i++) {
                if (i < barraCompleta) {
                    sb.append("█");
                } else {
                    sb.append("░");
                }
            }
            sb.append("] ").append(porcentaje).append("%\n\n");
        }
        
        if (!tieneFaenasPendientes()) {
            sb.append("✓ TODAS LAS FAENAS AL CORRIENTE\n");
        } else {
            sb.append("⚠ FAENAS PENDIENTES: ").append(getPendientesFaenas()).append("\n\n");
            
            if (!mesesPendientesFaenas.isEmpty()) {
                sb.append("Meses sin registrar faena:\n");
                int count = 0;
                for (String mes : mesesPendientesFaenas) {
                    sb.append("  • ").append(mes).append("\n");
                    count++;
                    if (count >= 10 && mesesPendientesFaenas.size() > 10) {
                        int restantes = mesesPendientesFaenas.size() - 10;
                        sb.append("  ... y ").append(restantes).append(" mes(es) más\n");
                        break;
                    }
                }
            }
        }
        sb.append("═══════════════════════════════════════");
        
        return sb.toString();
    }
    
    // Getters y Setters
    public int getHabitanteId() { return habitanteId; }
    public boolean isEsMayorDeEdad() { return esMayorDeEdad; }
    public int getAnioInicioObligaciones() { return anioInicioObligaciones; }
    public int getMesInicioObligaciones() { return mesInicioObligaciones; }
    public boolean isTieneDescuento() { return tieneDescuento; }
    public void setTieneDescuento(boolean tieneDescuento) { this.tieneDescuento = tieneDescuento; }
    public int getBimestresEsperados() { return bimestresEsperados; }
    public void setBimestresEsperados(int bimestresEsperados) { this.bimestresEsperados = bimestresEsperados; }
    
    public int getCooperacionesCastilloRealizadas() { return cooperacionesCastilloRealizadas; }
    public void setCooperacionesCastilloRealizadas(int cooperacionesCastilloRealizadas) {
        this.cooperacionesCastilloRealizadas = cooperacionesCastilloRealizadas;
    }
    
    public int getCooperacionesMusicaRealizadas() { return cooperacionesMusicaRealizadas; }
    public void setCooperacionesMusicaRealizadas(int cooperacionesMusicaRealizadas) {
        this.cooperacionesMusicaRealizadas = cooperacionesMusicaRealizadas;
    }
    
    public int getCooperacionesPaseoRealizadas() { return cooperacionesPaseoRealizadas; }
    public void setCooperacionesPaseoRealizadas(int cooperacionesPaseoRealizadas) {
        this.cooperacionesPaseoRealizadas = cooperacionesPaseoRealizadas;
    }
    
    public int getFaenasRealizadas() { return faenasRealizadas; }
    public void setFaenasRealizadas(int faenasRealizadas) {
        this.faenasRealizadas = faenasRealizadas;
    }
    
    public int getCooperacionesCastilloEsperadas() { return cooperacionesCastilloEsperadas; }
    public void setCooperacionesCastilloEsperadas(int cooperacionesCastilloEsperadas) {
        this.cooperacionesCastilloEsperadas = cooperacionesCastilloEsperadas;
    }
    
    public int getCooperacionesMusicaEsperadas() { return cooperacionesMusicaEsperadas; }
    public void setCooperacionesMusicaEsperadas(int cooperacionesMusicaEsperadas) {
        this.cooperacionesMusicaEsperadas = cooperacionesMusicaEsperadas;
    }
    
    public int getCooperacionesPaseoEsperadas() { return cooperacionesPaseoEsperadas; }
    public void setCooperacionesPaseoEsperadas(int cooperacionesPaseoEsperadas) {
        this.cooperacionesPaseoEsperadas = cooperacionesPaseoEsperadas;
    }
    
    public int getFaenasEsperadas() { return faenasEsperadas; }
    public void setFaenasEsperadas(int faenasEsperadas) {
        this.faenasEsperadas = faenasEsperadas;
    }
    
    public List<String> getMesesPendientesFaenas() { return mesesPendientesFaenas; }
    public void setMesesPendientesFaenas(List<String> mesesPendientesFaenas) {
        this.mesesPendientesFaenas = mesesPendientesFaenas;
    }
}