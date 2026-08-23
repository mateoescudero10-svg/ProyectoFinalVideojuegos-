# Arquitectura de GameMatch

GameMatch usa MVVM y una capa de repositorio como única entrada a los datos. La interfaz nunca accede directamente a Room, Retrofit ni DataStore.

![Diagrama de arquitectura de GameMatch](diagrama-arquitectura.png)

La versión vectorial editable está disponible en [`diagrama-arquitectura.svg`](diagrama-arquitectura.svg).

```mermaid
flowchart TD
    UI[Jetpack Compose\nLista · Detalle · Favoritos · Ajustes] --> VM[GameViewModel\nStateFlow + viewModelScope]
    VM --> REPO[GameRepository]
    REPO --> IMPL[GameRepositoryImpl]
    IMPL --> ROOM[(Room\ncatálogo, favoritos y reseñas)]
    IMPL --> API[Retrofit\nFreeToGame REST API]
    IMPL --> DS[(DataStore\nmodo oscuro)]
    UI --> CAMERA[Cámara del dispositivo\npermiso en tiempo de ejecución]
```

## Flujo de datos

1. `GameViewModel` observa los juegos y favoritos como `Flow` desde el repositorio.
2. El repositorio descarga el catálogo mediante Retrofit y lo guarda en Room.
3. Durante una actualización conserva los favoritos y las reseñas creadas por el usuario.
4. Room notifica los cambios y el `StateFlow` actualiza Compose automáticamente.
5. DataStore conserva el modo oscuro entre ejecuciones.

La base local permite seguir viendo el último catálogo descargado cuando no hay conexión. La UI diferencia carga inicial, contenido, catálogo vacío y error con opción de reintento.
