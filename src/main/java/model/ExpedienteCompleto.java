package model;

import java.util.ArrayList;
import java.util.List;


public class ExpedienteCompleto {
    private Habitante habitante;
    private Expediente expediente;
    private List<Cooperacion> cooperaciones;
    private List<Faena> faenas;
    private List<Donacion> donaciones;


    public ExpedienteCompleto(Habitante habitante, Expediente expediente) {
        this.habitante = habitante;
        this.expediente = expediente;
        this.cooperaciones = new ArrayList<>(); // Inicializa las listas para evitar NullPointerExceptions
        this.faenas = new ArrayList<>();
        this.donaciones = new ArrayList<>();
    }
    

    

    public void addCooperacion(Cooperacion c) { this.cooperaciones.add(c); }

    public void addFaena(Faena f) { this.faenas.add(f); }

    public Habitante getHabitante() { return habitante; }
    public void setHabitante(Habitante habitante) { this.habitante = habitante; }
    public Expediente getExpediente() { return expediente; }
    public void setExpediente(Expediente expediente) { this.expediente = expediente; }
    public List<Cooperacion> getCooperaciones() { return cooperaciones; }
    public void setCooperaciones(List<Cooperacion> cooperaciones) { this.cooperaciones = cooperaciones; }
    public List<Faena> getFaenas() { return faenas; }
    public void setFaenas(List<Faena> faenas) { this.faenas = faenas; }
    // AGREGAR ESTOS CAMPOS Y MÉTODOS A LA CLASE ExpedienteCompleto



// Métodos getter, setter y add:
public List<Donacion> getDonaciones() {
    return donaciones;
}

public void setDonaciones(List<Donacion> donaciones) {
    this.donaciones = donaciones;
}

public void addDonacion(Donacion donacion) {
    this.donaciones.add(donacion);
}
}
