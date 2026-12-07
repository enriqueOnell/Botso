# Skill: botso-ui

# Botso UI — Sistema visual "Expressive Academic Canvas"

## Cuándo aplicarla

Aplica esta skill antes de escribir o revisar UI en `com.onell.botso.ui`:

- Pantallas: `DashboardScreen`, `TasksScreen`, `SemestersScreen`, `CourseGradesScreen`, `SettingsScreen`.
- Tarjetas, filas, badges, chips, carruseles, estados vacíos, diálogos y hojas inferiores.
- Cualquier cambio de color, forma, tipografía, espaciado o estructura de una pantalla.

La fuente de verdad son los archivos reales del proyecto, no esta skill por sí sola:

| Tema | Archivo |
|---|---|
| Colores y semántica | `app/src/main/java/com/onell/botso/ui/theme/Color.kt` |
| Tema y `LocalBotsoColors` | `app/src/main/java/com/onell/botso/ui/theme/Theme.kt` |
| Tipografía | `app/src/main/java/com/onell/botso/ui/theme/Type.kt` |
| Formas | `app/src/main/java/com/onell/botso/ui/theme/Shape.kt` |
| Layout global | `app/src/main/java/com/onell/botso/navigation/BotsoMainApp.kt` |
| **Referencia visual oficial** | `ui/screens/DashboardScreen.kt` y `ui/components/dashboard/` |

Si el código cambia, actualiza esta skill con el código, nunca al revés.

---

## 0. Referencia oficial: el Dashboard

> **Regla cero.** El Dashboard es el contrato visual del proyecto. Un componente nuevo o migrado que no comparta su anatomía, sus niveles de superficie, su escala tipográfica y su disciplina de color está mal, aunque compile.

### 0.1 Anatomía de la pantalla

`DashboardContent` es el patrón obligatorio para toda pantalla de lista:

```kotlin
LazyColumn(
    modifier = modifier.fillMaxSize(),          // raíz transparente, sin background
    contentPadding = PaddingValues(
        start = 16.dp,
        top = 16.dp,
        end = 16.dp,
        bottom = 96.dp                          // espacio para la HorizontalFloatingToolbar
    ),
    verticalArrangement = Arrangement.spacedBy(16.dp)
) {
    item(key = "hero") { /* tarjeta héroe */ }
    item(key = "section") { XSectionCard(...) }
}
```

Reglas derivadas:

1. **La raíz es transparente.** No uses `Modifier.background(...)` en la pantalla; el fondo lo pinta el tema de `BotsoMainApp`.
2. **Un solo `LazyColumn` por pantalla**, con `contentPadding` lateral/top de `16.dp` y `bottom` de `96.dp` (mínimo) o `112.dp` si hay contenido alto.
3. **Orden fijo:** héroe → accesos rápidos → contenido principal → listas secundarias. Nunca abras con una lista larga.
4. **Los estados no inventan layout:**
   - `Loading`: `Box(fillMaxSize(), center) { LoadingIndicator() }`.
   - `Error`: `Box(fillMaxSize().padding(24.dp), center)` con `bodyLarge` en `colorScheme.error` y `TextAlign.Center`.
   - `Success`: el `LazyColumn` de arriba.
5. **Sin `Scaffold`, top bar ni FAB propios.** Ya existen en `BotsoMainApp`.

### 0.2 Tarjeta de sección (nivel 1)

Patrón exacto de `TodayClassSectionCard`, `PlatformSectionCard`, `PriorityTasksSectionCard` y `CourseGradeSectionCard`:

```kotlin
Surface(
    modifier = modifier.fillMaxWidth(),
    shape = MaterialTheme.shapes.large,
    color = MaterialTheme.colorScheme.surfaceContainerLow,
    contentColor = MaterialTheme.colorScheme.onSurface
) {
    Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Título de la sección",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurface
        )

        if (items.isEmpty()) {
            SectionEmptyState(title = "...", subtitle = "...", icon = Icons.Rounded.School)
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items.forEach { item -> key(item.id) { XItem(item) } }
            }
        }
    }
}
```

Invariantes:

- Superficie `surfaceContainerLow`, forma `shapes.large`, `contentColor = onSurface`.
- Padding interno `16.dp`; separación título → contenido `12.dp`.
- **Título siempre `headlineSmall` y siempre `onSurface`.** Nunca `headlineMedium`, `titleLarge`, `primary`, `secondary` ni `tertiary` como color del título de sección.
- El estado vacío vive **dentro** de la tarjeta de sección, no fuera.

### 0.3 Tarjeta de ítem (nivel 2)

Patrón de `ClassItem`, `CourseGradeItem` y `PriorityTaskItem`:

```kotlin
Surface(
    modifier = modifier.fillMaxWidth(),
    shape = MaterialTheme.shapes.large,                 // extraLarge solo para el ítem destacado
    color = MaterialTheme.colorScheme.surfaceContainerHigh,
    contentColor = MaterialTheme.colorScheme.onSurface
) {
    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(item.title, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
        Text(item.subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        // métrica o estado SIEMPRE encapsulado en su propio chip/pill
    }
}
```

