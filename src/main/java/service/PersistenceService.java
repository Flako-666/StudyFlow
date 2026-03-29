package service;

import com.google.gson.*;
import com.google.gson.reflect.TypeToken;
import model.BloqueHorario;
import model.Materia;
import model.PreferenciasUsuario;

import java.io.*;
import java.lang.reflect.Type;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class PersistenceService {

    private static final String DATA_DIR = "data";
    private static final String MATERIAS_FILE = DATA_DIR + File.separator + "materias.json";
    private static final String HORARIO_FILE = DATA_DIR + File.separator + "horario.json";
    private static final String PREFERENCIAS_FILE = DATA_DIR + File.separator + "preferencias.json";

    private static final Gson gson = new GsonBuilder()
            .setPrettyPrinting()
            .registerTypeAdapter(LocalDate.class, new LocalDateAdapter())
            .registerTypeAdapter(LocalTime.class, new LocalTimeAdapter())
            .create();

    public static void guardarMaterias(List<Materia> materias) throws IOException {
        crearDirectorioSiNoExiste();
        try (Writer writer = new FileWriter(MATERIAS_FILE)) {
            gson.toJson(materias, writer);
        }
    }

    public static List<Materia> cargarMaterias() throws IOException {
        crearDirectorioSiNoExiste();
        File file = new File(MATERIAS_FILE);
        if (!file.exists()) {
            return new ArrayList<>();
        }

        try (Reader reader = new FileReader(file)) {
            Type type = new TypeToken<List<Materia>>() {}.getType();
            List<Materia> materias = gson.fromJson(reader, type);
            return materias != null ? materias : new ArrayList<>();
        }
    }

    public static void guardarHorario(List<BloqueHorario> bloques) throws IOException {
        crearDirectorioSiNoExiste();
        try (Writer writer = new FileWriter(HORARIO_FILE)) {
            gson.toJson(bloques, writer);
        }
    }

    public static List<BloqueHorario> cargarHorario() throws IOException {
        crearDirectorioSiNoExiste();
        File file = new File(HORARIO_FILE);
        if (!file.exists()) {
            return new ArrayList<>();
        }

        try (Reader reader = new FileReader(file)) {
            Type type = new TypeToken<List<BloqueHorario>>() {}.getType();
            List<BloqueHorario> bloques = gson.fromJson(reader, type);
            return bloques != null ? bloques : new ArrayList<>();
        }
    }

    public static void guardarPreferencias(PreferenciasUsuario preferencias) throws IOException {
        crearDirectorioSiNoExiste();
        try (Writer writer = new FileWriter(PREFERENCIAS_FILE)) {
            gson.toJson(preferencias, writer);
        }
    }

    public static PreferenciasUsuario cargarPreferencias() throws IOException {
        crearDirectorioSiNoExiste();
        File file = new File(PREFERENCIAS_FILE);
        if (!file.exists()) {
            return new PreferenciasUsuario();
        }

        try (Reader reader = new FileReader(file)) {
            PreferenciasUsuario preferencias = gson.fromJson(reader, PreferenciasUsuario.class);
            return preferencias != null ? preferencias : new PreferenciasUsuario();
        }
    }

    private static void crearDirectorioSiNoExiste() {
        File dir = new File(DATA_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }

    private static class LocalDateAdapter implements JsonSerializer<LocalDate>, JsonDeserializer<LocalDate> {
        @Override
        public JsonElement serialize(LocalDate src, Type typeOfSrc, JsonSerializationContext context) {
            return new JsonPrimitive(src.toString());
        }

        @Override
        public LocalDate deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context)
                throws JsonParseException {
            return LocalDate.parse(json.getAsString());
        }
    }

    private static class LocalTimeAdapter implements JsonSerializer<LocalTime>, JsonDeserializer<LocalTime> {
        @Override
        public JsonElement serialize(LocalTime src, Type typeOfSrc, JsonSerializationContext context) {
            return new JsonPrimitive(src.toString());
        }

        @Override
        public LocalTime deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context)
                throws JsonParseException {
            return LocalTime.parse(json.getAsString());
        }
    }
}