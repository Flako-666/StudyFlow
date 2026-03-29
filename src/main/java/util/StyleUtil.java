package util;

import javafx.scene.control.Button;

public class StyleUtil {

    public static final String COLOR_UDLA_ROJO = "#A01634";
    public static final String COLOR_FONDO = "#F5F5F7";
    public static final String COLOR_NEGRO = "#1C1C1E";

    public static void estilizarBotonPrincipal(Button boton) {
        boton.setStyle("""
                -fx-background-color: #A01634;
                -fx-text-fill: white;
                -fx-font-weight: bold;
                -fx-font-size: 14px;
                -fx-background-radius: 16;
                -fx-border-radius: 16;
                -fx-cursor: hand;
                -fx-padding: 14 18 14 18;
                """);
    }

    public static void estilizarBotonSecundario(Button boton) {
        boton.setStyle("""
                -fx-background-color: white;
                -fx-text-fill: #A01634;
                -fx-font-weight: bold;
                -fx-font-size: 14px;
                -fx-border-color: #E5E5EA;
                -fx-border-width: 1;
                -fx-background-radius: 16;
                -fx-border-radius: 16;
                -fx-cursor: hand;
                -fx-padding: 14 18 14 18;
                """);
    }

    public static void estilizarBotonPeligro(Button boton) {
        boton.setStyle("""
                -fx-background-color: #1C1C1E;
                -fx-text-fill: white;
                -fx-font-weight: bold;
                -fx-font-size: 14px;
                -fx-background-radius: 16;
                -fx-border-radius: 16;
                -fx-cursor: hand;
                -fx-padding: 14 18 14 18;
                """);
    }

    public static String cardStyle() {
        return """
                -fx-background-color: white;
                -fx-background-radius: 22;
                -fx-border-radius: 22;
                -fx-border-color: #ECECF1;
                -fx-border-width: 1;
                """;
    }

    public static String cardStyleSuave() {
        return """
                -fx-background-color: #FBEFF2;
                -fx-background-radius: 22;
                -fx-border-radius: 22;
                -fx-border-color: #F4DCE2;
                -fx-border-width: 1;
                """;
    }
}