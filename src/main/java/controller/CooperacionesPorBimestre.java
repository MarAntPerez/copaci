package controller;

/**
 * Clase auxiliar para almacenar cooperaciones por bimestre.
 * Un bimestre es 1 (enero-junio) o 2 (julio-diciembre).
 */
public class CooperacionesPorBimestre {
    private int anio;
    private int bimestre; // 1 o 2
    private int castillo;
    private int musica;
    private int paseo;
    
    public CooperacionesPorBimestre(int anio, int bimestre) {
        this.anio = anio;
        this.bimestre = bimestre;
        this.castillo = 0;
        this.musica = 0;
        this.paseo = 0;
    }
    
    public int getAnio() { return anio; }
    public int getBimestre() { return bimestre; }
    public int getCastillo() { return castillo; }
    public void setCastillo(int castillo) { this.castillo = castillo; }
    public int getMusica() { return musica; }
    public void setMusica(int musica) { this.musica = musica; }
    public int getPaseo() { return paseo; }
    public void setPaseo(int paseo) { this.paseo = paseo; }
}