Invariantes:

- Superficie **siempre** `surfaceContainerHigh` (no `surfaceContainer`, no `surfaceVariant`).
- Forma `shapes.large`; `shapes.extraLarge` se reserva para el ítem destacado del Dashboard (`PriorityTaskItem`).
- `contentColor = onSurface`; los textos declaran `onSurface` / `onSurfaceVariant` explícitamente.
- Título de ítem `titleLarge`; metadato `bodyMedium` o `labelSmall`.
- **La tarjeta nunca se pinta con color semántico completo.** Aprobado/reprobado/prioridad se encapsulan en un chip o pill (ver §5).

### 0.4 Estado vacío

`SectionEmptyState` es el único estado vacío permitido:

- `shapes.extraLarge`, `primaryContainer` / `onPrimaryContainer`.
- Tile de ícono `shapes.medium`, `secondary` / `onSecondary`, `64.dp`.
- Título `headlineSmall`, subtítulo `bodyMedium`, padding `16.dp`.
- El subtítulo dice **qué hacer**, no repite el título.
- Dentro de una sección va dentro de la tarjeta; como pantalla completamente vacía puede ir suelto en el `LazyColumn`.

### 0.5 Carrusel

```kotlin
HorizontalUncontainedCarousel(
    state = rememberCarouselState { items.size },
    modifier = Modifier.fillMaxWidth(),
    itemWidth = 280.dp,                 // 180.dp para tarjetas compactas de materia
    itemSpacing = 12.dp,
    contentPadding = PaddingValues(horizontal = 4.dp)
) { index ->
    XItem(item = items[index], modifier = Modifier.maskClip(MaterialTheme.shapes.large))
}
```

- Solo `HorizontalUncontainedCarousel`; no `LazyRow` decorado a mano.
- `maskClip` con la forma del ítem.
- Si el carrusel está dentro de una tarjeta de sección, no dupliques padding externo.

### 0.6 Espaciado oficial

| Uso | Valor |
|---|---:|
| Padding interno de tarjeta (sección o ítem) | `16.dp` |
| Héroe destacado | `20.dp` |
| Separación título → contenido | `12.dp` |
| Separación entre ítems | `12.dp` |
| Separación entre secciones (`LazyColumn`) | `16.dp` |
| `contentPadding` lateral/top de pantalla | `16.dp` |
| `contentPadding` inferior de pantalla | `96.dp`–`112.dp` |
| Carrusel `itemSpacing` / `contentPadding` | `12.dp` / `4.dp` |

No introduzcas valores fuera de la escala `4 / 8 / 12 / 16 / 20 / 24 / 32 / 48 / 64`.

---

## 1. Modelo de niveles (obligatorio)

Cada elemento de UI pertenece a un nivel. Mezclar niveles es la causa principal de las inconsistencias actuales.

| Nivel | Elemento | Superficie | Forma | Título | Cuerpo |
|---|---|---|---|---|---|
| 0 | Pantalla | transparente | — | — | — |
| 1 | Tarjeta de sección | `surfaceContainerLow` | `shapes.large` | `headlineSmall` / `onSurface` | `bodyMedium` / `onSurfaceVariant` |
| 1b | Héroe de pantalla | `primary` o semántico | `shapes.large` | `headlineMedium` | `displayLarge` / `displayMedium` |
| 2 | Tarjeta de ítem | `surfaceContainerHigh` | `shapes.large` | `titleLarge` / `onSurface` | `bodyMedium` / `onSurfaceVariant` |
| 2b | Ítem destacado | `surfaceContainerHigh` | `shapes.extraLarge` | `titleLarge` | `bodyMedium` |
| 3 | Chip / badge | pareja de acento | `shapes.extraSmall` | — | `labelSmall` |
| 3b | Chip de fecha / métrica | `tertiaryContainer` o semántico | `shapes.medium` | — | `labelSmall` + `headlineLarge` |
| 4 | Botón / acción | `primary` / `outlined` / `error` | `shapes.medium` | — | `labelLarge` |

Reglas:

1. **No saltes niveles.** Un ítem (nivel 2) no puede usar la superficie de una sección (nivel 1) ni un chip (nivel 3) puede usar `shapes.large`.
2. **No anides dos tarjetas de nivel 1.** Si una pantalla necesita subsecciones, la subsección es un ítem de nivel 2.
3. **Un solo héroe por pantalla.** Dashboard: `PendingTasksCard`; Notas: `CourseSummarySectionCard`. El resto son secciones.
4. **La elevación se expresa con superficie, no con sombra.** `surfaceContainerLow` → `surfaceContainer` → `surfaceContainerHigh` → `surfaceContainerHighest`.
5. **`surfaceContainer` solo para filas internas de Ajustes** (nivel 2 compacto). En listas de contenido usa `surfaceContainerHigh`.

---

## 2. Color y armonía

### 2.1 Fuentes de color

