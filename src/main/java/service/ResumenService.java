package service;

import model.Actividad;
import model.ActividadResumen;
import model.Materia;
import model.Parcial;
import model.Semana;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class ResumenService {

    public static ResumenResultado generarResumen(List<Materia> materias) {
        int atrasadas = 0;
        int hoy = 0;
        int proximas = 0;

        LocalDate fechaActual = LocalDate.now();
        List<ActividadResumen> resumenes = new ArrayList<>();

        for (Materia materia : materias) {
            for (Parcial parcial : materia.getParciales()) {
                for (Semana semana : parcial.getSemanas()) {
                    for (Actividad actividad : semana.getActividades()) {

                        if (actividad.isCompletada()) continue;
                        if (actividad.getFechaLimite() == null) continue;

                        LocalDate fecha = actividad.getFechaLimite();
                        String fechaTexto = fecha.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
                        String horaTexto = actividad.getHoraLimite() != null
                                ? actividad.getHoraLimite().format(DateTimeFormatter.ofPattern("HH:mm"))
                                : "--:--";

                        String mensaje;

                        if (fecha.isBefore(fechaActual)) {
                            atrasadas++;
                            mensaje = "🔴 " + materia.getNombre() + " | " + parcial.getNombre() + " | "
                                    + semana.getNombre() + " | " + actividad.getTitulo()
                                    + " | venció: " + fechaTexto + " " + horaTexto;
                            resumenes.add(new ActividadResumen(materia, parcial, semana, actividad, mensaje));

                        } else if (fecha.isEqual(fechaActual)) {
                            hoy++;
                            mensaje = "🟡 " + materia.getNombre() + " | " + parcial.getNombre() + " | "
                                    + semana.getNombre() + " | " + actividad.getTitulo()
                                    + " | vence hoy " + horaTexto;
                            resumenes.add(new ActividadResumen(materia, parcial, semana, actividad, mensaje));

                        } else if (!fecha.isAfter(fechaActual.plusDays(7))) {
                            proximas++;
                            mensaje = "🔵 " + materia.getNombre() + " | " + parcial.getNombre() + " | "
                                    + semana.getNombre() + " | " + actividad.getTitulo()
                                    + " | vence: " + fechaTexto + " " + horaTexto;
                            resumenes.add(new ActividadResumen(materia, parcial, semana, actividad, mensaje));
                        }
                    }
                }
            }
        }

        return new ResumenResultado(atrasadas, hoy, proximas, resumenes);
    }

    public static class ResumenResultado {
        private final int atrasadas;
        private final int hoy;
        private final int proximas;
        private final List<ActividadResumen> resumenes;

        public ResumenResultado(int atrasadas, int hoy, int proximas, List<ActividadResumen> resumenes) {
            this.atrasadas = atrasadas;
            this.hoy = hoy;
            this.proximas = proximas;
            this.resumenes = resumenes;
        }

        public int getAtrasadas() {
            return atrasadas;
        }

        public int getHoy() {
            return hoy;
        }

        public int getProximas() {
            return proximas;
        }

        public List<ActividadResumen> getResumenes() {
            return resumenes;
        }
    }
}