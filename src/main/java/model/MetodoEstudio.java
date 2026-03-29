package model;

public enum MetodoEstudio {
    POMODORO("🍅 Técnica Pomodoro"),
    REPETICION_ESPACIADA("🔁 Repetición Espaciada"),
    INTERLEAVING("🔀 Estudio Intercalado");

    private final String nombreVisible;

    MetodoEstudio(String nombreVisible) {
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