package com.studyflow.studyflow;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import model.Actividad;
import model.ActividadResumen;
import model.Materia;
import model.SesionClase;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class HelloApplication extends Application {

    private final ListView<Materia> listaMaterias = new ListView<>();
    private final List<Materia> materias = new ArrayList<>();

    private final Label detalleNombre = new Label("Selecciona una materia");
    private final Label detalleDocente = new Label("Docente: -");

    private final ListView<SesionClase> listaSesiones = new ListView<>();

    private final Label detalleSesion = new Label("Selecciona una sesión");
    private final CheckBox checkPreClase = new CheckBox("Preclase");
    private final CheckBox checkClase = new CheckBox("Clase");
    private final CheckBox checkPostClase = new CheckBox("Postclase");

    private final ListView<Actividad> listaActividades = new ListView<>();
    private final CheckBox checkActividadCompletada = new CheckBox("Actividad completada");
    private final Label detalleActividad = new Label("Selecciona una actividad");

    private final Label resumenAtrasadas = new Label("🔴 Atrasadas: 0");
    private final Label resumenHoy = new Label("🟡 Hoy: 0");
    private final Label resumenProximas = new Label("🔵 Próximas: 0");

    private final ListView<ActividadResumen> listaResumen = new ListView<>();

    private Materia materiaSeleccionada = null;
    private SesionClase sesionSeleccionada = null;

    @Override
    public void start(Stage stage) {

        Label titulo = new Label("StudyFlow");
        titulo.setFont(new Font("Arial", 24));

        Label subtitulo = new Label("Organiza tus materias, sesiones y actividades");
        subtitulo.setStyle("-fx-text-fill: gray;");

        HBox panelContadores = new HBox(20,
                resumenAtrasadas,
                resumenHoy,
                resumenProximas
        );
        panelContadores.setPadding(new Insets(10));

        Label labelResumen = new Label("Resumen rápido");
        labelResumen.setFont(new Font("Arial", 16));

        listaResumen.setPrefHeight(150);

        VBox panelResumen = new VBox(10,
                labelResumen,
                panelContadores,
                listaResumen
        );
        panelResumen.setPadding(new Insets(15));
        panelResumen.setStyle("""
                -fx-background-color: white;
                -fx-background-radius: 10;
                -fx-border-radius: 10;
                -fx-border-color: #dddddd;
        """);

        Label labelFormulario = new Label("Agregar materia");
        labelFormulario.setFont(new Font("Arial", 18));

        TextField inputNombre = new TextField();
        inputNombre.setPromptText("Nombre de la materia");

        TextField inputDocente = new TextField();
        inputDocente.setPromptText("Docente");

        Button btnAgregar = new Button("Agregar materia");

        btnAgregar.setOnAction(e -> {
            String nombre = inputNombre.getText().trim();
            String docente = inputDocente.getText().trim();

            if (!nombre.isEmpty()) {
                Materia materia = new Materia(nombre, docente);
                materias.add(materia);
                listaMaterias.getItems().add(materia);

                inputNombre.clear();
                inputDocente.clear();

                actualizarResumen();
            }
        });

        VBox contenedorFormulario = new VBox(10,
                labelFormulario,
                inputNombre,
                inputDocente,
                btnAgregar
        );
        contenedorFormulario.setPadding(new Insets(15));
        contenedorFormulario.setStyle("""
                -fx-background-color: white;
                -fx-background-radius: 10;
                -fx-border-radius: 10;
                -fx-border-color: #dddddd;
        """);

        listaMaterias.setPrefHeight(500);

        listaMaterias.setOnMouseClicked(e -> {
            Materia seleccionada = listaMaterias.getSelectionModel().getSelectedItem();

            if (seleccionada != null) {
                seleccionarMateria(seleccionada);
            }
        });

        TextField inputSesion = new TextField();
        inputSesion.setPromptText("Tema de la sesión");

        Button btnAgregarSesion = new Button("Agregar sesión");

        btnAgregarSesion.setOnAction(e -> {
            if (materiaSeleccionada == null) {
                mostrarAlerta("Primero selecciona una materia.");
                return;
            }

            String tema = inputSesion.getText().trim();

            if (!tema.isEmpty()) {
                SesionClase sesion = new SesionClase(tema);
                materiaSeleccionada.agregarSesion(sesion);

                listaSesiones.getItems().setAll(materiaSeleccionada.getSesiones());
                inputSesion.clear();

                actualizarResumen();
            }
        });

        listaSesiones.setPrefHeight(220);

        listaSesiones.setOnMouseClicked(e -> {
            SesionClase seleccionada = listaSesiones.getSelectionModel().getSelectedItem();

            if (seleccionada != null) {
                seleccionarSesion(seleccionada);
            }
        });

        TextField inputActividad = new TextField();
        inputActividad.setPromptText("Actividad");

        ComboBox<String> comboTipo = new ComboBox<>();
        comboTipo.getItems().addAll("Deber", "Taller", "Mini prueba", "Proyecto", "Pendiente");
        comboTipo.setPromptText("Tipo");

        DatePicker datePicker = new DatePicker();

        Button btnAgregarActividad = new Button("Agregar actividad");

        btnAgregarActividad.setOnAction(e -> {
            if (sesionSeleccionada == null) {
                mostrarAlerta("Primero selecciona una sesión.");
                return;
            }

            String tituloAct = inputActividad.getText().trim();
            String tipo = comboTipo.getValue();
            LocalDate fecha = datePicker.getValue();

            if (tituloAct.isEmpty()) {
                mostrarAlerta("Escribe el título de la actividad.");
                return;
            }

            if (tipo == null) {
                mostrarAlerta("Selecciona el tipo de actividad.");
                return;
            }

            if (fecha == null) {
                mostrarAlerta("Selecciona la fecha límite.");
                return;
            }

            Actividad actividad = new Actividad(tituloAct, tipo, fecha);
            sesionSeleccionada.agregarActividad(actividad);

            listaActividades.getItems().setAll(sesionSeleccionada.getActividades());

            inputActividad.clear();
            comboTipo.setValue(null);
            datePicker.setValue(null);

            actualizarResumen();
        });

        listaActividades.setPrefHeight(180);

        listaActividades.setOnMouseClicked(e -> {
            Actividad act = listaActividades.getSelectionModel().getSelectedItem();

            if (act != null) {
                checkActividadCompletada.setSelected(act.isCompletada());
                detalleActividad.setText(act.toString());
            }
        });

        checkActividadCompletada.setOnAction(e -> {
            Actividad act = listaActividades.getSelectionModel().getSelectedItem();
            if (act != null) {
                act.setCompletada(checkActividadCompletada.isSelected());
                listaActividades.refresh();
                detalleActividad.setText(act.toString());
                actualizarResumen();
            }
        });

        checkPreClase.setOnAction(e -> {
            SesionClase seleccionada = listaSesiones.getSelectionModel().getSelectedItem();
            if (seleccionada != null) {
                seleccionada.setPreClase(checkPreClase.isSelected());
                listaSesiones.refresh();
            }
        });

        checkClase.setOnAction(e -> {
            SesionClase seleccionada = listaSesiones.getSelectionModel().getSelectedItem();
            if (seleccionada != null) {
                seleccionada.setClase(checkClase.isSelected());
                listaSesiones.refresh();
            }
        });

        checkPostClase.setOnAction(e -> {
            SesionClase seleccionada = listaSesiones.getSelectionModel().getSelectedItem();
            if (seleccionada != null) {
                seleccionada.setPostClase(checkPostClase.isSelected());
                listaSesiones.refresh();
            }
        });

        listaResumen.setOnMouseClicked(e -> {
            if (e.getButton() == MouseButton.PRIMARY && e.getClickCount() == 2) {
                ActividadResumen item = listaResumen.getSelectionModel().getSelectedItem();
                if (item != null) {
                    navegarADetalle(item);
                }
            }
        });

        VBox panelIzquierdo = new VBox(12,
                new Label("Materias registradas"),
                listaMaterias
        );
        panelIzquierdo.setPadding(new Insets(15));
        panelIzquierdo.setStyle("""
                -fx-background-color: white;
                -fx-background-radius: 10;
                -fx-border-radius: 10;
                -fx-border-color: #dddddd;
        """);
        panelIzquierdo.setPrefWidth(360);

        detalleNombre.setFont(new Font("Arial", 22));
        detalleNombre.setStyle("-fx-font-weight: bold;");
        detalleDocente.setStyle("-fx-text-fill: #555555;");

        Label tituloChecklist = new Label("Checklist de sesión");
        tituloChecklist.setFont(new Font("Arial", 16));

        VBox panelChecklist = new VBox(10,
                tituloChecklist,
                detalleSesion,
                checkPreClase,
                checkClase,
                checkPostClase
        );
        panelChecklist.setPadding(new Insets(10));
        panelChecklist.setStyle("""
                -fx-background-color: #fafafa;
                -fx-background-radius: 8;
                -fx-border-radius: 8;
                -fx-border-color: #dddddd;
        """);

        Label tituloActividades = new Label("Actividades de la sesión");
        tituloActividades.setFont(new Font("Arial", 16));

        VBox panelActividades = new VBox(10,
                tituloActividades,
                inputActividad,
                comboTipo,
                datePicker,
                btnAgregarActividad,
                listaActividades,
                detalleActividad,
                checkActividadCompletada
        );
        panelActividades.setPadding(new Insets(10));
        panelActividades.setStyle("""
                -fx-background-color: #fafafa;
                -fx-background-radius: 8;
                -fx-border-radius: 8;
                -fx-border-color: #dddddd;
        """);

        VBox panelDerecho = new VBox(15,
                detalleNombre,
                detalleDocente,
                new Separator(),
                new Label("Sesiones"),
                inputSesion,
                btnAgregarSesion,
                listaSesiones,
                panelChecklist,
                panelActividades
        );
        panelDerecho.setPadding(new Insets(15));
        panelDerecho.setStyle("""
                -fx-background-color: white;
                -fx-background-radius: 10;
                -fx-border-radius: 10;
                -fx-border-color: #dddddd;
        """);
        panelDerecho.setPrefWidth(650);

        HBox layout = new HBox(15, panelIzquierdo, panelDerecho);
        HBox.setHgrow(panelDerecho, Priority.ALWAYS);
        VBox.setVgrow(listaSesiones, Priority.NEVER);

        VBox root = new VBox(20,
                titulo,
                subtitulo,
                panelResumen,
                contenedorFormulario,
                layout
        );
        root.setPadding(new Insets(25));
        root.setStyle("-fx-background-color: #f5f5f5;");

        ScrollPane scrollPane = new ScrollPane(root);
        scrollPane.setFitToWidth(true);
        scrollPane.setPannable(true);

        Scene scene = new Scene(scrollPane, 1100, 800);

        stage.setTitle("StudyFlow");
        stage.setScene(scene);
        stage.show();

        actualizarResumen();
    }

    private void actualizarResumen() {

        int atrasadas = 0;
        int hoy = 0;
        int proximas = 0;

        LocalDate hoyFecha = LocalDate.now();
        List<ActividadResumen> resumenes = new ArrayList<>();

        for (Materia materia : materias) {
            for (SesionClase sesion : materia.getSesiones()) {
                for (Actividad actividad : sesion.getActividades()) {

                    if (actividad.isCompletada()) {
                        continue;
                    }

                    LocalDate fecha = actividad.getFechaLimite();
                    if (fecha == null) {
                        continue;
                    }

                    String mensaje;
                    String fechaTexto = fecha.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));

                    if (fecha.isBefore(hoyFecha)) {
                        atrasadas++;
                        mensaje = "🔴 " + materia.getNombre()
                                + " | " + sesion.getTema()
                                + " | " + actividad.getTitulo()
                                + " | venció: " + fechaTexto;
                        resumenes.add(new ActividadResumen(materia, sesion, actividad, mensaje));

                    } else if (fecha.isEqual(hoyFecha)) {
                        hoy++;
                        mensaje = "🟡 " + materia.getNombre()
                                + " | " + sesion.getTema()
                                + " | " + actividad.getTitulo()
                                + " | vence hoy";
                        resumenes.add(new ActividadResumen(materia, sesion, actividad, mensaje));

                    } else if (!fecha.isAfter(hoyFecha.plusDays(7))) {
                        proximas++;
                        mensaje = "🔵 " + materia.getNombre()
                                + " | " + sesion.getTema()
                                + " | " + actividad.getTitulo()
                                + " | vence: " + fechaTexto;
                        resumenes.add(new ActividadResumen(materia, sesion, actividad, mensaje));
                    }
                }
            }
        }

        resumenAtrasadas.setText("🔴 Atrasadas: " + atrasadas);
        resumenHoy.setText("🟡 Hoy: " + hoy);
        resumenProximas.setText("🔵 Próximas: " + proximas);

        listaResumen.getItems().setAll(resumenes);
    }

    private void navegarADetalle(ActividadResumen item) {
        seleccionarMateria(item.getMateria());
        seleccionarSesion(item.getSesion());

        listaActividades.getSelectionModel().select(item.getActividad());
        listaActividades.scrollTo(item.getActividad());

        Actividad act = item.getActividad();
        checkActividadCompletada.setSelected(act.isCompletada());
        detalleActividad.setText(act.toString());
    }

    private void seleccionarMateria(Materia materia) {
        materiaSeleccionada = materia;
        sesionSeleccionada = null;

        listaMaterias.getSelectionModel().select(materia);
        listaMaterias.scrollTo(materia);

        detalleNombre.setText(materia.getNombre());

        if (materia.getDocente() == null || materia.getDocente().isBlank()) {
            detalleDocente.setText("Docente: -");
        } else {
            detalleDocente.setText("Docente: " + materia.getDocente());
        }

        listaSesiones.getItems().setAll(materia.getSesiones());
        listaActividades.getItems().clear();

        detalleSesion.setText("Selecciona una sesión");
        detalleActividad.setText("Selecciona una actividad");

        checkPreClase.setSelected(false);
        checkClase.setSelected(false);
        checkPostClase.setSelected(false);
        checkActividadCompletada.setSelected(false);
    }

    private void seleccionarSesion(SesionClase sesion) {
        sesionSeleccionada = sesion;

        listaSesiones.getSelectionModel().select(sesion);
        listaSesiones.scrollTo(sesion);

        detalleSesion.setText("Sesión: " + sesion.getTema());
        checkPreClase.setSelected(sesion.isPreClase());
        checkClase.setSelected(sesion.isClase());
        checkPostClase.setSelected(sesion.isPostClase());

        listaActividades.getItems().setAll(sesion.getActividades());

        detalleActividad.setText("Selecciona una actividad");
        checkActividadCompletada.setSelected(false);
    }

    private void mostrarAlerta(String mensaje) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Atención");
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch();
    }
}