- `BotsoLightColors` / `BotsoDarkColors`: esquemas Material 3 completos. El tema usa `MaterialExpressiveTheme` y, por defecto, **desactiva el color dinámico** (`dynamicColor = false`).
- **Color dinámico seguro para todos los roles:** cuando `dynamicColor = true` (Android 12+), `BotsoTheme` (`ui/theme/Theme.kt`) audita cada pareja contenedor / `on*` (`primary`, `primaryContainer`, `secondary`, `secondaryContainer`, `tertiary`, `tertiaryContainer`, `error`, `errorContainer`, `surface`, `background`) mediante `ColorUtils.calculateLuminance`. Si el contraste es `< 4.5:1`, reemplaza el `on*` por negro o blanco según la luminancia del fondo. Esto cubre los tonos `tertiary` amarillos o ámbar muy brillantes/pálidos que genera el wallpaper.
- `LocalBotsoColors.current`: colores semánticos de dominio. Hoy solo expone aprobado:
  - `passContainer` / `onPassContainer`.
  - Se provee automáticamente según `darkTheme`; no lo calcules a mano.
- `MaterialTheme.colorScheme.error` / `errorContainer` / `onErrorContainer`: reprobado, error y acciones destructivas.

### 2.2 Parejas reales del Dashboard

| Rol visual | Contenedor | Contenido / acento | Dónde se ve |
|---|---|---|---|
| Sección neutra | `surfaceContainerLow` | Título `onSurface`; cuerpo `onSurface` / `onSurfaceVariant` | `TodayClassSectionCard`, `PlatformSectionCard`, `PriorityTasksSectionCard`, `CourseGradeSectionCard` |
| Héroe primario | `primary` | Título `primaryContainer`; métrica `primary` sobre forma `primaryContainer` | `PendingTasksCard` |
| Clase del día | `surfaceContainerHigh` | Hora `primary`; materia `onSurfaceVariant`; profesor en píldora `surfaceContainerHighest` / `onSurfaceVariant`; ubicación en píldora `primary` / `onPrimary` | `ClassItem` |
| Acceso a plataforma | `secondary` | Texto `onSecondary`; tile `secondaryContainer` / `onSecondaryContainer` | `PlatformItem` |
| Tarea prioritaria | `surfaceContainerHigh` | Título `onSurface`; descripción `onSurfaceVariant`; badge de materia `tertiary` / `onTertiary`; fecha `tertiaryContainer` / `onTertiaryContainer` | `PriorityTaskItem` |
| Materia / promedio | `surfaceContainerHigh` | Nombre `onSurface`; profesor `onSurfaceVariant`; pill `passContainer` / `onPassContainer` o `errorContainer` / `onErrorContainer` | `CourseGradeItem` |
| Estado vacío | `primaryContainer` | Título y subtítulo `onPrimaryContainer`; tile `secondary` / `onSecondary` | `SectionEmptyState` |
| Aprobado | `passContainer` (`LocalBotsoColors`) | `onPassContainer` | `CourseGradeItem`, `CourseSummarySectionCard`, `GradeItem` |
| Reprobado / destructivo | `errorContainer` / `error` | `onErrorContainer` / `onError` | `CourseGradeItem`, `BotsoConfirmDeleteDialog` |
| Barra flotante (activo) | `tertiary` | `onTertiary` | Botones y FAB de `HorizontalFloatingToolbar` |
| Barra flotante (inactivo) | `primaryContainer` | `onPrimaryContainer` | Botones de navegación de `HorizontalFloatingToolbar` |
| Ajustes (sección) | `surfaceContainerLow` | Título `onSurface`; subtítulo `onSurfaceVariant`; tile `primaryContainer` / `secondaryContainer` con glifo `primary` / `secondary` | `SettingsSectionCard` |
| Ajustes (fila) | `surfaceContainer` | Título `onSurface`; descripción `onSurfaceVariant`; tile `primaryContainer` / `secondaryContainer` | `SettingsToggleItem`, `SettingsThemeModeItem` |

### 2.3 Reglas de combinación

1. **Pareja contenedor con su "on".** Para texto sobre un contenedor usa el token `on*` correspondiente (`primaryContainer` → `onPrimaryContainer`, `secondaryContainer` → `onSecondaryContainer`, `tertiary` → `onTertiary`, `tertiaryContainer` → `onTertiaryContainer`). No inventes pares nuevos sin comprobar contraste.
2. **Emparejamiento estricto y contraste seguro de `tertiary` en Dynamic Color.**
   - Usa **`tertiary` únicamente con `onTertiary`** (badges compactos, FAB y botón activo de la toolbar).
   - Usa **`tertiaryContainer` únicamente con `onTertiaryContainer`** (chips de fecha, badges de versión, superficies amplias).
   - **No uses `tertiary` como color de texto o ícono sobre superficies neutras** (`surfaceContainer*`). El acento va dentro de un badge o chip con su pareja estricta.
   - **No apliques `.copy(alpha = ...)`** sobre texto o íconos encima de fondos de acento.
   - Si necesitas mostrar un estado semántico (`pass` / `error`) dentro de una tarjeta neutra, encapsúlalo en su propio contenedor (`passContainer` + `onPassContainer` o `errorContainer` + `onErrorContainer`), como `CourseGradeItem`, en lugar de pintar texto semántico directo sobre la superficie.
