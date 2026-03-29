package model;

public class PreferenciasUsuario {

    private MetodoEstudio metodoEstudio;
    private int minutosSesion;
    private int minutosDescanso;

    private int valorAnticipacion;
    private UnidadAnticipacion unidadAnticipacion;

    private boolean usarHorasHuecas;
    private boolean onboardingCompletado;

    public PreferenciasUsuario() {
        this.metodoEstudio = MetodoEstudio.POMODORO;
        this.minutosSesion = 25;
        this.minutosDescanso = 5;
        this.valorAnticipacion = 1;
        this.unidadAnticipacion = UnidadAnticipacion.DIAS;
        this.usarHorasHuecas = true;
        this.onboardingCompletado = false;
    }

    public MetodoEstudio getMetodoEstudio() {
        return metodoEstudio;
    }

    public void setMetodoEstudio(MetodoEstudio metodoEstudio) {
        this.metodoEstudio = metodoEstudio;
    }

    public int getMinutosSesion() {
        return minutosSesion;
    }

    public void setMinutosSesion(int minutosSesion) {
        this.minutosSesion = minutosSesion;
    }

    public int getMinutosDescanso() {
        return minutosDescanso;
    }

    public void setMinutosDescanso(int minutosDescanso) {
        this.minutosDescanso = minutosDescanso;
    }

    public int getValorAnticipacion() {
        return valorAnticipacion;
    }

    public void setValorAnticipacion(int valorAnticipacion) {
        this.valorAnticipacion = valorAnticipacion;
    }

    public UnidadAnticipacion getUnidadAnticipacion() {
        return unidadAnticipacion;
    }

    public void setUnidadAnticipacion(UnidadAnticipacion unidadAnticipacion) {
        this.unidadAnticipacion = unidadAnticipacion;
    }

    public boolean isUsarHorasHuecas() {
        return usarHorasHuecas;
    }

    public void setUsarHorasHuecas(boolean usarHorasHuecas) {
        this.usarHorasHuecas = usarHorasHuecas;
    }

    public boolean isOnboardingCompletado() {
        return onboardingCompletado;
    }

    public void setOnboardingCompletado(boolean onboardingCompletado) {
        this.onboardingCompletado = onboardingCompletado;
    }
}