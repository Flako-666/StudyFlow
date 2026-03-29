# StudyFlow

StudyFlow es una aplicación desarrollada en Java con JavaFX, pensada para ayudar a estudiantes universitarios a organizar su vida académica de forma visual, clara y funcional.

## Características

- Gestión de materias
- Organización por parciales, semanas y actividades
- Calendario académico por día
- Carga académica y bloques horarios
- Resumen de actividades pendientes
- Notificaciones internas inteligentes
- Preferencias de estudio personalizadas
- Persistencia local con JSON

## Métodos de estudio disponibles

- 🍅 Técnica Pomodoro
- 🔁 Repetición Espaciada
- 🔀 Estudio Intercalado

## Tecnologías usadas

- Java
- JavaFX
- Gradle
- Gson

## Estructura del proyecto

- `model/` → modelos del dominio
- `service/` → lógica de negocio y persistencia
- `util/` → estilos y alertas
- `com.studyflow.studyflow/` → aplicación principal

## Ejecución

1. Clonar el repositorio
2. Abrir el proyecto en IntelliJ IDEA
3. Dejar que Gradle descargue las dependencias
4. Ejecutar `HelloApplication`

## Estado actual

La app ya permite:
- crear materias
- crear actividades
- organizar semanas y parciales
- visualizar clases por día
- configurar preferencias de estudio
- guardar y recuperar datos localmente

## Próximos pasos

- mejorar sugerencias basadas en horas huecas
- fortalecer motor de notificaciones
- preparar migración a Android Studio
- implementar notificaciones móviles reales en Android

## Nota

Los datos locales de uso (`data/`) están excluidos del repositorio mediante `.gitignore`.

## Autor

Proyecto desarrollado como herramienta de productividad académica universitaria.