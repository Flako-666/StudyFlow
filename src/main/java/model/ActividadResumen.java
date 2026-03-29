package model;

public class ActividadResumen {

    private Materia materia;
    private Parcial parcial;
    private Semana semana;
    private Actividad actividad;
    private String mensaje;

    public ActividadResumen(Materia materia, Parcial parcial, Semana semana, Actividad actividad, String mensaje) {
        this.materia = materia;
        this.parcial = parcial;
        this.semana = semana;
        this.actividad = actividad;
        this.mensaje = mensaje;
    }

    public Materia getMateria() {
        return materia;
    }

    public Parcial getParcial() {
        return parcial;
    }

    public Semana getSemana() {
        return semana;
    }

    public Actividad getActividad() {
        return actividad;
    }

    @Override
    public String toString() {
        return mensaje;
    }
}