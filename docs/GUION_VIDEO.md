# Guion para el video de sustentación de GameMatch

Duración objetivo: 15 minutos. Habla con tus propias palabras y muestra cada función mientras la explicas.

## 0:00–1:00 · Presentación

> Buenos días. Mi nombre es Mateo Escudero y voy a presentar GameMatch, mi proyecto final de Desarrollo Móvil. Es una aplicación Android creada con Kotlin y Jetpack Compose para explorar videojuegos gratuitos, guardar favoritos y escribir reseñas personales. Además integra una API REST, almacenamiento local, preferencias y la cámara del dispositivo.

Muestra el ícono de la app y ábrela.

## 1:00–3:00 · Pantalla principal y API

> Al iniciar se muestra un catálogo dinámico obtenido de la API pública FreeToGame. La conexión se realiza con Retrofit y las imágenes se cargan desde internet con Coil. Mientras se descarga la información aparece un estado de carga. Si ocurre un error de conexión, la aplicación muestra un mensaje y permite reintentar. Cuando ya existen datos guardados, puede mostrar el último catálogo incluso sin internet.

Desliza la lista y usa el buscador con el nombre o género de un juego. Pulsa el botón de actualizar.

## 3:00–5:00 · Detalle y navegación

> La aplicación tiene cuatro pantallas principales: inicio, detalle, favoritos y ajustes. La navegación está construida con Navigation Compose. Al seleccionar un juego se envía su identificador a la pantalla de detalle. Aquí se muestra su portada, género y descripción. La interfaz está hecha completamente con componentes de Material 3 y se adapta al tema claro u oscuro.

Abre un juego y señala su imagen, título, género y descripción.

## 5:00–7:00 · Room, favoritos y reseñas

> Room almacena los datos estructurados de la aplicación. El usuario puede marcar un juego como favorito y también escribir una reseña personal. Estos datos se mantienen aunque se cierre la aplicación. Cuando el catálogo se actualiza desde internet, el repositorio conserva el estado de favorito y la reseña para que la información del usuario no se pierda.

Añade un favorito. Escribe una reseña corta y guárdala. Regresa y abre la pestaña Favoritos para demostrar que aparece.

## 7:00–8:30 · DataStore

> Para las preferencias simples utilizo Preferences DataStore. En Ajustes se puede activar el modo oscuro. El ViewModel observa esta preferencia como un Flow, por eso la interfaz cambia de forma reactiva. La selección queda guardada y se restaura al volver a abrir la aplicación.

Activa el modo oscuro, cierra y vuelve a abrir la app para demostrar que se conserva.

## 8:30–10:30 · Cámara y permisos

> Como funcionalidad de hardware integré la cámara. Desde el detalle, el usuario puede tomar una fotografía de su colección física. Antes de abrirla, Android solicita el permiso de cámara en tiempo de ejecución. Si el usuario rechaza el permiso, la aplicación no se cierra: muestra un mensaje indicando que puede habilitarlo desde los ajustes del dispositivo.

Pulsa la cámara. Muestra primero el permiso; si es posible, demuestra tanto el rechazo como la aceptación y toma una foto.

## 10:30–13:00 · Arquitectura y código

Muestra `docs/diagrama-arquitectura.svg` y luego algunos archivos en Android Studio.

> La aplicación utiliza MVVM y el patrón Repositorio. La capa de UI contiene las pantallas de Compose. GameViewModel administra el estado con StateFlow y ejecuta operaciones asíncronas con viewModelScope y corrutinas. La UI nunca accede directamente a Retrofit, Room o DataStore; todas las operaciones pasan por GameRepository. La implementación del repositorio combina GameApiService para datos remotos, GameDao para Room y SettingsDataSource para DataStore.

> El flujo comienza cuando la interfaz genera un evento. El ViewModel llama al repositorio, el repositorio consulta o actualiza la fuente correspondiente y los Flow notifican el resultado. Finalmente, StateFlow actualiza la interfaz de Compose automáticamente.

Abre brevemente `GameViewModel.kt`, `GameRepository.kt`, `GameRepositoryImpl.kt`, `GameDao.kt` y `SettingsManager.kt`. No leas todo el código: señala la responsabilidad de cada archivo.

## 13:00–14:00 · Pruebas y manejo de errores

> Añadí pruebas unitarias para comprobar los mapeos entre Room y el modelo de dominio. También pruebo que una actualización remota conserve los favoritos y reseñas y que los errores de red se propaguen correctamente hacia la interfaz. El proyecto compila y pasó el análisis estático de Android.

Muestra las clases `GameMapperTest` y `GameRepositoryImplTest`, o el resultado exitoso de las pruebas.

## 14:00–15:00 · Despliegue y cierre

> Para el despliegue configuré una firma release. Generé un APK firmado para instalación directa y un AAB firmado listo para subir a Play Store. La clave de firma se mantiene privada y no se incluye en GitHub. Como conclusión, GameMatch cumple los requisitos de Compose, navegación, MVVM, Repository, Room, DataStore, Retrofit, corrutinas, StateFlow, cámara, permisos y despliegue.

> Gracias por su atención.

Muestra los archivos `GameMatch-v1.0-release.apk` y `GameMatch-v1.0-release.aab` dentro de `entrega/`.

## Lista de comprobación antes de grabar

- Activa “No molestar” para que no aparezcan notificaciones personales.
- Verifica que el emulador o teléfono tenga internet y cámara disponible.
- Escribe previamente una reseña corta para evitar silencios largos.
- Comprueba que el enlace del video permita acceso al profesor.
- No muestres `keystore.properties`, la contraseña ni la clave `.jks`.
- No leas el guion palabra por palabra: úsalo como apoyo y explica lo que estás mostrando.
