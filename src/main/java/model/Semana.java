package model;

import java.util.ArrayList;
import java.util.List;

public class Semana {

    private String nombre;
    private List<Actividad> actividades;

    public Semana(String nombre) {
        this.nombre = nombre;
        this.actividades = new ArrayList<>();
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public List<Actividad> getActividades() {
        return actividades;
    }

    public void agregarActividad(Actividad actividad) {
        actividades.add(actividad);
    }

    public void eliminarActividad(Actividad actividad) {
        actividades.remove(actividad);
    }

    @Override
    public String toString() {
        return nombre;
    }
}