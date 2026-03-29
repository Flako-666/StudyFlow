package model;

public enum UnidadAnticipacion {
    MINUTOS("Minutos"),
    HORAS("Horas"),
    DIAS("Días");

    private final String nombreVisible;

    UnidadAnticipacion(String nombreVisible) {
        this.nombreVisible = nombreVisible;
    }

    public String getNombreVisible() {
        return nombreVisible;
    }

    @Override
    public String toString() {
        return nombreVisible;
    }
}