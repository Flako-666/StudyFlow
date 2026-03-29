package service;

import java.time.LocalTime;

public class ValidacionService {

    public static LocalTime parseHora(String textoHora) {
        try {
            return LocalTime.parse(textoHora.trim());
        } catch (Exception e) {
            return null;
        }
    }

    public static boolean esRangoHoraValido(LocalTime inicio, LocalTime fin) {
        return inicio != null && fin != null && fin.isAfter(inicio);
    }
}