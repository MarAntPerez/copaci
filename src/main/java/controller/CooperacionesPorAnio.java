package controller;

/**
 * Clase auxiliar para almacenar cooperaciones por año.
 * NOTA: El sistema ahora trabaja por BIMESTRES, pero esta clase se mantiene
 * para compatibilidad con métodos existentes que puedan estar usando el formato anterior.
 */
public class CooperacionesPorAnio {
    private int anio;
    private int castillo;
    private int musica;
    private int paseo;
    
    public CooperacionesPorAnio(int anio) {
        this.anio = anio;
        this.castillo = 0;
        this.musica = 0;
        this.paseo = 0;
    }
    
    public int getAnio() { return anio; }
    public int getCastillo() { return castillo; }
    public void setCastillo(int castillo) { this.castillo = castillo; }
    public int getMusica() { return musica; }
    public void setMusica(int musica) { this.musica = musica; }
    public int getPaseo() { return paseo; }
    public void setPaseo(int paseo) { this.paseo = paseo; }
}