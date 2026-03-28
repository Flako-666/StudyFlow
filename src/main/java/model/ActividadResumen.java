package model;

public class ActividadResumen {

    private Materia materia;
    private SesionClase sesion;
    private Actividad actividad;
    private String mensaje;

    public ActividadResumen(Materia materia, SesionClase sesion, Actividad actividad, String mensaje) {
        this.materia = materia;
        this.sesion = sesion;
        this.actividad = actividad;
        this.mensaje = mensaje;
    }

    public Materia getMateria() {
        return materia;
    }

    public SesionClase getSesion() {
        return sesion;
    }

    public Actividad getActividad() {
        return actividad;
    }

    @Override
    public String toString() {
        return mensaje;
    }
}