3. **Inversión expresiva permitida.** Puedes invertir un rol consigo mismo solo cuando ambos tokens pertenezcan al mismo rol y mantengan contraste AA: `primary` ↔ `primaryContainer` en `PendingTasksCard`. Para `tertiary` / `tertiaryContainer` y `secondary` / `secondaryContainer`, prefiere siempre las parejas estrictas de la regla 2.
4. **No cruces roles sin verificar.** `primary` sobre `secondary`, `tertiary` sobre `tertiaryContainer`, `tertiary` sobre `primaryContainer` (botones de la barra flotante), `onPrimaryContainer` sobre `tertiaryContainer` o `secondaryContainer` sobre `tertiaryContainer` pierden contraste. Si necesitas un acento cruzado, encapsúlalo en su propia `Surface` con su pareja `on*`.
5. **Un solo acento saturado por tarjeta.** Una tarjeta neutra puede tener un badge de acento; una tarjeta héroe puede tener una forma decorativa. No apiles primary + secondary + tertiary en la misma tarjeta.
6. **El texto principal nunca lleva alpha.** Números, títulos, descripciones e íconos sobre acentos van a opacidad completa para garantizar contraste AA en modo claro, oscuro y color dinámico. **Tampoco derives contenedores de badges con `contentColor.copy(alpha = ...)`**: usa `surfaceContainerHighest` o el contenedor semántico explícito.
7. **Verde/rojo solo con semántica.** Aprobado = `LocalBotsoColors.passContainer` / `onPassContainer`. Reprobado/error = `error` / `errorContainer` / `onErrorContainer`. No escribas `Color(0xFF34D399)` ni `Color.Green` en una pantalla.
8. **Superficies al estilo Dashboard.** `surfaceContainerLow` para secciones, `surfaceContainerHigh` para ítems y chips elevados, `surfaceContainer` solo para filas de Ajustes. `surfaceVariant` ya no se usa; no lo introduzcas y migra a `surfaceContainer*` cuando toques un componente antiguo.
9. **Modo oscuro automático.** No hagas `if (isSystemInDarkTheme())` en componentes. El tema cambia los tokens y `LocalBotsoColors`. Verifica con previews en ambos modos.
10. **Contraste mínimo.** Texto de cuerpo ≥ 4.5:1; texto grande (≥ 24 sp o ≥ 19 sp bold) ≥ 3:1. Si combinas tokens distintos a los de la tabla, verifica el contraste antes de dar la tarea por terminada.

### 2.4 Jerarquía de acentos

- `primary` (azul): marca, héroe, horarios, acciones principales.
- `secondary` (menta): accesos externos, tile de estado vacío, confirmaciones positivas.
- `tertiary` (azul grisáceo): prioridad, fechas, utilidades y contenedores de materia.
- `error`: solo fallo, reprobado o acción destructiva.
- Formas decorativas: tokens de contenedor (`primaryContainer`, `secondaryContainer`) con `MaterialShapes.Pill` / `Circle`, como en `PendingTasksCard` y `PlatformItem`.

---

## 3. Formas y esquinas

### 3.1 Tokens disponibles

`BotsoShapes` en `ui/theme/Shape.kt`:

| Token | Radio | Uso |
|---|---:|---|
| `MaterialTheme.shapes.extraSmall` | 12 dp | Badges, chips compactos, etiquetas |
| `MaterialTheme.shapes.small` | 16 dp | Campos de formulario, píldoras informativas, selectores internos |
| `MaterialTheme.shapes.medium` | 24 dp | Diálogos, hojas, botones, filas de Ajustes, chips de fecha |
| `MaterialTheme.shapes.large` | 32 dp | Tarjetas de sección, tarjetas de ítem, hojas inferiores |
| `MaterialTheme.shapes.extraLarge` | 40 dp | Ítem destacado, estados vacíos, héroe de Notas |
| `HeroShape` | 48 dp | Solo héroe principal o bienvenida |
| `FabShape` | 30 dp | Solo FAB con geometría propia |

### 3.2 Mapeo por nivel (obligatorio)

- Sección → `shapes.large`.
- Ítem → `shapes.large`; ítem destacado → `shapes.extraLarge`.
- Chip / badge → `shapes.extraSmall`.
- Chip de fecha o métrica → `shapes.medium`.
- Botón, diálogo y hoja → `shapes.medium` (la hoja usa `shapes.large` como contenedor).
- Campos de texto → `shapes.small`.

**No agregues `RoundedCornerShape(...)` nuevo** si existe un token. Tampoco uses `ButtonDefaults.shapes()` en botones de Botso: fuerza `MaterialTheme.shapes.medium` para que el radio coincida con el resto del sistema.

