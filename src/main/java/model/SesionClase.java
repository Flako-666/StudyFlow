package model;

import java.util.ArrayList;
import java.util.List;

public class SesionClase {

    private String tema;
    private boolean preClase;
    private boolean clase;
    private boolean postClase;
    private List<Actividad> actividades;

    public SesionClase(String tema) {
        this.tema = tema;
        this.preClase = false;
        this.clase = false;
        this.postClase = false;
        this.actividades = new ArrayList<>();
    }

    public String getTema() {
        return tema;
    }

    public void setTema(String tema) {
        this.tema = tema;
    }

    public boolean isPreClase() {
        return preClase;
    }

    public void setPreClase(boolean preClase) {
        this.preClase = preClase;
    }

    public boolean isClase() {
        return clase;
    }

    public void setClase(boolean clase) {
        this.clase = clase;
    }

    public boolean isPostClase() {
        return postClase;
    }

    public void setPostClase(boolean postClase) {
        this.postClase = postClase;
    }

    public List<Actividad> getActividades() {
        return actividades;
    }

    public void agregarActividad(Actividad actividad) {
        actividades.add(actividad);
    }

    @Override
    public String toString() {
        String estado = "";

        if (preClase) estado += "P ";
        if (clase) estado += "C ";
        if (postClase) estado += "Post";

        if (estado.isBlank()) {
            return tema;
        }

        return tema + " [" + estado.trim() + "]";
    }
}