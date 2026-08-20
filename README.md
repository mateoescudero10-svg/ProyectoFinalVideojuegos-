# GameMatch - Gestor de Videojuegos 🎮

Este proyecto es una aplicación Android completa desarrollada con **Jetpack Compose** que permite a los usuarios explorar un catálogo de videojuegos, gestionar sus favoritos y capturar fotos de su propia colección física.

## 🚀 Características

- **Exploración de Juegos:** Listado dinámico de juegos consumiendo la API de [FreeToGame](https://www.freetogame.com/api-doc).
- **Detalle de Juego:** Información detallada sobre cada título, incluyendo género, plataforma y descripción.
- **Favoritos (Room):** Permite guardar juegos en una base de datos local para acceso offline.
- **Configuración (DataStore):** Persistencia de ajustes de usuario como el **Modo Oscuro**.
- **Hardware (Cámara):** Integración con la cámara del dispositivo para capturar fotos de la colección del usuario en la pantalla de detalles.
- **Gestión de Permisos:** Manejo de permisos en tiempo de ejecución para el uso de hardware.

## 🏗️ Arquitectura y Tecnologías

La aplicación sigue los principios de **Clean Architecture** y el patrón de diseño **MVVM**:

- **UI:** Jetpack Compose para una interfaz moderna y reactiva.
- **Navegación:** Compose Navigation para el flujo entre pantallas.
- **ViewModel:** Gestión de estado de UI y lógica de negocio.
- **Repository:** Fuente de verdad única que coordina datos locales (Room) y remotos (Retrofit).
- **Data Sources:** 
    - **Retrofit:** Para el consumo de la API REST.
    - **Room:** Para persistencia de datos estructurados.
    - **DataStore:** Para almacenamiento de preferencias simples.
- **Coil:** Librería para la carga de imágenes optimizada desde internet.

## 📸 Capturas de Pantalla

*(Aquí puedes añadir capturas de tu app una vez la corras en el emulador)*

## 🛠️ Instalación

1. Clona este repositorio.
2. Abre el proyecto en **Android Studio Ladybug** (o superior).
3. Sincroniza el proyecto con Gradle.
4. Ejecuta la aplicación en un emulador o dispositivo físico.

---
**Desarrollado por:** Mateo Escudero
**Semestre:** 2026-II