### 3.3 Formas orgánicas de Material 3 Expressive

`MaterialShapes` está disponible y se usa en:

- `MaterialShapes.Pill.toShape()` en `PendingTasksCard` (forma decorativa) y `TaskFilterSectionCard` (contador).
- `MaterialShapes.Circle.toShape()` en `PlatformItem` (tile del ícono) y `SettingsSectionCard` (tile de sección).

```kotlin
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun BotsoAccentShape(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(MaterialShapes.Pill.toShape())
            .background(MaterialTheme.colorScheme.primaryContainer)
    )
}
```

Cuándo usarlas:

- Fondos decorativos, tiles de ícono, badges y máscaras de carrusel.
- No reemplaces la forma base de una tarjeta de contenido: debe seguir `MaterialTheme.shapes.*`.
- Si una forma orgánica recorta contenido dentro de un carrusel, aplica `Modifier.maskClip(MaterialTheme.shapes.large)` al item.
- **Regla de tiles:** tile de sección = `MaterialShapes.Circle`; tile de fila/ítem = `shapes.small` o `shapes.medium`. No mezcles ambas en el mismo nivel.

### 3.4 Hojas inferiores y diálogos

Todas las hojas de Botso comparten `BotsoBottomSheet` (`ui/components/common/`). No crees un `ModalBottomSheet` suelto si el caso encaja:

- Contenedor `surfaceContainerLow`, forma `shapes.large`.
- `DragHandle` con `onSurfaceVariant.copy(alpha = 0.4f)` (decorativo, permitido).
- Encabezado: tile `primaryContainer` (`shapes.medium`, `48.dp`), título `headlineSmall`, subtítulo `bodyMedium`.
- Cuerpo desplazable con `verticalScroll` + `imePadding()`; barra de acciones fija.
- Acciones: `OutlinedButton` (Cancelar) y `Button` (acción principal), ambas con `shapes.medium`.
- Divisores `outlineVariant`.

Diálogos:

- Contenedor `surfaceContainerHigh`, forma `shapes.medium`.
- **Título `headlineSmall`** (no `titleLarge`) y mensaje `bodyMedium`.
- Tile de ícono: `errorContainer` / `onErrorContainer` para destructivo, `primaryContainer` / `onPrimaryContainer` para informativo.
- Botón destructivo: `error` / `onError`. Botón neutro: `TextButton` con `shapes.medium`.
- Usa `BotsoConfirmDeleteDialog` para borrados; nunca borres directamente desde un callback de UI.

---

## 4. Tipografía y jerarquía de datos

### 4.1 Escala real

`BotsoTypography` en `ui/theme/Type.kt`:

| Estilo | Tamaño / peso | Uso aprobado |
|---|---|---|
| `displayLarge` | 112 sp / ExtraBold | Métrica gigante: contador de tareas del héroe |
| `displayMedium` | 56 sp / ExtraBold | Hora de clase, promedio de materia |
| `displaySmall` | 48 sp / ExtraBold | Métrica de pill (promedio en tarjeta de materia) |
| `headlineLarge` | 44 sp / ExtraBold | Título de la top bar, número de día en chip de fecha |
| `headlineMedium` | 34 sp / ExtraBold | Título de tarjeta héroe |
| `headlineSmall` | 26 sp / ExtraBold | Título de sección, título de estado vacío, título de diálogo |
| `titleLarge` | 20 sp / Bold | Título de ítem: materia, tarea, plataforma, fila de Ajustes |
| `titleMedium` | 18 sp / Bold | Subtítulos y filas compactas |
| `bodyLarge` | 16 sp / Medium | Párrafos y mensajes de estado |
| `bodyMedium` | 14 sp / Medium | Descripción, metadatos, texto de formulario |
| `labelLarge` | 14 sp / Bold | Botones de acción |
| `labelSmall` | 11 sp / Medium | Badges, chips, fechas, metadatos pequeños |

### 4.2 Reglas de jerarquía

1. **Un dato principal por tarjeta.** El número o título que el usuario debe leer primero usa `display*` o `headline*`; no pongas dos `displayLarge` compitiendo.
2. **Título de sección = `headlineSmall`.** Es el patrón del Dashboard. No uses `headlineMedium` ni `titleLarge` para el encabezado de una sección completa.
3. **Título de ítem = `titleLarge`.** Materia, tarea, plataforma. Si el ítem es muy compacto, `titleMedium`; nunca `headlineSmall`.
4. **Metadato = `bodyMedium`, `bodySmall` o `labelSmall`.** Profesor, aula, fecha, descripción corta, badge.
5. **El peso ya está en el estilo.** `display*` y `headline*` ya son ExtraBold; `titleLarge` y `titleMedium` ya son Bold. No repitas `fontWeight` salvo que quieras una excepción deliberada.
6. **Números con formato estable.** Promedios con `String.format(Locale.US, "%.1f" / "%.2f")`; horas con `DateTimeFormatter.ofPattern("HH:mm")`; fechas en español con `Locale.forLanguageTag("es")`, como en `PriorityTaskItem`.
7. **Recorta, no rompas.** Títulos y metadatos de una línea llevan `maxLines` + `TextOverflow.Ellipsis`. Descripciones: máximo 2 líneas.
8. **Español de la app.** Títulos y estados en español (`Tareas`, `Semestres`, `Notas`, `¡Día libre!`). No introduzcas inglés en la UI.
9. **Alineación de métricas.** Los números grandes se alinean al final (`Alignment.BottomEnd`) cuando acompañan un texto, como en `CourseGradeItem` y `PendingTasksCard`.

