# Lab 1 — Componentes Composable: UI Reutilizable

App de gestión de tareas en Jetpack Compose con las funciones extra del laboratorio:

1. Edición de tareas
2. Persistencia con Room
3. Filtros (Todas / Pendientes / Completadas)
4. Tema claro / oscuro
5. Tarjeta de tarea personalizada

## Requisitos

- Android Studio Ladybug | 2024.2.1 o superior
- JDK 17 (incluido en Android Studio)
- compileSdk 36, minSdk 24

## Cómo abrir

1. Abre Android Studio → **File → Open** → selecciona la carpeta `DANuevasPlataformas`.
2. Espera a que termine la sincronización de Gradle (descargará el wrapper, las dependencias y compilará).
3. Conecta un emulador o dispositivo y ejecuta con **Run ▶**.

> Si Android Studio pregunta por el Gradle Wrapper, acepta para que lo descargue automáticamente.

## Estructura

```
app/src/main/java/com/example/danuevasplataformas/
├── MainActivity.kt
├── data/                ← Room (Tarea, DAO, Database)
└── ui/
    ├── AppTareas.kt     ← Pantalla principal
    ├── TareaViewModel.kt
    ├── components/      ← Composables reutilizables
    └── theme/           ← Tema claro/oscuro
```
