package service;

import model.*;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;

public class NotificacionService {

    public static List<String> generarNotificaciones(
            List<Materia> materias,
            List<BloqueHorario> bloquesHorario,
            PreferenciasUsuario preferenciasUsuario
    ) {
        List<String> mensajes = new ArrayList<>();

        LocalDate hoy = LocalDate.now();
        LocalDateTime ahora = LocalDateTime.now();

        agregarRecordatoriosDeActividades(materias, preferenciasUsuario, ahora, mensajes);
        agregarRecordatoriosDeClases(bloquesHorario, preferenciasUsuario, hoy, mensajes);
        agregarMensajeDeCalmaSiCorresponde(materias, bloquesHorario, hoy, mensajes);

        return mensajes;
    }

    private static void agregarRecordatoriosDeActividades(
            List<Materia> materias,
            PreferenciasUsuario preferenciasUsuario,
            LocalDateTime ahora,
            List<String> mensajes
    ) {
        for (Materia materia : materias) {
            for (Parcial parcial : materia.getParciales()) {
                for (Semana semana : parcial.getSemanas()) {
                    for (Actividad actividad : semana.getActividades()) {

                        if (actividad.isCompletada()) {
                            continue;
                        }

                        if (actividad.getFechaLimite() == null || actividad.getHoraLimite() == null) {
                            continue;
                        }

                        LocalDateTime fechaActividad = LocalDateTime.of(
                                actividad.getFechaLimite(),
                                actividad.getHoraLimite()
                        );

                        LocalDateTime fechaRecordatorio = calcularMomentoRecordatorio(
                                fechaActividad,
                                preferenciasUsuario
                        );

                        if (!ahora.isBefore(fechaRecordatorio) && ahora.isBefore(fechaActividad.plusMinutes(1))) {
                            mensajes.add("No te olvides: " + actividad.getTitulo()
                                    + " de " + materia.getNombre()
                                    + " vence el "
                                    + actividad.getFechaLimite()
                                    + " a las "
                                    + actividad.getHoraLimite());
                        }
                    }
                }
            }
        }
    }

    private static void agregarRecordatoriosDeClases(
            List<BloqueHorario> bloquesHorario,
            PreferenciasUsuario preferenciasUsuario,
            LocalDate hoy,
            List<String> mensajes
    ) {
        Map<LocalDate, List<BloqueHorario>> clasesPorFecha = agruparClasesPorFechaProxima(bloquesHorario, hoy);

        for (Map.Entry<LocalDate, List<BloqueHorario>> entry : clasesPorFecha.entrySet()) {
            LocalDate fechaClase = entry.getKey();
            List<BloqueHorario> clases = entry.getValue();

            if (debeRecordarFecha(hoy, fechaClase, preferenciasUsuario)) {
                clases.sort(Comparator.comparing(BloqueHorario::getHoraInicio));

                if (clases.size() == 1) {
                    BloqueHorario bloque = clases.get(0);
                    mensajes.add("No te olvides de revisar la materia para la clase de "
                            + bloque.getMateria()
                            + " mañana a las "
                            + bloque.getHoraInicio()
                            + ".");
                } else {
                    StringBuilder resumen = new StringBuilder("Mañana tienes clases de: ");
                    for (int i = 0; i < clases.size(); i++) {
                        resumen.append(clases.get(i).getMateria());
                        if (i < clases.size() - 1) {
                            resumen.append(", ");
                        }
                    }
                    resumen.append(". Hoy puedes revisar con calma.");
                    mensajes.add(resumen.toString());
                }
            }
        }
    }