---

## 5. Badges, chips y estados

Taxonomía cerrada. Elige una fila y respeta contenedor + contenido:

| Badge | Contenedor | Contenido | Forma | Ejemplo |
|---|---|---|---|---|
| Materia / acento | `tertiary` | `onTertiary` | `extraSmall` | `PriorityTaskItem` |
| Metadato neutro | `surfaceContainerHighest` | `onSurfaceVariant` | `extraSmall` | Semana, aula, corte |
| En progreso | `primaryContainer` | `onPrimaryContainer` | `extraSmall` | `TaskStatusBadge` |
| Aprobado | `passContainer` | `onPassContainer` | `extraSmall` | Nota aprobada |
| Urgente / error | `errorContainer` | `onErrorContainer` | `extraSmall` | Fecha vencida, aviso de permiso |
| Remota | `secondaryContainer` | `onSecondaryContainer` | `extraSmall` | `SemesterCourseItem` |
| Conteo | `primaryContainer` | `onPrimaryContainer` | `MaterialShapes.Pill` | Contador de tareas |
| Versión | `tertiaryContainer` | `onTertiaryContainer` | `extraSmall` | `SettingsAboutItem` |
| Fecha destacada | `tertiaryContainer` | `onTertiaryContainer` | `medium` | `PriorityTaskItem` |

Reglas:

1. **Nunca derives el contenedor del badge con alpha.** Usa `surfaceContainerHighest` para chips neutros.
2. Un badge comunica **una sola cosa**; no mezcles estado y prioridad en el mismo chip.
3. Los badges no llevan `display*`; máximo `labelSmall` / `labelLarge`.
4. Un ítem puede tener 2–3 badges; más de tres rompe la lectura.

---

## 6. Botones y acciones

| Acción | Componente | Colores |
|---|---|---|
| Principal | `Button` | `primary` / `onPrimary` |
| Secundaria / cancelar | `OutlinedButton` o `TextButton` | `primary` / `onPrimary` con borde `outline` |
| Destructiva | `Button` | `error` / `onError` |
| FAB contextual | `FloatingActionButton` | `tertiary` / `onTertiary` |
| Navegación activa | `Button` en toolbar | `tertiary` / `onTertiary` |
| Navegación inactiva | `Button` en toolbar | `primaryContainer` / `onPrimaryContainer` |

- **Siempre** `shape = MaterialTheme.shapes.medium`; en botones compactos del teclado numérico, `shapes.small`.
- No uses `ButtonDefaults.shapes()`: devuelve la forma Expressive por defecto y rompe la armonía con las tarjetas.
- Altura de botón: `54.dp` para el teclado numérico; deja que el resto use la altura intrínseca de Material.
- Un solo botón primario por sección.

---

## 7. Arquitectura y convenciones del proyecto

### 7.1 Separación estado / UI

Cada pantalla sigue el patrón del Dashboard:

```kotlin
@Composable
fun XScreen(
    modifier: Modifier = Modifier,
    viewModel: XViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    XContent(uiState = uiState, modifier = modifier)
}

@Composable
fun XContent(uiState: XUiState, modifier: Modifier = Modifier) {
    when (uiState) {
        is XUiState.Loading -> { /* LoadingIndicator centrado */ }
        is XUiState.Error -> { /* mensaje con colorScheme.error */ }
        is XUiState.Success -> { /* LazyColumn + secciones */ }
    }
}
```

Reglas:

- El `UiState` vive en `ui/uistate/` como `sealed interface` con `Loading`, `Success` y `Error`.
- `XContent` es pura: recibe estado y callbacks, no conoce el ViewModel ni el repositorio.
- La lógica de negocio no va en la UI. Las notas y validaciones siguen en `CourseGradesViewModel`.
- Los previews llaman a `XContent` con datos falsos, nunca al `XScreen` con Hilt.

### 7.2 Nombres observados

| Sufijo | Significado | Ejemplo |
|---|---|---|
| `XScreen` | Entrada con ViewModel / navegación | `DashboardScreen` |
| `XContent` | UI pura testeable y previsualizable | `DashboardContent` |
| `XSectionCard` | Contenedor de una sección completa | `TodayClassSectionCard`, `TaskFilterSectionCard`, `SemesterSectionCard` |
| `XItem` | Elemento dentro de una lista o carrusel | `ClassItem`, `CourseGradeItem`, `TaskItem`, `SemesterCourseItem` |
| `XCard` | Tarjeta independiente | `PendingTasksCard` |
| `SectionEmptyState` | Estado vacío reutilizable | `SectionEmptyState` |

