# Botso
### Tu compañero académico inteligente, privado y sin conexión.

**Botso** es una aplicación Android *offline-first* diseñada para acompañar la vida universitaria de forma sencilla, centralizada y privada. Reúne en un solo lugar tus semestres, asignaturas, horarios de clase, entregas y calificaciones, permitiéndote tomar el control total de tu rendimiento académico sin depender de conexión a internet.

<!-- Aquí van las capturas de pantalla -->

---

## ¿Qué problema resuelve?

Estudiar en la universidad ya es suficientemente complejo como para además luchar contra la desorganización diaria:

- 📱 **Horarios regados en capturas de pantalla**: Perder tiempo buscando en la galería en qué salón o bloque te toca clase.
- 🚨 **Entregas y parciales olvidados**: Enterarse el mismo día de un taller, examen o proyecto importante.
- ❓ **Incertidumbre con las notas**: No saber cuánto llevas acumulado en la materia ni qué calificación exacta necesitas en el corte final para aprobar.
- 🌀 **Caos entre semestres**: Perder el historial de materias vistas, profesores y promedios pasados.

**Botso** elimina esta carga mental organizando toda tu carrera académica en una experiencia limpia, intuitiva y 100% privada que vive exclusivamente en tu teléfono.

---

## Funciones principales

### 📊 Panel Principal (Dashboard)
Tu centro de mando diario. Al abrir la app ves inmediatamente tus clases del día con horario y aula, un contador de tareas pendientes, entregas prioritarias y el resumen de tus promedios actuales por materia.

### 📚 Gestión de Semestres y Materias
Organiza tu avance por periodos académicos. Agrega asignaturas con sus respectivos profesores, aulas y días de clase (presenciales o remotas). Botso detecta automáticamente la información de horarios para evitar conflictos en tu agenda.

### 🧮 Calculadora Inteligente de Notas
Lleva el control exacto de tus calificaciones por cortes (Formativa y Cognitiva) con porcentajes ponderados automáticos. Conoce en tiempo real tu promedio acumulado por asignatura y sabe con precisión cuánto necesitas para aprobar (escala 0.0 – 5.0).

### 📝 Tareas y Pendientes
Administra tus entregas vinculadas directamente a cada asignatura. Filtra por estados (*Por Hacer*, *En Progreso*, *Hecha*), asigna niveles de prioridad y adjunta recordatorios visuales para que nunca se te pase una fecha límite.

### 🔔 Recordatorios Automáticos
Recibe notificaciones programadas antes del inicio de tus clases (30 minutos antes) y alertas periódicas sobre entregas pendientes, asegurando que siempre llegues a tiempo y preparado.

### 🎨 Personalización y Privacidad
- **Modo Claro / Oscuro**: Adaptación visual completa para estudiar de día o de noche sin fatiga visual.
- **Material You (Dynamic Color)**: Adapta los colores de la interfaz a la paleta de tu sistema en Android 12+.
- **100% Privado y Offline**: Tus datos académicos no se envían a ningún servidor externo; se almacenan de forma segura y local en tu dispositivo.

---

## Cómo probarla / Instalación

### Opción 1: Descargar el APK listo para usar
1. Ve a la sección de [Releases](https://github.com/onell/botso/releases) en este repositorio.
2. Descarga el archivo `.apk` de la versión más reciente.
3. Instálalo en tu dispositivo Android (asegúrate de permitir la instalación desde fuentes desconocidas si tu navegador lo solicita).

### Opción 2: Compilar en Android Studio
1. Clona el repositorio:
   ```bash
   git clone https://github.com/onell/botso.git
   cd botso
   ```
2. Abre la carpeta del proyecto en **Android Studio** (versión Ladybug o posterior con JDK 17+).
3. Espera a que Gradle sincronice las dependencias.
4. Conecta tu dispositivo o inicia un emulador (Android 10 / API 29 o superior) y presiona **Run ▶** (o `./gradlew :app:installDebug` por consola).

---

## Stack tecnológico

Para desarrolladores o reclutadores interesados en la arquitectura técnica:

- **Lenguaje:** Kotlin 2.4.x
- **UI:** Jetpack Compose + Material Design 3 Expressive
- **Arquitectura:** Clean Architecture en 3 capas (Data, Domain, Presentation) + MVVM con UDF (Unidirectional Data Flow)
- **Inyección de Dependencias:** Hilt
- **Base de Datos Local:** Room Database (con flujo reactivo Coroutines `Flow`)
- **Preferencias:** Preferences DataStore
- **Trabajo en Segundo Plano:** WorkManager & AlarmManager
- **Compatibilidad:** Android 10+ (`minSdk 29`, `targetSdk 37`, `compileSdk 37`)
