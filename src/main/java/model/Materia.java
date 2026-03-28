package model;

import java.util.ArrayList;
import java.util.List;

public class Materia {

    private String nombre;
    private String docente;
    private List<SesionClase> sesiones;

    public Materia(String nombre, String docente) {
        this.nombre = nombre;
        this.docente = docente;
        this.sesiones = new ArrayList<>();
    }

    public String getNombre() {
        return nombre;
    }

    public String getDocente() {
        return docente;
    }

    public List<SesionClase> getSesiones() {
        return sesiones;
    }

    public void agregarSesion(SesionClase sesion) {
        sesiones.add(sesion);
    }

    @Override
    public String toString() {
        if (docente == null || docente.isBlank()) {
            return nombre;
        }
        return nombre + " - " + docente;
    }
}