- Componentes por feature en `ui/components/<feature>/`.
- Compartidos: `ui/components/common/` (hoja, diálogo de borrado) y `dashboard/SectionEmptyState`.
- Firma típica: datos/estado, callbacks, `modifier: Modifier = Modifier` al final.
- Usa `remember` para formatters y mapas derivados; usa `key(item.id)` en listas dinámicas.

### 7.3 Componentes muertos

Antes de crear un componente nuevo, busca si ya existe. `TaskStatusBadge` ya está integrado en `TaskItem` y `SettingsInfoItem` fue eliminado: no los reintroduzcas ni dupliques su función en otro archivo.

---

## 8. Integración con `BotsoMainApp`

### 8.1 Estructura global

`BotsoMainApp` ya provee:

- `CenterAlignedTopAppBar` transparente con título dinámico (`headlineLarge`, `primary`).
- `HorizontalFloatingToolbar` inferior con navegación y FAB contextual.
- `NavHost` con rutas type-safe.
- Diálogos globales de tareas, semestres, cursos y confirmación de borrado.

Una pantalla **no debe**:

- Crear su propio `Scaffold`.
- Agregar otra top bar o un FAB de navegación.
- Pintar un fondo opaco de pantalla completa.
- Duplicar la lógica de diálogos globales.

### 8.2 Fondo transparente

```kotlin
LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 96.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp)
) { /* secciones */ }
```

- No uses `Modifier.background(MaterialTheme.colorScheme.surface)` en la raíz.
- No agregues `Color.White` / `Color.Black` como fondo.
- Si necesitas una superficie, que sea una tarjeta con token, no la pantalla completa.

### 8.3 Padding inferior y `HorizontalFloatingToolbar`

`BotsoMainApp` pasa al `NavHost` solo el padding superior:

```kotlin
NavHost(
    modifier = Modifier
        .fillMaxSize()
        .padding(top = paddingValues.calculateTopPadding())
)
```

La toolbar flota sobre el contenido y se oculta al hacer scroll. Por eso:

- Todo `LazyColumn` de pantalla reserva **al menos** la altura de la toolbar + margen: `96.dp` (estándar del proyecto) o `112.dp` si hay contenido alto.
- Si usas `Column` con `verticalScroll`, agrega un `Spacer(Modifier.height(112.dp))` al final.
- No confíes en el `paddingValues` inferior del `Scaffold`: no se aplica al `NavHost`.

### 8.4 Navegación y estado

- Rutas nuevas en `navigation/Routes.kt` como `@Serializable`.
- La navegación se dispara desde `BotsoMainApp` o callbacks de la pantalla; no navegues dentro de un componente de presentación.
- Mantén `launchSingleTop`, `restoreState` y `saveState` como en las rutas existentes.

---

## 9. Checklist operativo

### Referencia y niveles

- [ ] La pantalla se parece al Dashboard: raíz transparente, `LazyColumn` con `bottom = 96.dp`, secciones `surfaceContainerLow` + `shapes.large`.
- [ ] Cada elemento respeta su nivel (sección / ítem / chip / botón) según §1.
- [ ] Hay un solo héroe por pantalla y el resto son secciones.

### Formas

- [ ] Tarjetas de sección e ítem con `shapes.large`; ítem destacado `extraLarge`; chips `extraSmall`; botones, diálogos y hojas `medium`.
- [ ] No hay `RoundedCornerShape(...)` nuevo sin justificar.
- [ ] No hay `ButtonDefaults.shapes()` en botones de Botso.
- [ ] Los tiles usan la regla de §3.3 (sección = Circle, fila = `shapes.small`).
- [ ] Los items de carrusel usan `maskClip` con el token correcto.

### Color y contraste

- [ ] No hay colores hexadecimales, `Color.White`, `Color.Black` ni verdes/rojos hardcodeados en la UI.
- [ ] Cada texto usa el token `on*` de su contenedor, o una inversión `rol` ↔ `rolContainer` verificada.
- [ ] Ningún título de sección usa `tertiary`/`secondary`/`primary` sobre `surfaceContainer*`; van en `onSurface`.
- [ ] La tarjeta de ítem es `surfaceContainerHigh`; ningún estado semántico pinta la tarjeta completa.
- [ ] Los chips y badges `tertiary` usan `onTertiary`; los `tertiaryContainer` usan `onTertiaryContainer`.
- [ ] Ningún badge deriva su fondo con `copy(alpha = ...)`.
- [ ] Aprobado usa `LocalBotsoColors`; reprobado usa `error`.
- [ ] Modo claro y oscuro legibles; nada desaparece.

### Tipografía

- [ ] Título de sección `headlineSmall`; título de ítem `titleLarge`; metadato `bodyMedium` / `labelSmall`.
- [ ] No hay `headlineMedium` en tarjetas que no sean el héroe.
- [ ] Números con formato estable (`Locale.US`, 1–2 decimales; horas `HH:mm`).
- [ ] Títulos y metadatos largos con `maxLines` + `TextOverflow.Ellipsis`.
- [ ] Textos en español y estado vacío accionable.

