package com.studyflow.studyflow;

import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import javafx.geometry.Rectangle2D;
import javafx.stage.Screen;
import model.*;
import service.NotificacionService;
import service.PersistenceService;
import service.ResumenService;
import service.ValidacionService;
import util.AlertUtil;
import util.StyleUtil;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class HelloApplication extends Application {

    private static final String COLOR_UDLA_ROJO = StyleUtil.COLOR_UDLA_ROJO;
    private static final String COLOR_FONDO = StyleUtil.COLOR_FONDO;
    private static final String COLOR_NEGRO = StyleUtil.COLOR_NEGRO;

    private static final String CAT_MATERIALES = "Materiales y recursos";
    private static final String CAT_PRE = "Actividades pre-sesión";
    private static final String CAT_EN = "Actividades en sesión";
    private static final String CAT_POST = "Actividades post-sesión";

    private enum Pagina {
        INICIO,
        RESUMEN,
        MATERIA,
        HORARIO,
        CARGA_ACADEMICA,
        NOTIFICACIONES
    }

    private final ObservableList<Materia> materias = FXCollections.observableArrayList();
    private final ObservableList<BloqueHorario> bloquesHorario = FXCollections.observableArrayList();

    private final ListView<Materia> listaMaterias = new ListView<>();
    private final ListView<Materia> listaMateriasCarga = new ListView<>();
    private final ListView<ActividadResumen> listaResumen = new ListView<>();
    private final ListView<Semana> listaSemanas = new ListView<>();
    private final ListView<Actividad> listaActividades = new ListView<>();
    private final ListView<BloqueHorario> listaBloquesCarga = new ListView<>();

    private final Label resumenAtrasadas = new Label("🔴 Atrasadas: 0");
    private final Label resumenHoy = new Label("🟡 Hoy: 0");
    private final Label resumenProximas = new Label("🔵 Próximas: 0");

    private final Label detalleNombre = new Label("Selecciona una materia");
    private final Label detalleDocente = new Label("Docente: -");

    private final ComboBox<Parcial> comboParcial = new ComboBox<>();
    private final Label detalleSemana = new Label("Selecciona una semana");
    private final Label detalleActividad = new Label("Selecciona una actividad");
    private final TextArea detalleDescripcionActividad = new TextArea();

    private final ComboBox<String> comboFiltroCategoria = new ComboBox<>();
    private final CheckBox checkActividadCompletada = new CheckBox("Actividad completada");

    private final ComboBox<Materia> comboMateriaHorario = new ComboBox<>();
    private final Label labelDocenteHorario = new Label("Docente: -");

    private final StackPane contenedorPaginas = new StackPane();

    private final HBox barraDiasHorario = new HBox(8);
    private final VBox contenedorClasesDelDia = new VBox(12);
    private final List<String> diasSemana = List.of("Lunes", "Martes", "Miércoles", "Jueves", "Viernes", "Sábado");
    private String diaSeleccionadoHorario = "Lunes";

    private final VBox contenedorNotificaciones = new VBox(10);

    private VBox paginaInicio;
    private VBox paginaResumen;
    private VBox paginaMateria;
    private VBox paginaHorario;
    private VBox paginaCargaAcademica;
    private VBox paginaNotificaciones;

    private Parcial parcialSeleccionado;
    private Semana semanaSeleccionada;

    private PreferenciasUsuario preferenciasUsuario = new PreferenciasUsuario();

    private final DateTimeFormatter formatterHora = DateTimeFormatter.ofPattern("HH:mm");

    @Override
    public void start(Stage stage) {
        inicializarBindings();
        cargarDatos();

        paginaInicio = construirPaginaInicio();
        paginaResumen = construirPaginaResumen();
        paginaMateria = construirPaginaMateria();
        paginaHorario = construirPaginaHorario();
        paginaCargaAcademica = construirPaginaCargaAcademica();
        paginaNotificaciones = construirPaginaNotificaciones();

        contenedorPaginas.getChildren().addAll(
                paginaInicio,
                paginaResumen,
                paginaMateria,
                paginaHorario,
                paginaCargaAcademica,
                paginaNotificaciones
        );

        StackPane root = new StackPane(contenedorPaginas);
        root.setStyle("-fx-background-color: " + COLOR_FONDO + ";");

        Rectangle2D bounds = Screen.getPrimary().getVisualBounds();

        double appWidth = Math.min(390, bounds.getWidth() - 20);
        double appHeight = Math.min(844, bounds.getHeight() - 20);

        Scene scene = new Scene(root, appWidth, appHeight);

        stage.setTitle("StudyFlow");
        stage.setScene(scene);
        stage.setResizable(false);
        stage.setWidth(appWidth);
        stage.setHeight(appHeight);
        stage.centerOnScreen();
        stage.show();

        mostrarConfiguracionInicialSiHaceFalta();
        mostrarPagina(Pagina.INICIO);

        stage.setOnCloseRequest(event -> guardarDatos());
    }

    private void inicializarBindings() {
        listaMaterias.setItems(materias);
        listaMateriasCarga.setItems(materias);
        listaBloquesCarga.setItems(bloquesHorario);
        comboMateriaHorario.setItems(materias);

        configurarListaMateriasComoTarjetas(listaMaterias);
        configurarListaMateriasComoTarjetas(listaMateriasCarga);
    }

    private void mostrarPagina(Pagina pagina) {
        paginaInicio.setVisible(false);
        paginaInicio.setManaged(false);

        paginaResumen.setVisible(false);
        paginaResumen.setManaged(false);

        paginaMateria.setVisible(false);
        paginaMateria.setManaged(false);

        paginaHorario.setVisible(false);
        paginaHorario.setManaged(false);

        paginaCargaAcademica.setVisible(false);
        paginaCargaAcademica.setManaged(false);

        paginaNotificaciones.setVisible(false);
        paginaNotificaciones.setManaged(false);

        switch (pagina) {
            case INICIO -> {
                paginaInicio.setVisible(true);
                paginaInicio.setManaged(true);
                actualizarResumen();
                refrescarHorarios();
                refrescarNotificaciones();
            }
            case RESUMEN -> {
                paginaResumen.setVisible(true);
                paginaResumen.setManaged(true);
                actualizarResumen();
            }
            case MATERIA -> {
                paginaMateria.setVisible(true);
                paginaMateria.setManaged(true);
            }
            case HORARIO -> {
                paginaHorario.setVisible(true);
                paginaHorario.setManaged(true);
                construirBarraDiasHorario();
                refrescarHorarios();
            }
            case CARGA_ACADEMICA -> {
                paginaCargaAcademica.setVisible(true);
                paginaCargaAcademica.setManaged(true);
                listaMateriasCarga.refresh();
                listaBloquesCarga.refresh();
            }
            case NOTIFICACIONES -> {
                paginaNotificaciones.setVisible(true);
                paginaNotificaciones.setManaged(true);
                refrescarNotificaciones();
            }
        }
    }

    private VBox construirPaginaInicio() {
        Label titulo = new Label("StudyFlow");
        titulo.setFont(new Font("Arial", 28));
        titulo.setStyle("-fx-text-fill: " + COLOR_NEGRO + "; -fx-font-weight: bold;");

        Label subtitulo = new Label("Tus materias");
        subtitulo.setStyle("-fx-text-fill: #6E6E73; -fx-font-size: 14px;");

        Label labelMaterias = new Label("Materias cargadas");
        labelMaterias.setFont(new Font("Arial", 18));
        labelMaterias.setStyle("-fx-font-weight: bold; -fx-text-fill: " + COLOR_NEGRO + ";");

        listaMaterias.setPrefHeight(460);
        listaMaterias.setOnMouseClicked(e -> {
            if (e.getButton() == MouseButton.PRIMARY && e.getClickCount() == 2) {
                Materia seleccionada = listaMaterias.getSelectionModel().getSelectedItem();
                if (seleccionada != null) {
                    seleccionarMateria(seleccionada);
                    mostrarPagina(Pagina.MATERIA);
                }
            }
        });

        VBox panelMaterias = new VBox(12, labelMaterias, listaMaterias);
        panelMaterias.setPadding(new Insets(18));
        panelMaterias.setStyle(cardStyle());

        Button btnCalendario = new Button("Calendario");
        estilizarBotonPrincipal(btnCalendario);
        btnCalendario.setMaxWidth(Double.MAX_VALUE);
        btnCalendario.setOnAction(e -> mostrarPagina(Pagina.HORARIO));

        Button btnResumen = new Button("Resumen de actividades");
        estilizarBotonSecundario(btnResumen);
        btnResumen.setMaxWidth(Double.MAX_VALUE);
        btnResumen.setOnAction(e -> mostrarPagina(Pagina.RESUMEN));

        Button btnNotificaciones = new Button("Notificaciones");
        estilizarBotonSecundario(btnNotificaciones);
        btnNotificaciones.setMaxWidth(Double.MAX_VALUE);
        btnNotificaciones.setOnAction(e -> mostrarPagina(Pagina.NOTIFICACIONES));

        VBox acciones = new VBox(12, btnCalendario, btnNotificaciones);

        VBox pagina = new VBox(20, titulo, subtitulo, panelMaterias, acciones);
        pagina.setPadding(new Insets(18));

        return envolverEnScroll(pagina);
    }

    private VBox construirPaginaResumen() {
        Button btnVolver = crearBotonVolver(() -> mostrarPagina(Pagina.INICIO));

        Label titulo = new Label("Resumen de actividades");
        titulo.setFont(new Font("Arial", 24));
        titulo.setStyle("-fx-text-fill: " + COLOR_NEGRO + "; -fx-font-weight: bold;");

        resumenAtrasadas.setStyle("-fx-font-size: 15px; -fx-font-weight: bold;");
        resumenHoy.setStyle("-fx-font-size: 15px; -fx-font-weight: bold;");
        resumenProximas.setStyle("-fx-font-size: 15px; -fx-font-weight: bold;");

        VBox panelContadores = new VBox(10, resumenAtrasadas, resumenHoy, resumenProximas);
        panelContadores.setPadding(new Insets(18));
        panelContadores.setStyle(cardStyle());

        listaResumen.setPrefHeight(320);
        listaResumen.setMinHeight(260);
        listaResumen.setStyle("""
            -fx-background-color: transparent;
            -fx-control-inner-background: transparent;
            """);
        listaResumen.setOnMouseClicked(e -> {
            if (e.getButton() == MouseButton.PRIMARY && e.getClickCount() == 2) {
                ActividadResumen item = listaResumen.getSelectionModel().getSelectedItem();
                if (item != null) {
                    navegarADetalle(item);
                }
            }
        });

        VBox panelLista = new VBox(12, new Label("Pendientes"), listaResumen);
        panelLista.setPadding(new Insets(18));
        panelLista.setStyle(cardStyle());

        VBox pagina = new VBox(20, btnVolver, titulo, panelContadores, panelLista);
        pagina.setPadding(new Insets(18));

        return envolverEnScroll(pagina);
    }

    private VBox construirPaginaMateria() {
        Button btnVolver = crearBotonVolver(() -> mostrarPagina(Pagina.INICIO));

        Label tituloPagina = new Label("Detalle de materia");
        tituloPagina.setFont(new Font("Arial", 24));
        tituloPagina.setStyle("-fx-text-fill: " + COLOR_NEGRO + "; -fx-font-weight: bold;");

        detalleNombre.setFont(new Font("Arial", 22));
        detalleNombre.setStyle("-fx-font-weight: bold; -fx-text-fill: " + COLOR_NEGRO + ";");
        detalleDocente.setStyle("-fx-text-fill: #6E6E73;");

        VBox panelHeaderMateria = new VBox(8, btnVolver, tituloPagina, detalleNombre, detalleDocente);
        panelHeaderMateria.setPadding(new Insets(18));
        panelHeaderMateria.setStyle(cardStyle());

        Label labelParcial = new Label("Parcial");
        labelParcial.setFont(new Font("Arial", 16));
        labelParcial.setStyle("-fx-font-weight: bold;");

        comboParcial.setOnAction(e -> {
            Parcial seleccionado = comboParcial.getValue();
            if (seleccionado != null) {
                seleccionarParcial(seleccionado);
            }
        });

        TextField inputSemana = new TextField();
        inputSemana.setPromptText("Nombre de la semana");

        Button btnAgregarSemana = new Button("Agregar semana");
        estilizarBotonPrincipal(btnAgregarSemana);

        Button btnEliminarSemana = new Button("Eliminar semana");
        estilizarBotonPeligro(btnEliminarSemana);

        VBox accionesSemana = new VBox(10, btnAgregarSemana, btnEliminarSemana);

        listaSemanas.setPrefHeight(120);
        listaSemanas.setMinHeight(100);
        listaSemanas.setOnMouseClicked(e -> {
            Semana seleccionada = listaSemanas.getSelectionModel().getSelectedItem();
            if (seleccionada != null) {
                seleccionarSemana(seleccionada);
            }
        });

        btnAgregarSemana.setOnAction(e -> agregarSemana(inputSemana));
        btnEliminarSemana.setOnAction(e -> eliminarSemana());

        VBox panelParcialSemanas = new VBox(
                10,
                labelParcial,
                comboParcial,
                new Label("Semanas"),
                inputSemana,
                accionesSemana,
                listaSemanas
        );
        panelParcialSemanas.setPadding(new Insets(18));
        panelParcialSemanas.setStyle(cardStyle());

        Label tituloSemana = new Label("Semana seleccionada");
        tituloSemana.setFont(new Font("Arial", 16));
        tituloSemana.setStyle("-fx-font-weight: bold;");
        detalleSemana.setStyle("-fx-font-weight: bold; -fx-text-fill: " + COLOR_NEGRO + ";");

        VBox panelSemana = new VBox(10, tituloSemana, detalleSemana);
        panelSemana.setPadding(new Insets(18));
        panelSemana.setStyle(cardStyleSuave());

        Label tituloActividades = new Label("Actividades");
        tituloActividades.setFont(new Font("Arial", 16));
        tituloActividades.setStyle("-fx-font-weight: bold;");

        TextField inputActividad = new TextField();
        inputActividad.setPromptText("Título de la actividad");

        TextArea inputDescripcion = new TextArea();
        inputDescripcion.setPromptText("Descripción");
        inputDescripcion.setPrefRowCount(3);
        inputDescripcion.setWrapText(true);

        ComboBox<String> comboCategoria = new ComboBox<>();
        comboCategoria.getItems().addAll(CAT_MATERIALES, CAT_PRE, CAT_EN, CAT_POST);
        comboCategoria.setPromptText("Categoría");

        DatePicker datePicker = new DatePicker();
        datePicker.setPromptText("Fecha límite");

        TextField inputHora = new TextField();
        inputHora.setPromptText("Hora límite (HH:mm)");

        comboFiltroCategoria.getItems().setAll("Todas", CAT_MATERIALES, CAT_PRE, CAT_EN, CAT_POST);
        comboFiltroCategoria.setValue("Todas");
        comboFiltroCategoria.setOnAction(e -> refrescarListaActividades());

        Button btnAgregarActividad = new Button("Agregar actividad");
        estilizarBotonPrincipal(btnAgregarActividad);

        Button btnEliminarActividad = new Button("Eliminar actividad");
        estilizarBotonPeligro(btnEliminarActividad);

        VBox accionesActividad = new VBox(10, btnAgregarActividad, btnEliminarActividad);

        listaActividades.setPrefHeight(150);
        listaActividades.setMinHeight(120);
        listaActividades.setOnMouseClicked(e -> {
            Actividad act = listaActividades.getSelectionModel().getSelectedItem();
            if (act != null) {
                checkActividadCompletada.setSelected(act.isCompletada());
                detalleActividad.setText(act.toString());
                detalleDescripcionActividad.setText(act.getDescripcion() == null ? "" : act.getDescripcion());
            }
        });

        btnAgregarActividad.setOnAction(e ->
                agregarActividad(inputActividad, inputDescripcion, comboCategoria, datePicker, inputHora)
        );
        btnEliminarActividad.setOnAction(e -> eliminarActividad());

        checkActividadCompletada.setOnAction(e -> marcarActividadCompletada());

        detalleDescripcionActividad.setEditable(false);
        detalleDescripcionActividad.setWrapText(true);
        detalleDescripcionActividad.setPrefRowCount(3);

        VBox panelActividades = new VBox(
                10,
                tituloActividades,
                inputActividad,
                inputDescripcion,
                comboCategoria,
                datePicker,
                inputHora,
                new Label("Filtrar actividades"),
                comboFiltroCategoria,
                accionesActividad,
                listaActividades,
                detalleActividad,
                new Label("Descripción"),
                detalleDescripcionActividad,
                checkActividadCompletada
        );
        panelActividades.setPadding(new Insets(18));
        panelActividades.setStyle(cardStyle());

        VBox pagina = new VBox(16, panelHeaderMateria, panelParcialSemanas, panelSemana, panelActividades);
        pagina.setPadding(new Insets(18));

        return envolverEnScroll(pagina);
    }

    private VBox construirPaginaHorario() {
        Button btnVolver = crearBotonVolver(() -> mostrarPagina(Pagina.INICIO));

        Label titulo = new Label("Calendario académico");
        titulo.setFont(new Font("Arial", 24));
        titulo.setStyle("-fx-text-fill: " + COLOR_NEGRO + "; -fx-font-weight: bold;");

        Label subtitulo = new Label("Visualiza tus clases por día");
        subtitulo.setStyle("-fx-text-fill: #6E6E73;");

        construirBarraDiasHorario();

        ScrollPane scrollDias = new ScrollPane(barraDiasHorario);
        scrollDias.setFitToHeight(true);
        scrollDias.setFitToWidth(false);
        scrollDias.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollDias.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollDias.setPannable(true);
        scrollDias.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        scrollDias.setPrefHeight(72);

        VBox panelSelectorDia = new VBox(10, new Label("Selecciona un día"), scrollDias);
        panelSelectorDia.setPadding(new Insets(18));
        panelSelectorDia.setStyle(cardStyle());

        contenedorClasesDelDia.setPadding(new Insets(4, 0, 4, 0));

        VBox panelAgenda = new VBox(12, new Label("Tus clases del día"), contenedorClasesDelDia);
        panelAgenda.setPadding(new Insets(18));
        panelAgenda.setStyle(cardStyle());

        Button btnCargaAcademica = new Button("Carga académica");
        estilizarBotonPrincipal(btnCargaAcademica);
        btnCargaAcademica.setMaxWidth(Double.MAX_VALUE);
        btnCargaAcademica.setOnAction(e -> mostrarPagina(Pagina.CARGA_ACADEMICA));

        VBox acciones = new VBox(10, btnCargaAcademica);

        VBox pagina = new VBox(20, btnVolver, titulo, subtitulo, panelSelectorDia, panelAgenda, acciones);
        pagina.setPadding(new Insets(18));

        return envolverEnScroll(pagina);
    }

    private VBox construirPaginaCargaAcademica() {
        Button btnVolver = crearBotonVolver(() -> mostrarPagina(Pagina.HORARIO));

        Label titulo = new Label("Carga académica");
        titulo.setFont(new Font("Arial", 24));
        titulo.setStyle("-fx-text-fill: " + COLOR_NEGRO + "; -fx-font-weight: bold;");

        Label subtitulo = new Label("Agrega materias y configura el horario");
        subtitulo.setStyle("-fx-text-fill: #6E6E73;");

        TextField inputNombreMateria = new TextField();
        inputNombreMateria.setPromptText("Nombre de la materia");

        TextField inputDocenteMateria = new TextField();
        inputDocenteMateria.setPromptText("Docente / Instructor");

        Button btnAgregarMateria = new Button("Agregar materia");
        estilizarBotonPrincipal(btnAgregarMateria);
        btnAgregarMateria.setMaxWidth(Double.MAX_VALUE);

        Button btnEliminarMateria = new Button("Eliminar materia seleccionada");
        estilizarBotonPeligro(btnEliminarMateria);
        btnEliminarMateria.setMaxWidth(Double.MAX_VALUE);

        listaMateriasCarga.setPrefHeight(140);
        listaMateriasCarga.setMinHeight(110);

        btnAgregarMateria.setOnAction(e -> agregarMateria(inputNombreMateria, inputDocenteMateria));
        btnEliminarMateria.setOnAction(e -> eliminarMateria());

        VBox panelMaterias = new VBox(
                10,
                new Label("Agregar materia"),
                inputNombreMateria,
                inputDocenteMateria,
                btnAgregarMateria,
                new Label("Materias registradas"),
                listaMateriasCarga,
                btnEliminarMateria
        );
        panelMaterias.setPadding(new Insets(18));
        panelMaterias.setStyle(cardStyle());

        comboMateriaHorario.setPromptText("Selecciona una materia");
        comboMateriaHorario.setOnAction(e -> actualizarDocenteHorario());

        ComboBox<String> comboDia = new ComboBox<>();
        comboDia.getItems().addAll("Lunes", "Martes", "Miércoles", "Jueves", "Viernes", "Sábado");
        comboDia.setPromptText("Día");

        TextField inputHoraInicio = new TextField();
        inputHoraInicio.setPromptText("Hora inicio (HH:mm)");

        TextField inputHoraFin = new TextField();
        inputHoraFin.setPromptText("Hora fin (HH:mm)");

        TextField inputAula = new TextField();
        inputAula.setPromptText("Aula");

        ColorPicker colorPicker = new ColorPicker(javafx.scene.paint.Color.web(COLOR_UDLA_ROJO));

        Button btnAgregarBloque = new Button("Agregar bloque al horario");
        estilizarBotonPrincipal(btnAgregarBloque);
        btnAgregarBloque.setMaxWidth(Double.MAX_VALUE);

        Button btnEliminarBloque = new Button("Eliminar bloque seleccionado");
        estilizarBotonPeligro(btnEliminarBloque);
        btnEliminarBloque.setMaxWidth(Double.MAX_VALUE);

        listaBloquesCarga.setPrefHeight(140);
        listaBloquesCarga.setMinHeight(110);

        btnAgregarBloque.setOnAction(e ->
                agregarBloqueHorario(comboDia, inputHoraInicio, inputHoraFin, inputAula, colorPicker)
        );
        btnEliminarBloque.setOnAction(e -> eliminarBloqueHorario());

        VBox panelBloques = new VBox(
                10,
                new Label("Agregar bloque al horario"),
                comboMateriaHorario,
                labelDocenteHorario,
                comboDia,
                inputHoraInicio,
                inputHoraFin,
                inputAula,
                new Label("Color"),
                colorPicker,
                btnAgregarBloque,
                new Label("Bloques del horario"),
                listaBloquesCarga,
                btnEliminarBloque
        );
        panelBloques.setPadding(new Insets(18));
        panelBloques.setStyle(cardStyle());

        VBox pagina = new VBox(16, btnVolver, titulo, subtitulo, panelMaterias, panelBloques);
        pagina.setPadding(new Insets(18));

        return envolverEnScroll(pagina);
    }

    private VBox construirPaginaNotificaciones() {
        Button btnVolver = crearBotonVolver(() -> mostrarPagina(Pagina.INICIO));

        Label titulo = new Label("Notificaciones");
        titulo.setFont(new Font("Arial", 24));
        titulo.setStyle("-fx-text-fill: " + COLOR_NEGRO + "; -fx-font-weight: bold;");

        Label subtitulo = new Label("Recordatorios y sugerencias inteligentes");
        subtitulo.setStyle("-fx-text-fill: #6E6E73;");

        contenedorNotificaciones.setPadding(new Insets(4, 0, 4, 0));

        VBox panel = new VBox(12, contenedorNotificaciones);
        panel.setPadding(new Insets(18));
        panel.setStyle(cardStyle());

        VBox pagina = new VBox(20, btnVolver, titulo, subtitulo, panel);
        pagina.setPadding(new Insets(18));

        return envolverEnScroll(pagina);
    }

    private VBox envolverEnScroll(VBox contenido) {
        ScrollPane scroll = new ScrollPane(contenido);
        scroll.setFitToWidth(true);
        scroll.setFitToHeight(false);
        scroll.setPannable(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scroll.setStyle("-fx-background: transparent; -fx-background-color: transparent;");

        contenido.setFillWidth(true);

        VBox wrapper = new VBox(scroll);
        wrapper.setFillWidth(true);
        VBox.setVgrow(scroll, Priority.ALWAYS);
        return wrapper;
    }

    private Button crearBotonVolver(Runnable accion) {
        Button btnVolver = new Button("← Volver");
        estilizarBotonSecundario(btnVolver);
        btnVolver.setOnAction(e -> accion.run());
        return btnVolver;
    }

    private void agregarMateria(TextField inputNombreMateria, TextField inputDocenteMateria) {
        String nombre = inputNombreMateria.getText().trim();
        String docente = inputDocenteMateria.getText().trim();

        if (nombre.isEmpty()) {
            mostrarAlerta("Escribe el nombre de la materia.");
            return;
        }

        Materia materia = new Materia(nombre, docente);
        materias.add(materia);

        inputNombreMateria.clear();
        inputDocenteMateria.clear();

        actualizarResumen();
        refrescarHorarios();
        guardarDatos();
    }

    private void eliminarMateria() {
        Materia seleccionada = listaMateriasCarga.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta("Selecciona una materia para eliminar.");
            return;
        }

        if (confirmarEliminacion("¿Seguro que deseas eliminar la materia \"" + seleccionada.getNombre() + "\"?\nTambién se eliminarán sus bloques del horario.")) {
            return;
        }

        materias.remove(seleccionada);
        bloquesHorario.removeIf(b ->
                b.getMateria().equals(seleccionada.getNombre()) &&
                        b.getDocente().equals(seleccionada.getDocente())
        );

        if (comboMateriaHorario.getValue() == seleccionada) {
            comboMateriaHorario.setValue(null);
            labelDocenteHorario.setText("Docente: -");
        }

        actualizarResumen();
        refrescarHorarios();
        guardarDatos();
    }

    private void actualizarDocenteHorario() {
        Materia materia = comboMateriaHorario.getValue();
        if (materia == null || materia.getDocente() == null || materia.getDocente().isBlank()) {
            labelDocenteHorario.setText("Docente: -");
        } else {
            labelDocenteHorario.setText("Docente: " + materia.getDocente());
        }
    }

    private void agregarBloqueHorario(
            ComboBox<String> comboDia,
            TextField inputHoraInicio,
            TextField inputHoraFin,
            TextField inputAula,
            ColorPicker colorPicker
    ) {
        if (materias.isEmpty()) {
            mostrarAlerta("Primero agrega al menos una materia.");
            return;
        }

        Materia materiaHorario = comboMateriaHorario.getValue();
        String dia = comboDia.getValue();
        String aula = inputAula.getText().trim();
        String color = toHex(colorPicker.getValue());

        if (materiaHorario == null) {
            mostrarAlerta("Selecciona una materia.");
            return;
        }

        if (dia == null) {
            mostrarAlerta("Selecciona el día.");
            return;
        }

        LocalTime inicio = ValidacionService.parseHora(inputHoraInicio.getText());
        LocalTime fin = ValidacionService.parseHora(inputHoraFin.getText());

        if (inicio == null || fin == null) {
            mostrarAlerta("Las horas deben estar en formato HH:mm. Ejemplo: 07:00");
            return;
        }

        if (!ValidacionService.esRangoHoraValido(inicio, fin)) {
            mostrarAlerta("La hora fin debe ser mayor que la hora inicio.");
            return;
        }

        BloqueHorario bloque = new BloqueHorario(
                materiaHorario.getNombre(),
                materiaHorario.getDocente(),
                dia,
                inicio,
                fin,
                aula,
                color
        );

        bloquesHorario.add(bloque);

        comboMateriaHorario.setValue(null);
        comboDia.setValue(null);
        inputHoraInicio.clear();
        inputHoraFin.clear();
        inputAula.clear();
        labelDocenteHorario.setText("Docente: -");

        refrescarHorarios();
        guardarDatos();
    }

    private void eliminarBloqueHorario() {
        BloqueHorario seleccionado = listaBloquesCarga.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta("Selecciona un bloque para eliminar.");
            return;
        }

        if (confirmarEliminacion("¿Seguro que deseas eliminar el bloque de \"" + seleccionado.getMateria() + "\"?")) {
            return;
        }

        bloquesHorario.remove(seleccionado);
        refrescarHorarios();
        guardarDatos();
    }

    private void agregarSemana(TextField inputSemana) {
        if (parcialSeleccionado == null) {
            mostrarAlerta("Primero selecciona un parcial.");
            return;
        }

        String nombreSemana = inputSemana.getText().trim();
        if (nombreSemana.isEmpty()) {
            mostrarAlerta("Escribe el nombre de la semana.");
            return;
        }

        Semana semana = new Semana(nombreSemana);
        parcialSeleccionado.agregarSemana(semana);
        listaSemanas.getItems().setAll(parcialSeleccionado.getSemanas());
        inputSemana.clear();

        actualizarResumen();
        guardarDatos();
    }

    private void eliminarSemana() {
        if (parcialSeleccionado == null) {
            mostrarAlerta("No hay parcial seleccionado.");
            return;
        }

        Semana seleccionada = listaSemanas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta("Selecciona una semana para eliminar.");
            return;
        }

        if (confirmarEliminacion("¿Seguro que deseas eliminar la semana \"" + seleccionada.getNombre() + "\"?")) {
            return;
        }

        parcialSeleccionado.eliminarSemana(seleccionada);
        listaSemanas.getItems().setAll(parcialSeleccionado.getSemanas());

        semanaSeleccionada = null;
        listaActividades.getItems().clear();
        detalleSemana.setText("Selecciona una semana");
        detalleActividad.setText("Selecciona una actividad");
        detalleDescripcionActividad.clear();
        checkActividadCompletada.setSelected(false);

        actualizarResumen();
        guardarDatos();
    }

    private void agregarActividad(
            TextField inputActividad,
            TextArea inputDescripcion,
            ComboBox<String> comboCategoria,
            DatePicker datePicker,
            TextField inputHora
    ) {
        if (semanaSeleccionada == null) {
            mostrarAlerta("Primero selecciona una semana.");
            return;
        }

        String tituloActividad = inputActividad.getText().trim();
        String descripcion = inputDescripcion.getText().trim();
        String categoria = comboCategoria.getValue();
        LocalDate fecha = datePicker.getValue();
        String textoHora = inputHora.getText().trim();

        if (tituloActividad.isEmpty()) {
            mostrarAlerta("Escribe el título de la actividad.");
            return;
        }
        if (categoria == null) {
            mostrarAlerta("Selecciona la categoría.");
            return;
        }
        if (fecha == null) {
            mostrarAlerta("Selecciona la fecha límite.");
            return;
        }
        if (textoHora.isEmpty()) {
            mostrarAlerta("Escribe la hora límite en formato HH:mm.");
            return;
        }

        LocalTime hora = ValidacionService.parseHora(textoHora);
        if (hora == null) {
            mostrarAlerta("La hora debe estar en formato HH:mm. Ejemplo: 13:30");
            return;
        }

        Actividad actividad = new Actividad(tituloActividad, descripcion, categoria, fecha, hora);
        semanaSeleccionada.agregarActividad(actividad);

        inputActividad.clear();
        inputDescripcion.clear();
        comboCategoria.setValue(null);
        datePicker.setValue(null);
        inputHora.clear();

        refrescarListaActividades();
        actualizarResumen();
        guardarDatos();
    }

    private void eliminarActividad() {
        if (semanaSeleccionada == null) {
            mostrarAlerta("No hay semana seleccionada.");
            return;
        }

        Actividad act = listaActividades.getSelectionModel().getSelectedItem();
        if (act == null) {
            mostrarAlerta("Selecciona una actividad para eliminar.");
            return;
        }

        if (confirmarEliminacion("¿Seguro que deseas eliminar la actividad \"" + act.getTitulo() + "\"?")) {
            return;
        }

        semanaSeleccionada.eliminarActividad(act);
        refrescarListaActividades();
        detalleActividad.setText("Selecciona una actividad");
        detalleDescripcionActividad.clear();
        checkActividadCompletada.setSelected(false);

        actualizarResumen();
        guardarDatos();
    }

    private void marcarActividadCompletada() {
        Actividad act = listaActividades.getSelectionModel().getSelectedItem();
        if (act != null) {
            act.setCompletada(checkActividadCompletada.isSelected());
            listaActividades.refresh();
            detalleActividad.setText(act.toString());
            actualizarResumen();
            guardarDatos();
        }
    }

    private void configurarListaMateriasComoTarjetas(ListView<Materia> listView) {
        listView.setStyle("""
                -fx-background-color: transparent;
                -fx-control-inner-background: transparent;
                -fx-padding: 0;
                """);

        listView.setCellFactory(param -> new ListCell<>() {
            @Override
            protected void updateItem(Materia materia, boolean empty) {
                super.updateItem(materia, empty);

                if (empty || materia == null) {
                    setText(null);
                    setGraphic(null);
                    setStyle("-fx-background-color: transparent;");
                    return;
                }

                Label nombre = new Label(materia.getNombre());
                nombre.setFont(new Font("Arial", 19));
                nombre.setStyle("-fx-font-weight: bold; -fx-text-fill: " + COLOR_NEGRO + ";");
                nombre.setWrapText(true);

                Label docente = new Label(
                        (materia.getDocente() == null || materia.getDocente().isBlank())
                                ? "Docente / Instructor: -"
                                : "Docente / Instructor: " + materia.getDocente()
                );
                docente.setStyle("-fx-text-fill: #6E6E73; -fx-font-size: 13px;");
                docente.setWrapText(true);

                VBox contenido = new VBox(8, nombre, docente);
                contenido.setPadding(new Insets(18));
                contenido.setStyle("""
                        -fx-background-color: white;
                        -fx-background-radius: 22;
                        -fx-border-radius: 22;
                        -fx-border-color: #ECECF1;
                        -fx-border-width: 1;
                        """);

                setText(null);
                setGraphic(contenido);
                setStyle("""
                        -fx-background-color: transparent;
                        -fx-padding: 7 0 7 0;
                        """);
            }
        });
    }

    private void construirBarraDiasHorario() {
        barraDiasHorario.getChildren().clear();
        barraDiasHorario.setAlignment(Pos.CENTER_LEFT);

        for (String dia : diasSemana) {
            Button btnDia = new Button(abreviarDia(dia));
            btnDia.setMinWidth(58);
            btnDia.setPrefWidth(58);
            btnDia.setMinHeight(46);

            if (dia.equals(diaSeleccionadoHorario)) {
                btnDia.setStyle("""
                        -fx-background-color: #A01634;
                        -fx-text-fill: white;
                        -fx-font-weight: bold;
                        -fx-font-size: 13px;
                        -fx-background-radius: 16;
                        -fx-border-radius: 16;
                        -fx-cursor: hand;
                        """);
            } else {
                btnDia.setStyle("""
                        -fx-background-color: #F0E7EA;
                        -fx-text-fill: #A01634;
                        -fx-font-weight: bold;
                        -fx-font-size: 13px;
                        -fx-background-radius: 16;
                        -fx-border-radius: 16;
                        -fx-cursor: hand;
                        """);
            }

            btnDia.setOnAction(e -> {
                diaSeleccionadoHorario = dia;
                construirBarraDiasHorario();
                refrescarVistaHorarioDelDia();
            });

            barraDiasHorario.getChildren().add(btnDia);
        }
    }

    private void refrescarHorarios() {
        listaBloquesCarga.refresh();
        refrescarVistaHorarioDelDia();
    }

    private void refrescarVistaHorarioDelDia() {
        contenedorClasesDelDia.getChildren().clear();

        List<BloqueHorario> clasesDelDia = new ArrayList<>();
        for (BloqueHorario bloque : bloquesHorario) {
            if (diaSeleccionadoHorario.equals(bloque.getDia())) {
                clasesDelDia.add(bloque);
            }
        }

        clasesDelDia.sort(Comparator.comparing(BloqueHorario::getHoraInicio));

        if (clasesDelDia.isEmpty()) {
            Label vacio = new Label("No tienes clases registradas para " + diaSeleccionadoHorario + ".");
            vacio.setStyle("-fx-text-fill: #6E6E73; -fx-font-size: 14px;");
            contenedorClasesDelDia.getChildren().add(vacio);
            return;
        }

        for (BloqueHorario bloque : clasesDelDia) {
            Label hora = new Label(
                    bloque.getHoraInicio().format(formatterHora) + " - " +
                            bloque.getHoraFin().format(formatterHora)
            );
            hora.setStyle("-fx-text-fill: " + COLOR_UDLA_ROJO + "; -fx-font-weight: bold; -fx-font-size: 13px;");

            Label materia = new Label(bloque.getMateria());
            materia.setStyle("-fx-text-fill: " + COLOR_NEGRO + "; -fx-font-weight: bold; -fx-font-size: 19px;");
            materia.setWrapText(true);

            Label aula = new Label(
                    (bloque.getAula() == null || bloque.getAula().isBlank())
                            ? "Aula: -"
                            : "Aula: " + bloque.getAula()
            );
            aula.setStyle("-fx-text-fill: #6E6E73; -fx-font-size: 14px;");

            Label docente = new Label(
                    (bloque.getDocente() == null || bloque.getDocente().isBlank())
                            ? "Docente: -"
                            : "Docente: " + bloque.getDocente()
            );
            docente.setStyle("-fx-text-fill: #6E6E73; -fx-font-size: 14px;");
            docente.setWrapText(true);

            VBox tarjeta = new VBox(8, hora, materia, aula, docente);
            tarjeta.setPadding(new Insets(18));
            tarjeta.setStyle("""
                    -fx-background-color: #F2F2F7;
                    -fx-background-radius: 22;
                    -fx-border-radius: 22;
                    -fx-border-color: #E5E5EA;
                    -fx-border-width: 1;
                    """);

            contenedorClasesDelDia.getChildren().add(tarjeta);
        }
    }

    private void actualizarResumen() {
        ResumenService.ResumenResultado resultado = ResumenService.generarResumen(materias);

        resumenAtrasadas.setText("🔴 Atrasadas: " + resultado.getAtrasadas());
        resumenHoy.setText("🟡 Hoy: " + resultado.getHoy());
        resumenProximas.setText("🔵 Próximas: " + resultado.getProximas());

        listaResumen.getItems().setAll(resultado.getResumenes());
        listaMaterias.refresh();
        listaMateriasCarga.refresh();
    }

    private void refrescarNotificaciones() {
        contenedorNotificaciones.getChildren().clear();

        List<String> mensajes = NotificacionService.generarNotificaciones(
                materias,
                bloquesHorario,
                preferenciasUsuario
        );

        if (mensajes.isEmpty()) {
            Label vacio = new Label("No hay notificaciones por ahora.");
            vacio.setStyle("-fx-text-fill: #6E6E73; -fx-font-size: 14px;");
            contenedorNotificaciones.getChildren().add(vacio);
            return;
        }

        for (String mensaje : mensajes) {
            Label texto = new Label(mensaje);
            texto.setWrapText(true);
            texto.setStyle("-fx-text-fill: " + COLOR_NEGRO + "; -fx-font-size: 15px;");

            VBox tarjeta = new VBox(texto);
            tarjeta.setPadding(new Insets(18));
            tarjeta.setStyle("""
                    -fx-background-color: #F2F2F7;
                    -fx-background-radius: 22;
                    -fx-border-radius: 22;
                    -fx-border-color: #E5E5EA;
                    -fx-border-width: 1;
                    """);

            contenedorNotificaciones.getChildren().add(tarjeta);
        }
    }

    private void navegarADetalle(ActividadResumen item) {
        seleccionarMateria(item.getMateria());
        comboParcial.setValue(item.getParcial());
        seleccionarParcial(item.getParcial());
        seleccionarSemana(item.getSemana());

        listaActividades.getSelectionModel().select(item.getActividad());
        listaActividades.scrollTo(item.getActividad());

        Actividad act = item.getActividad();
        checkActividadCompletada.setSelected(act.isCompletada());
        detalleActividad.setText(act.toString());
        detalleDescripcionActividad.setText(act.getDescripcion() == null ? "" : act.getDescripcion());

        mostrarPagina(Pagina.MATERIA);
    }

    private void seleccionarMateria(Materia materia) {
        parcialSeleccionado = null;
        semanaSeleccionada = null;

        listaMaterias.getSelectionModel().select(materia);
        listaMaterias.scrollTo(materia);

        detalleNombre.setText(materia.getNombre());
        detalleDocente.setText(
                (materia.getDocente() == null || materia.getDocente().isBlank())
                        ? "Docente: -"
                        : "Docente: " + materia.getDocente()
        );

        comboParcial.getItems().setAll(materia.getParciales());
        if (!materia.getParciales().isEmpty()) {
            comboParcial.setValue(materia.getParciales().get(0));
            seleccionarParcial(materia.getParciales().get(0));
        } else {
            listaSemanas.getItems().clear();
            listaActividades.getItems().clear();
        }
    }

    private void seleccionarParcial(Parcial parcial) {
        parcialSeleccionado = parcial;
        semanaSeleccionada = null;

        listaSemanas.getItems().setAll(parcial.getSemanas());
        listaActividades.getItems().clear();

        detalleSemana.setText("Selecciona una semana");
        detalleActividad.setText("Selecciona una actividad");
        detalleDescripcionActividad.clear();
        checkActividadCompletada.setSelected(false);
    }

    private void seleccionarSemana(Semana semana) {
        semanaSeleccionada = semana;

        listaSemanas.getSelectionModel().select(semana);
        listaSemanas.scrollTo(semana);

        detalleSemana.setText("Semana: " + semana.getNombre());
        refrescarListaActividades();

        detalleActividad.setText("Selecciona una actividad");
        detalleDescripcionActividad.clear();
        checkActividadCompletada.setSelected(false);
    }

    private void refrescarListaActividades() {
        if (semanaSeleccionada == null) {
            listaActividades.getItems().clear();
            return;
        }

        String filtro = comboFiltroCategoria.getValue();
        List<Actividad> resultado = new ArrayList<>();

        for (Actividad actividad : semanaSeleccionada.getActividades()) {
            if (filtro == null || filtro.equals("Todas") || actividad.getCategoria().equals(filtro)) {
                resultado.add(actividad);
            }
        }

        listaActividades.getItems().setAll(resultado);
    }

    private void mostrarConfiguracionInicialSiHaceFalta() {
        if (preferenciasUsuario.isOnboardingCompletado()) {
            return;
        }

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Configura tu método de estudio");
        dialog.setHeaderText("Personaliza StudyFlow según tu forma de estudiar");

        ComboBox<MetodoEstudio> comboMetodo = new ComboBox<>();
        comboMetodo.getItems().addAll(MetodoEstudio.values());
        comboMetodo.setValue(preferenciasUsuario.getMetodoEstudio());

        TextField inputSesion = new TextField(String.valueOf(preferenciasUsuario.getMinutosSesion()));
        inputSesion.setPromptText("Minutos de sesión");

        TextField inputDescanso = new TextField(String.valueOf(preferenciasUsuario.getMinutosDescanso()));
        inputDescanso.setPromptText("Minutos de descanso");

        TextField inputAnticipacionValor = new TextField(String.valueOf(preferenciasUsuario.getValorAnticipacion()));
        inputAnticipacionValor.setPromptText("Valor de anticipación");

        ComboBox<UnidadAnticipacion> comboUnidad = new ComboBox<>();
        comboUnidad.getItems().addAll(UnidadAnticipacion.values());
        comboUnidad.setValue(preferenciasUsuario.getUnidadAnticipacion());

        CheckBox checkHorasHuecas = new CheckBox("Usar horas huecas para sugerencias");
        checkHorasHuecas.setSelected(preferenciasUsuario.isUsarHorasHuecas());

        VBox contenido = new VBox(
                12,
                new Label("Método de estudio"),
                comboMetodo,
                new Label("Minutos por sesión"),
                inputSesion,
                new Label("Minutos de descanso"),
                inputDescanso,
                new Label("Valor de anticipación"),
                inputAnticipacionValor,
                new Label("Unidad de anticipación"),
                comboUnidad,
                checkHorasHuecas
        );
        contenido.setPadding(new Insets(10));
        dialog.getDialogPane().setContent(contenido);

        ButtonType guardar = new ButtonType("Guardar", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().setAll(guardar);

        dialog.showAndWait();

        MetodoEstudio metodo = comboMetodo.getValue();
        int minutosSesion = parseEnteroSeguro(inputSesion.getText(), 25);
        int minutosDescanso = parseEnteroSeguro(inputDescanso.getText(), 5);
        int valorAnticipacion = parseEnteroSeguro(inputAnticipacionValor.getText(), 1);
        UnidadAnticipacion unidad = comboUnidad.getValue();

        preferenciasUsuario.setMetodoEstudio(metodo != null ? metodo : MetodoEstudio.POMODORO);
        preferenciasUsuario.setMinutosSesion(Math.max(1, minutosSesion));
        preferenciasUsuario.setMinutosDescanso(Math.max(0, minutosDescanso));
        preferenciasUsuario.setValorAnticipacion(Math.max(1, valorAnticipacion));
        preferenciasUsuario.setUnidadAnticipacion(unidad != null ? unidad : UnidadAnticipacion.DIAS);
        preferenciasUsuario.setUsarHorasHuecas(checkHorasHuecas.isSelected());
        preferenciasUsuario.setOnboardingCompletado(true);

        guardarPreferencias();
    }

    private int parseEnteroSeguro(String texto, int valorPorDefecto) {
        try {
            return Integer.parseInt(texto.trim());
        } catch (Exception e) {
            return valorPorDefecto;
        }
    }

    private String abreviarDia(String dia) {
        return switch (dia) {
            case "Lunes" -> "Lun";
            case "Martes" -> "Mar";
            case "Miércoles" -> "Mié";
            case "Jueves" -> "Jue";
            case "Viernes" -> "Vie";
            case "Sábado" -> "Sáb";
            default -> dia;
        };
    }

    private boolean confirmarEliminacion(String mensaje) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmar");
        alert.setHeaderText(null);
        alert.setContentText(mensaje);

        ButtonType si = new ButtonType("Sí");
        ButtonType no = new ButtonType("No", ButtonBar.ButtonData.CANCEL_CLOSE);
        alert.getButtonTypes().setAll(si, no);

        return alert.showAndWait().orElse(no) != si;
    }

    private void mostrarAlerta(String mensaje) {
        AlertUtil.mostrarAdvertencia(mensaje);
    }

    private void estilizarBotonPrincipal(Button boton) {
        StyleUtil.estilizarBotonPrincipal(boton);
    }

    private void estilizarBotonSecundario(Button boton) {
        StyleUtil.estilizarBotonSecundario(boton);
    }

    private void estilizarBotonPeligro(Button boton) {
        StyleUtil.estilizarBotonPeligro(boton);
    }

    private String cardStyle() {
        return StyleUtil.cardStyle();
    }

    private String cardStyleSuave() {
        return StyleUtil.cardStyleSuave();
    }

    private String toHex(javafx.scene.paint.Color color) {
        return String.format(
                "#%02X%02X%02X",
                (int) (color.getRed() * 255),
                (int) (color.getGreen() * 255),
                (int) (color.getBlue() * 255)
        );
    }

    private void guardarDatos() {
        try {
            PersistenceService.guardarMaterias(materias);
            PersistenceService.guardarHorario(bloquesHorario);
            PersistenceService.guardarPreferencias(preferenciasUsuario);
        } catch (IOException e) {
            mostrarAlerta("No se pudieron guardar los datos.");
        }
    }

    private void guardarPreferencias() {
        try {
            PersistenceService.guardarPreferencias(preferenciasUsuario);
        } catch (IOException e) {
            mostrarAlerta("No se pudieron guardar las preferencias.");
        }
    }

    private void cargarDatos() {
        try {
            materias.setAll(PersistenceService.cargarMaterias());
            bloquesHorario.setAll(PersistenceService.cargarHorario());
            preferenciasUsuario = PersistenceService.cargarPreferencias();
        } catch (IOException e) {
            mostrarAlerta("No se pudieron cargar los datos guardados.");
        }
    }

    public static void main(String[] args) {
        launch();
    }
}