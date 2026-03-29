package model;

import java.util.ArrayList;
import java.util.List;

public class Materia {

    private String nombre;
    private String docente;
    private List<Parcial> parciales;

    public Materia(String nombre, String docente) {
        this.nombre = nombre;
        this.docente = docente;
        this.parciales = new ArrayList<>();

        parciales.add(new Parcial("Parcial 1"));
        parciales.add(new Parcial("Parcial 2"));
        parciales.add(new Parcial("Parcial 3"));
    }

    public String getNombre() {
        return nombre;
    }

    public String getDocente() {
        return docente;
    }

    public List<Parcial> getParciales() {
        return parciales;
    }

    @Override
    public String toString() {
        if (docente == null || docente.isBlank()) {
            return nombre;
        }
        return nombre + " - " + docente;
    }
}