### Arquitectura

- [ ] Existe `XScreen` + `XContent`; `XContent` no conoce el ViewModel.
- [ ] El estado viene de `XUiState` (`Loading` / `Success` / `Error`).
- [ ] La pantalla no crea `Scaffold`, top bar ni FAB propios.
- [ ] La raíz es transparente.
- [ ] Las listas vacías reutilizan `SectionEmptyState`.
- [ ] Los carruseles usan `HorizontalUncontainedCarousel` + `rememberCarouselState`.
- [ ] No se duplica lógica de negocio (notas, validaciones, cálculos) en la UI.

### Verificación final

- [ ] `./gradlew :app:compileDebugKotlin` compila sin errores.
- [ ] Si tocaste lógica de notas o estados, `./gradlew :app:testDebugUnitTest` pasa.
- [ ] Existe preview en Light y Dark (`uiMode = Configuration.UI_MODE_NIGHT_YES`), con datos y vacío.
- [ ] El resultado se parece al Dashboard: base neutra, un acento por tarjeta, datos grandes y formas tokenizadas.

---

## 10. Errores comunes

| Error | Por qué rompe el sistema | Corrección |
|---|---|---|
| `RoundedCornerShape(24.dp)` nuevo | Ignora `BotsoShapes` y desincroniza radios | `MaterialTheme.shapes.medium` |
| `ButtonDefaults.shapes()` | Forma Expressive distinta a las tarjetas | `MaterialTheme.shapes.medium` |
| `Color(0xFF...)` en una pantalla | Rompe modo oscuro y color dinámico | Token de `MaterialTheme.colorScheme` o `LocalBotsoColors` |
| `headlineMedium` en una sección | Compite con el héroe | `headlineSmall` |
| `headlineSmall` en un ítem de lista | Sobrecarga la lista y rompe la jerarquía | `titleLarge` |
| `surfaceContainer` en un ítem | El ítem se hunde en la sección | `surfaceContainerHigh` |
| Tarjeta pintada con `passContainer` / `primaryContainer` | El estado inunda la tarjeta y pierde la base neutra | Tarjeta neutra + chip semántico |
| Badge con `contentColor.copy(alpha = 0.12f)` | Contraste impredecible en claro/oscuro/dinámico | `surfaceContainerHighest` o contenedor semántico |
| Texto `primary` sobre `secondary` | Contraste y jerarquía impredecibles | `onSecondary` o inversión completa del rol |
| `tertiary` como texto sobre `surfaceContainerLow` | Con Dynamic Color se vuelve amarillo brillante y se pierde | Título en `onSurface`; acento en badge con `onTertiary` |
| `tertiary` sobre `primaryContainer` en la toolbar | Cruce de roles con contraste impredecible | Activo `tertiary`/`onTertiary`; inactivo `primaryContainer`/`onPrimaryContainer` |
| `Color.Green` para aprobado | No respeta la paleta ni el modo oscuro | `LocalBotsoColors.passContainer` / `onPassContainer` |
| Fondo `surface` en la raíz | Tapa el fondo base y la top bar transparente | Deja la raíz sin `background` |
| `contentPadding = PaddingValues(16.dp)` con toolbar | El último item queda debajo de la toolbar | `bottom = 96.dp`–`112.dp` |
| `displayLarge` en cada item | Comprime la jerarquía y rompe la lectura | Reserva `display*` para la métrica principal |
| Estado vacío con `Card` propio | Duplica estilos y pierde el patrón | Reutiliza `SectionEmptyState` |
| Diálogo con `titleLarge` | Inconsistente con hojas y confirmaciones | `headlineSmall` |
| `Scaffold` dentro de una pantalla | Duplica top bar/toolbar y descuadra el layout | Usa el `Scaffold` global de `BotsoMainApp` |

---

## 11. Evidencia de la que sale esta skill

- `ui/screens/DashboardScreen.kt`: `LazyColumn` con `contentPadding`, estados y previews de éxito/vacío.
- `ui/components/dashboard/`: `SectionCard`, `Item`, `SectionEmptyState`, carruseles, chips y parejas de color reales.
- `ui/theme/Color.kt`: paleta institucional, semántica de aprobado y `LocalBotsoColors`.
- `ui/theme/Theme.kt`: `MaterialExpressiveTheme`, `MotionScheme.expressive()`, auditoría de contraste dinámico.
- `ui/theme/Type.kt`: escala tipográfica y usos documentados.
- `ui/theme/Shape.kt`: `BotsoShapes`, `HeroShape`, `FabShape`.
- `navigation/BotsoMainApp.kt`: top bar transparente, `HorizontalFloatingToolbar`, `NavHost` y padding superior únicamente.
- `ui/components/common/`: `BotsoBottomSheet` y `BotsoConfirmDeleteDialog` como contenedores de diálogo oficiales.
