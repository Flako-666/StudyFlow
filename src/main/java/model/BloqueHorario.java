package model;

import java.time.LocalTime;

public class BloqueHorario {

    private String materia;
    private String docente;
    private String dia;
    private LocalTime horaInicio;
    private LocalTime horaFin;
    private String aula;
    private String colorHex;

    public BloqueHorario(String materia, String docente, String dia,
                         LocalTime horaInicio, LocalTime horaFin,
                         String aula, String colorHex) {
        this.materia = materia;
        this.docente = docente;
        this.dia = dia;
        this.horaInicio = horaInicio;
        this.horaFin = horaFin;
        this.aula = aula;
        this.colorHex = colorHex;
    }

    public String getMateria() {
        return materia;
    }

    public String getDocente() {
        return docente;
    }

    public String getDia() {
        return dia;
    }

    public LocalTime getHoraInicio() {
        return horaInicio;
    }

    public LocalTime getHoraFin() {
        return horaFin;
    }

    public String getAula() {
        return aula;
    }

    public String getColorHex() {
        return colorHex;
    }

    @Override
    public String toString() {
        return dia + " | " + horaInicio + " - " + horaFin + " | " + materia + " | " + docente;
    }
}