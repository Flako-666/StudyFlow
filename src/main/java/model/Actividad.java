package model;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class Actividad {

    private String titulo;
    private String tipo;
    private LocalDate fechaLimite;
    private boolean completada;

    public Actividad(String titulo, String tipo, LocalDate fechaLimite) {
        this.titulo = titulo;
        this.tipo = tipo;
        this.fechaLimite = fechaLimite;
        this.completada = false;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getTipo() {
        return tipo;
    }

    public LocalDate getFechaLimite() {
        return fechaLimite;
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

        return estado + " " + tipo + " - " + titulo + " | vence: " + fechaTexto;
    }
}