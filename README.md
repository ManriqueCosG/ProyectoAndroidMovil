## Entrega 1

[Ver capturas de la aplicación (PDF)](CAPTURAS.pdf)

## Entrega 2

[Ver capturas de la aplicación (PDF)](CAPTURAS 2.pdf)

## Entrega 3 (UT4): Los datos se quedan

### 1. Esquema de la Base de Datos (Room)
La base de datos `GastroVoteDatabase` gestiona tres entidades principales con el patrón Singleton:
- **`bares`**: `barId` (PK), `nombre`, `tapa`, `descripcion`, `precio`, `direccion`, `telefono`, `web`, `resenado`, `favorito`.
- **`resenas`**: `id` (PK autogenerado), `barId` (FK hacia `bares`), `fecha` (long), `tamano`, `precioFinal`, `puntuacion`, `calidadPrecio`, `etiquetas`, `meGusta`, `comentario`.
- **`logros`**: `logroId` (PK), `nombre`, `descripcion`, `conseguido`, `fecha`.
- **Relación Uno a Varios (`BarConResenas`)**: Modela un bar con su lista de reseñas asociadas mediante `@Embedded` y `@Relation(parentColumn = "id", entityColumn = "barId")`, consultada mediante operaciones transaccionales (`@Transaction`).

### 2. Tabla de Pruebas
| N.º | Prueba | Resultado Esperado | Estado |
|---|---|---|---|
| 1 | Primera ejecución con app recién instalada | Se cargan automáticamente los 8 bares desde `bares.json` y los 4 logros en segundo plano. | ✅ OK |
| 2 | Publicar, editar y borrar reseñas | La puntuación media (`AVG`), el progreso de la ruta (`COUNT`) y la lista de Mis Reseñas se actualizan correctamente. | ✅ OK |
| 3 | Filtrar Mis Reseñas por bar | El `Spinner` permite filtrar las reseñas por cada uno de los bares o ver "Todos los bares". | ✅ OK |
| 4 | Persistencia al cerrar la app | Al cerrar la aplicación por completo y volver a abrirla, reseñas, favoritos y logros se mantienen guardados en SQLite. | ✅ OK |
| 5 | Desbloquear logros | Se desbloquean los logros ("Primer bocado", "Crítico gastronómico", "Corazón tapero", "Ruta completada") al cumplir las condiciones y se notifica al usuario. | ✅ OK |
| 6 | Database Inspector | Revisión visual de las tablas `bares`, `resenas` y `logros` en Android Studio (`App Inspection → Database Inspector`). | ✅ OK |
| 7 | Recordatorio con WorkManager | Verificación del recordatorio periódico diario (con restricción de batería no baja) y prueba manual desde el botón en Ajustes. | ✅ OK |
