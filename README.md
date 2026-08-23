# GameMatch 🎮

Aplicación Android para descubrir videojuegos gratuitos, guardar favoritos, escribir reseñas personales y registrar visualmente una colección mediante la cámara.

## Funciones

- Catálogo remoto de [FreeToGame](https://www.freetogame.com/api-doc) con búsqueda por título, género o plataforma.
- Estados visibles de carga, éxito, catálogo vacío y error; si existe caché, la app la mantiene disponible sin conexión.
- Detalle de cada juego con imagen, descripción, favoritos y reseña personal.
- Favoritos y reseñas persistidos con Room y protegidos al actualizar el catálogo.
- Modo oscuro persistido con Preferences DataStore.
- Captura mediante la cámara con solicitud de permiso en tiempo de ejecución y tratamiento del rechazo.
- Cuatro pantallas navegables construidas con Jetpack Compose.

## Arquitectura y tecnologías

El proyecto aplica MVVM y patrón Repositorio. `GameViewModel` expone estado reactivo mediante `StateFlow`; `GameRepository` separa la UI de Room, Retrofit y DataStore. Las operaciones asíncronas usan corrutinas y `viewModelScope`.

Tecnologías principales: Kotlin, Jetpack Compose, Navigation Compose, Room, DataStore, Retrofit/Gson, Coil, corrutinas y Material 3.

Consulta el [diagrama y flujo de arquitectura](docs/ARQUITECTURA.md) y el [guion para el video de sustentación](docs/GUION_VIDEO.md).

## API

- Base: `https://www.freetogame.com/api/`
- Recurso principal: `GET games`
- No requiere clave de API.

## Pantallas y capturas reales

1. **Inicio:** catálogo dinámico, búsqueda, actualización y estados de red.
2. **Detalle:** datos del juego, favorito, reseña y cámara.
3. **Favoritos:** lista local reactiva.
4. **Ajustes:** preferencia persistente de modo oscuro.

![Catálogo de GameMatch](docs/screenshots/home.png)

![Detalle y reseña](docs/screenshots/detail.png)

![Favoritos guardados](docs/screenshots/favorites.png)

![Ajustes persistentes](docs/screenshots/settings.png)

![Modo oscuro restaurado después de reiniciar](docs/screenshots/dark-mode.png)

El flujo de permisos también está documentado en [solicitud de cámara](docs/screenshots/camera-permission.png) y [permiso rechazado](docs/screenshots/camera-denied.png).

## Ejecutar y comprobar

Requisitos: Android Studio con JDK 21 y Android SDK 37.

```text
gradlew.bat testDebugUnitTest
gradlew.bat assembleDebug
```

El APK de pruebas queda en `app/build/outputs/apk/debug/`.

## Generar la entrega firmada

El archivo local `keystore.properties` (ignorado por Git) debe contener:

```properties
storeFile=app/gamematch-release.jks
storePassword=CONTRASENA_SEGURA
keyAlias=gamematch
keyPassword=CONTRASENA_SEGURA
```

Con la configuración de firma incluida en el proyecto:

```text
gradlew.bat assembleRelease bundleRelease
```

Los artefactos quedan en `app/build/outputs/apk/release/` y `app/build/outputs/bundle/release/`. El archivo `.jks` y sus contraseñas deben respaldarse en un lugar privado; perderlos impide publicar futuras actualizaciones con la misma identidad.

La entrega generada se reunió también en `entrega/` con los nombres `GameMatch-v1.0-debug.apk`, `GameMatch-v1.0-release.apk` y `GameMatch-v1.0-release.aab`. Esta carpeta se ignora en Git para no subir binarios pesados.

## Permisos

`INTERNET` descarga el catálogo y `CAMERA` permite tomar una foto desde el detalle. La cámara se declara opcional, por lo que la app puede instalarse en equipos que no la tengan.

## Autor

Mateo Escudero · Proyecto final 2026-II
