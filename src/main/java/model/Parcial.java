package model;

import java.util.ArrayList;
import java.util.List;

public class Parcial {

    private String nombre;
    private List<Semana> semanas;

    public Parcial(String nombre) {
        this.nombre = nombre;
        this.semanas = new ArrayList<>();
    }

    public String getNombre() {
        return nombre;
    }

    public List<Semana> getSemanas() {
        return semanas;
    }

    public void agregarSemana(Semana semana) {
        semanas.add(semana);
    }

    public void eliminarSemana(Semana semana) {
        semanas.remove(semana);
    }

    @Override
    public String toString() {
        return nombre;
    }
}