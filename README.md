# Agrosoft móvil

App Android de **Agrosoft** para los roles **Encargado técnico** y **Aprendiz**. Complementa la plataforma web: el Administrador usa solo la web y no puede iniciar sesión en la móvil.

## Tecnologías

- Kotlin y Jetpack Compose
- Arquitectura MVVM
- Retrofit + OkHttp + kotlinx.serialization
- Room (permisos y datos locales), enfoque offline-first
- Sesión cifrada con Android Keystore y DataStore

## Cómo ejecutarla

1. Instala Android Studio con JDK 17 o superior y el SDK de Android (`minSdk` 24).
2. Abre la carpeta del proyecto y deja que Gradle sincronice (Android Studio crea `local.properties` con la ruta del SDK).
3. Levanta el backend de Agrosoft (NestJS) en el puerto 3000.
4. Ejecuta la variante `debug` en un emulador. La URL base es `http://10.0.2.2:3000/`.

En un teléfono físico `10.0.2.2` no funciona: hay que apuntar a la IP del equipo donde corre el backend.

## Backend

La app se conecta al backend de Agrosoft (NestJS) para autenticación, permisos y datos. Las pantallas y los botones dependen de los permisos que devuelve `GET /permisos/mios`.

Más detalles de reglas y decisiones del proyecto en [`CLAUDE.md`](CLAUDE.md).