    private static void agregarMensajeDeCalmaSiCorresponde(
            List<Materia> materias,
            List<BloqueHorario> bloquesHorario,
            LocalDate hoy,
            List<String> mensajes
    ) {
        boolean hayPendientes = false;

        for (Materia materia : materias) {
            for (Parcial parcial : materia.getParciales()) {
                for (Semana semana : parcial.getSemanas()) {
                    for (Actividad actividad : semana.getActividades()) {
                        if (!actividad.isCompletada() && actividad.getFechaLimite() != null) {
                            if (!actividad.getFechaLimite().isAfter(hoy.plusDays(2))) {
                                hayPendientes = true;
                                break;
                            }
                        }
                    }
                }
            }
        }

        boolean hayClasesPronto = false;
        for (BloqueHorario bloque : bloquesHorario) {
            DayOfWeek diaBloque = convertirDiaTextoADayOfWeek(bloque.getDia());
            if (diaBloque != null) {
                LocalDate siguienteFecha = obtenerSiguienteFechaDeDia(hoy, diaBloque);
                if (!siguienteFecha.isAfter(hoy.plusDays(2))) {
                    hayClasesPronto = true;
                    break;
                }
            }
        }

        if (!hayPendientes && !hayClasesPronto) {
            mensajes.add("Todo está bastante tranquilo. Puedes descansar con más calma, mi pana.");
        }
    }

    private static LocalDateTime calcularMomentoRecordatorio(
            LocalDateTime fechaObjetivo,
            PreferenciasUsuario preferenciasUsuario
    ) {
        int valor = Math.max(1, preferenciasUsuario.getValorAnticipacion());
        UnidadAnticipacion unidad = preferenciasUsuario.getUnidadAnticipacion();

        if (unidad == null) {
            unidad = UnidadAnticipacion.DIAS;
        }

        return switch (unidad) {
            case MINUTOS -> fechaObjetivo.minusMinutes(valor);
            case HORAS -> fechaObjetivo.minusHours(valor);
            case DIAS -> fechaObjetivo.minusDays(valor);
        };
    }

    private static boolean debeRecordarFecha(
            LocalDate hoy,
            LocalDate fechaClase,
            PreferenciasUsuario preferenciasUsuario
    ) {
        int valor = Math.max(1, preferenciasUsuario.getValorAnticipacion());
        UnidadAnticipacion unidad = preferenciasUsuario.getUnidadAnticipacion();

        if (unidad == null) {
            unidad = UnidadAnticipacion.DIAS;
        }

        if (unidad == UnidadAnticipacion.DIAS) {
            return fechaClase.equals(hoy.plusDays(valor));
        }

        if (unidad == UnidadAnticipacion.HORAS || unidad == UnidadAnticipacion.MINUTOS) {
            return fechaClase.equals(hoy) || fechaClase.equals(hoy.plusDays(1));
        }

        return false;
    }

    private static Map<LocalDate, List<BloqueHorario>> agruparClasesPorFechaProxima(
            List<BloqueHorario> bloquesHorario,
            LocalDate hoy
    ) {
        Map<LocalDate, List<BloqueHorario>> resultado = new HashMap<>();

        for (BloqueHorario bloque : bloquesHorario) {
            DayOfWeek dayOfWeek = convertirDiaTextoADayOfWeek(bloque.getDia());
            if (dayOfWeek == null) {
                continue;
            }

            LocalDate fecha = obtenerSiguienteFechaDeDia(hoy, dayOfWeek);
            resultado.computeIfAbsent(fecha, k -> new ArrayList<>()).add(bloque);
        }

        return resultado;
    }

    private static DayOfWeek convertirDiaTextoADayOfWeek(String dia) {
        return switch (dia) {
            case "Lunes" -> DayOfWeek.MONDAY;
            case "Martes" -> DayOfWeek.TUESDAY;
            case "Miércoles" -> DayOfWeek.WEDNESDAY;
            case "Jueves" -> DayOfWeek.THURSDAY;
            case "Viernes" -> DayOfWeek.FRIDAY;
            case "Sábado" -> DayOfWeek.SATURDAY;
            default -> null;
        };
    }

    private static LocalDate obtenerSiguienteFechaDeDia(LocalDate base, DayOfWeek objetivo) {
        LocalDate fecha = base;
        for (int i = 0; i < 7; i++) {
            if (fecha.getDayOfWeek() == objetivo) {
                return fecha;
            }
            fecha = fecha.plusDays(1);
        }
        return base.plusDays(7);
    }
}