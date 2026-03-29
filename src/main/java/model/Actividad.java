package model;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class Actividad {

    private String titulo;
    private String descripcion;
    private String categoria;
    private LocalDate fechaLimite;
    private LocalTime horaLimite;
    private boolean completada;

    public Actividad(String titulo, String descripcion, String categoria, LocalDate fechaLimite, LocalTime horaLimite) {
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.categoria = categoria;
        this.fechaLimite = fechaLimite;
        this.horaLimite = horaLimite;
        this.completada = false;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public String getCategoria() {
        return categoria;
    }

    public LocalDate getFechaLimite() {
        return fechaLimite;
    }

    public LocalTime getHoraLimite() {
        return horaLimite;
    }

    public boolean isCompletada() {
        return completada;
    }

    public void setCompletada(boolean completada) {
        this.completada = completada;
    }

    @Override
    public String toString() {
        String estado = completada ? "[✓]" : "[ ]";

        String fechaTexto = fechaLimite != null
                ? fechaLimite.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
                : "sin fecha";

        String horaTexto = horaLimite != null
                ? horaLimite.format(DateTimeFormatter.ofPattern("HH:mm"))
                : "--:--";

        return estado + " " + categoria + " - " + titulo + " | " + fechaTexto + " " + horaTexto;
    }
}