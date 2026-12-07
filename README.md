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
4. Ejecuta la variante `debug`. En el emulador la URL base es `http://10.0.2.2:3000/`.

En un teléfono físico `10.0.2.2` no funciona: agrega en `local.properties` (no se sube a Git) la IP del equipo en el WiFi, p. ej. `api.host.device=192.168.137.232` (y `api.port=3000` si cambia). La app elige sola entre emulador y teléfono en ejecución; el HTTP en claro se permite solo en debug hacia esos dos hosts.

## Backend

La app se conecta al backend de Agrosoft (NestJS) para autenticación, permisos y datos. Las pantallas y los botones dependen de los permisos que devuelve `GET /permisos/mios`.

Más detalles de reglas y decisiones del proyecto en [`CLAUDE.md`](CLAUDE.md).

## Mapa del proyecto

Todo el código vive en `app/src/main/java/com/agrosoft/app/`. Hay tres carpetas principales:

- **`core/`**: lo compartido por toda la app (red, sesión, base de datos, tema, componentes).
- **`data/`**: la conexión con el backend, un módulo por carpeta (API, DTOs, repositorio).
- **`feature/`**: las pantallas. Cada pantalla tiene `...Screen.kt` (lo que se ve), `...ViewModel.kt` (la lógica) y `...UiState.kt` (los datos que muestra).

Archivos en la raíz: `AgrosoftApplication.kt` (arranque de la app) y `MainActivity.kt` (actividad única que aloja Compose).

### core/

| Archivo | Qué hace |
|---|---|
| `database/AppDatabase.kt` | Base de datos Room única (permisos, cola de pendientes, Territorio, Actividades, Fitosanitario, Ventas y Notificaciones). |
| `di/AppContainer.kt` | Crea y entrega las dependencias (no se usa Hilt). |
| `navigation/AppNavHost.kt` | Define las rutas y la navegación entre pantallas. |
| `network/ApiBaseUrl.kt` | Elige la URL del backend: emulador (`10.0.2.2`) o teléfono real (`api.host.device`). |
| `network/ApiClient.kt` | Configura Retrofit y OkHttp. |
| `network/ApiCaller.kt` | Ejecuta llamadas y traduce los errores a mensajes. |
| `network/ApiResult.kt` | Resultado de una llamada: éxito o error. |
| `network/ConnectivityMonitor.kt` | Informa si hay conexión a internet. |
| `permissions/UserPermissions.kt` | Claves de permisos y comprobación `can(...)`; con `readOnly` (Aprendiz) solo concede las de "ver". |
| `session/SessionManager.kt` | Maneja abrir, restaurar, revalidar y cerrar sesión. |
| `session/SessionStore.kt` | Contrato para guardar la sesión. |
| `session/DataStoreSessionStore.kt` | Guarda token y usuario en DataStore. |
| `session/TokenCipher.kt` | Cifra el token con Android Keystore. |
| `session/JwtExpiry.kt` | Lee la fecha de vencimiento del JWT. |
| `session/SessionModels.kt` | Modelos de la sesión y del usuario. |
| `sync/OutboxEntity.kt` | Tabla de la cola de pendientes por sincronizar. |
| `sync/OutboxDao.kt` | Consultas a la cola de pendientes. |
| `sync/OutboxRepository.kt` | Los módulos guardan aquí lo que hacen sin red (o unen un cambio a uno ya pendiente). |
| `sync/SyncHandler.kt` | Contrato para enviar al servidor los pendientes de un módulo. |
| `sync/SyncEngine.kt` | Envía los pendientes en orden cuando hay red. |
| `sync/SyncOutcomes.kt` | Traduce un error de una llamada a lo que hace la cola (reintentar, pedir sesión o rechazar). |
| `sync/SyncScheduler.kt` | Contrato para pedir una sincronización. |
| `sync/SyncWorker.kt` | Trabajo de WorkManager que ejecuta la sincronización. |
| `media/PhotoCompressor.kt` | Reduce las fotos a JPEG de hasta 420 KB para que quepan en el límite del backend. |
| `media/CameraCapture.kt` | Archivo temporal para la cámara (FileProvider). |
| `media/GalleryConsentStore.kt` | Recuerda que ya se aceptó la hoja informativa de la galería. |
| `notifications/SyncNotifier.kt` | Notificación del sistema cuando el servidor rechaza algo hecho sin internet. |
| `validation/FormValidators.kt` | Validaciones de formularios (correo, contraseña, etc.). |
| `ui/UiText.kt` | Textos de interfaz (recursos o cadenas). |
| `ui/theme/Color.kt`, `Dimens.kt`, `Type.kt`, `Theme.kt` | Colores, tamaños, tipografías y tema general. |

### core/ui/components/ (componentes reutilizables)

| Componente | Qué es |
|---|---|
| `AgrosoftAuthLayout.kt` | Estructura común de las pantallas de autenticación. |
| `AgrosoftGlassAuthLayout.kt` | Variante del Login: foto de fondo sin capa oscura y tarjeta de vidrio (desenfoque en Android 12+). |
| `AgrosoftAvatarPicker.kt` | Selector de foto de perfil. |
| `AgrosoftBackButton.kt` | Botón de volver. |
| `AgrosoftOutlinedBackButton.kt` | Botón de volver con borde ("Volver a Cultivos"). |
| `AgrosoftOutlinedButton.kt` | Botón secundario con borde verde ("Ver detalle"). |
| `AgrosoftBottomBar.kt` | Barra inferior de pestañas; la elegida se pinta entera de verde claro. |
| `AgrosoftChevronLink.kt` | Enlace de ancho completo con flecha a la derecha ("Ver cultivos ›"). |
| `AgrosoftCard.kt` | Tarjeta blanca con borde suave para agrupar contenido (distribución y alineación del contenido configurables). |
| `AgrosoftButton.kt` | Botón principal. |
| `AgrosoftCheckbox.kt` | Casilla de verificación. |
| `AgrosoftCodeInput.kt` | Campo para el código de verificación de 6 caracteres. |
| `AgrosoftDateField.kt` | Campo de fecha con selector de calendario. |
| `AgrosoftContextCard.kt` | Recuadro de solo lectura con el contexto de un registro (por ejemplo "CONTEXTO DEL CULTIVO"), de dos en dos. |
| `AgrosoftCompactEntityCard.kt` | Tarjeta compacta de un registro: ícono, nombre, contexto, chip de estado y datos. |
| `AgrosoftDatum.kt` | Un dato con su etiqueta encima (por ejemplo "Área total" y "1,82 ha"); con `compact` usa la etiqueta en mayúsculas pequeñas del diseño. |
| `AgrosoftDatumRow.kt` | Datos en fila entre dos líneas divisorias. |
| `AgrosoftFormHeading.kt` | Título verde de un formulario, sin subtítulo. |
| `AgrosoftFormSection.kt` | Tarjeta de formulario con título verde subrayado ("Datos generales"). |
| `AgrosoftImagePlaceholder.kt` | Marcador de imagen verde claro (con chip encima opcional). |
| `AgrosoftSummaryCard.kt` | Tarjeta de resumen de Inicio: ícono y número de un color, etiqueta y detalle; solo informativa. Con `compact` es la variante del Aprendiz (tres por fila). |
| `AgrosoftHomeHeader.kt` | Encabezado de Inicio: fecha y saludo "Hola, nombre". |
| `AgrosoftHomeSectionTitle.kt` | Título de sección de Inicio ("Resumen del día", "Accesos rápidos"). |
| `AgrosoftShortcutCard.kt` | Acceso rápido de Inicio: ícono en cuadro verde claro, texto y flecha. |
| `AgrosoftMetricCard.kt` | Tarjeta pequeña con una cifra destacada. |
| `AgrosoftRejectedActions.kt` | "Reintentar envío" y "Descartar" de un registro rechazado por el servidor; descartar pide confirmación. |
| `AgrosoftSectionHeader.kt` | Encabezado de sección (título y subtítulo a la izquierda) con botón de acción opcional a la derecha, en la misma fila. |
| `AgrosoftSelectableCard.kt` | Tarjeta con ícono y etiqueta que se puede seleccionar. |
| `AgrosoftSelectableCardRow.kt` | Fila de tarjetas seleccionables del mismo ancho. |
| `AgrosoftTabs.kt` | Pestañas de texto con línea verde bajo la elegida. |
| `AgrosoftFilterChips.kt` | Fila de filtros tipo etiqueta (una opción activa). |
| `AgrosoftPhotoGrid.kt` | Cuadrícula de 3 fotos por fila con "x" para quitarlas. |
| `AgrosoftPermissionSheet.kt` | Hoja inferior que explica un permiso antes de pedirlo. |
| `AgrosoftPermissionWarning.kt` | Caja ámbar de permiso negado, con enlace. |
| `AgrosoftPhoto.kt` | Miniatura de una foto guardada en el teléfono. |
| `AgrosoftDropdownField.kt` | Campo de lista desplegable. |
| `AgrosoftEmptyState.kt` | Lista sin registros como en el diseño: tarjeta de 130 de alto con el texto centrado; con `card = false`, solo el texto (avisos "no encontrado"); con `icon`, `actionText` y `onAction`, la variante de 210 de alto con ícono y botón (cultivos del técnico). |
| `AgrosoftFieldContainer.kt` | Contenedor común (etiqueta y error) de los campos. |
| `AgrosoftFooter.kt` | Pie de página de las pantallas de autenticación. |
| `AgrosoftIconBadge.kt` | Icono dentro de un círculo o insignia. |
| `AgrosoftInfoMessage.kt` | Mensaje informativo (por ejemplo, el aviso verde). |
| `AgrosoftLastUpdatedNotice.kt` | Aviso gris "Última actualización: dd/MM/yyyy HH:mm" con la hora de la última descarga guardada (la lleva el Aprendiz). |
| `AgrosoftPasswordField.kt` | Campo de contraseña con mostrar/ocultar. |
| `AgrosoftScreenHeader.kt` | Encabezado con título de una pantalla. |
| `AgrosoftResponsibleLine.kt` | Línea "Responsable: nombre" de las tarjetas de unidad, con el nombre en negrita. |
| `AgrosoftStatusChip.kt` | Etiqueta redondeada con el estado de un registro (verde, ámbar, roja o gris). |
| `AgrosoftSyncBar.kt` | Aviso siempre visible: "N registros pendientes de sincronizar". Ámbar (técnico) o naranja (Aprendiz) con el parámetro `tone` (`SyncBarTone`). |
| `AgrosoftTextDivider.kt` | Separador con texto. |
| `AgrosoftTextField.kt` | Campo de texto. |
| `AgrosoftTextLink.kt` | Enlace de texto. |
| `AgrosoftTintedIcon.kt` | Ícono dentro de un cuadro redondeado del mismo color con fondo suave (ámbar, rojo o verde: `NoticeTone`). |
| `AgrosoftNoticeCard.kt` | Tarjeta de un aviso: ícono tintado, título, mensaje, fecha y punto verde si está sin leer. |
| `AgrosoftTopBar.kt` | Barra superior verde con el logo del SENA, el usuario y cerrar sesión. |
| `ErrorMessage.kt` | Mensaje de error. |
| `LoadingIndicator.kt` | Indicador de carga. |

### data/

| Archivo | Qué hace |
|---|---|
| `auth/AuthApi.kt` | Endpoints de autenticación (Retrofit). |
| `auth/AuthDtos.kt` | Cuerpos de petición y respuesta de autenticación. |
| `auth/AuthRepository.kt` | Login, registro, verificación y recuperación. |
| `permisos/PermisosApi.kt` | Endpoint `GET /permisos/mios`. |
| `permisos/PermisosLocal.kt` | Tabla y consultas de permisos en Room. |
| `permisos/PermisosStore.kt` | Guarda y observa los permisos del usuario. |
| `actividades/ActividadesApi.kt` | Endpoints de actividades y evidencias. |
| `actividades/ActividadesDtos.kt` | Respuestas y cuerpos de petición de actividades y evidencias. |
| `actividades/ActividadesLocal.kt` | Tablas y consultas de Room: actividades y evidencias guardadas, con su estado de envío. |
| `actividades/ActividadesModels.kt` | Modelos que muestran las pantallas y conversiones desde y hacia el caché. |
| `actividades/ActividadesRepository.kt` | Descargar actividades y evidencias para verlas sin internet; reintentar o descartar lo que quedó pendiente de versiones anteriores. |
| `actividades/ActividadesSyncHandler.kt` | Envía lo que quedó pendiente de versiones anteriores (la app ya no crea actividades); se borrará cuando no haya pendientes. |
| `actividades/EvidenceFiles.kt` | Fotos de las evidencias como archivos privados del teléfono. |
| `fitosanitario/FitosanitarioApi.kt` | Endpoints de contingencias. |
| `fitosanitario/FitosanitarioDtos.kt` | Respuestas y cuerpo de petición de contingencias. |
| `fitosanitario/FitosanitarioLocal.kt` | Tablas y consultas de Room: contingencias guardadas, con su estado de envío. |
| `fitosanitario/FitosanitarioModels.kt` | Gravedades, estados, tipo fijo "Otro", modelos de pantalla y conversiones. |
| `fitosanitario/FitosanitarioRepository.kt` | Registrar contingencias sin internet (Room y cola), reintentar y descartar. |
| `fitosanitario/FitosanitarioSyncHandler.kt` | Envía las contingencias pendientes; si el servidor rechaza, la conserva con el motivo y avisa. |
| `ventas/VentasApi.kt` | Endpoints de ventas, clientes y cosechas (`/ventas`, `/clientes`, `/lotes-produccion`). |
| `ventas/VentasDtos.kt` | Respuestas y cuerpo de crear venta (sin estado: lo calcula el servidor). |
| `ventas/VentasLocal.kt` | Tablas y consultas de Room: ventas por cultivo (con su estado de envío), clientes y cosechas para los selectores sin internet. |
| `ventas/VentasModels.kt` | Modelos de pantalla: venta, cosecha, cliente y datos del formulario. |
| `ventas/VentasRepository.kt` | Descargar ventas, clientes y cosechas; registrar ventas sin internet (Room y cola), reintentar y descartar. |
| `ventas/VentasSyncHandler.kt` | Envía las ventas pendientes; si el servidor rechaza, la conserva con el motivo y avisa. |
| `inicio/InicioModels.kt` | Cifras de Inicio (`ResumenInicio`) y las reglas de cada tarjeta (`ReglasInicio`). |
| `inicio/InicioRepository.kt` | Calcula el resumen con lo guardado en Room y descarga los módulos permitidos. |
| `notificaciones/NotificacionesApi.kt` | Endpoints de notificaciones (`/notificaciones`, `/conteo`, `/:id/leida`). |
| `notificaciones/NotificacionesDtos.kt` | Respuestas del backend (título, mensaje, leída, tipo, fecha) y conteo. |
| `notificaciones/NotificacionesLocal.kt` | Tablas y consultas de Room: notificaciones por usuario, las leídas sin enviar y el conteo del servidor. |
| `notificaciones/NotificacionesModels.kt` | Modelo de pantalla de una notificación. |
| `notificaciones/NotificacionesRepository.kt` | Descargar la lista y el conteo, número del menú (con y sin internet) y marcar como leída sin internet. |
| `notificaciones/NotificacionesSyncHandler.kt` | Avisa al servidor de las notificaciones leídas sin internet; un 404 se da por enviado. |
| `territorio/TerritorioApi.kt` | Lecturas de unidades, lotes, sublotes, cultivos y usuarios (nombres), y `POST /cultivos`. |
| `territorio/TerritorioDtos.kt` | Cuerpos de respuesta de esos endpoints y cuerpo de crear cultivo. |
| `territorio/TerritorioLocal.kt` | Tablas y consultas de Room: caché de Territorio para verlo sin internet; los cultivos llevan su estado de envío. |
| `territorio/TerritorioModels.kt` | Modelos que muestran las pantallas (resumen de unidad, lote, cultivo) armados desde el caché. |
| `territorio/TerritorioRepository.kt` | Descarga y reemplaza el caché (sin borrar los cultivos pendientes); registrar cultivos sin internet (Room y cola), reintentar y descartar. |
| `territorio/TerritorioSyncHandler.kt` | Envía los cultivos pendientes; si el servidor rechaza, lo conserva con el motivo y avisa; al confirmar, pasa a su id real lo hecho sobre él. |

### feature/ (pantallas)

| Pantalla | Qué es |
|---|---|
| `auth/login/` | Inicio de sesión. |
| `auth/register/` | Registro de Aprendiz. |
| `auth/verify/` | Código de verificación del correo. |
| `auth/recover/` | Solicitud de recuperación de contraseña (pide el correo). |
| `auth/recover/sent/` | Confirmación "Correo enviado". |
| `home/` | Lo común de Inicio: `HomeViewModel.kt`, `HomeUiState.kt` e `InicioFormat.kt` (formato de fecha y dinero). |
| `home/tecnico/` | `TecnicoHomeScreen.kt`: Inicio del Encargado técnico, cuatro tarjetas de resumen en cuadrícula 2x2. |
| `home/aprendiz/` | `AprendizHomeScreen.kt`: Inicio del Aprendiz, tres tarjetas compactas en una fila y el acceso "Consultar territorio". |
| `main/` | Estructura compartida del técnico y del Aprendiz: `MainScaffold.kt` (barra superior, aviso de sincronización, barra inferior y navegación), `MainViewModel.kt`, `MainUiState.kt` y `MainTab.kt` (cada pestaña según permisos). |
| `main/tecnico/` | `TecnicoMainScreen.kt`: la estructura compartida con el inicio y el rol del técnico. |
| `main/aprendiz/` | `AprendizMainScreen.kt`: la estructura compartida con el inicio y el rol del Aprendiz, en modo de solo lectura. |
| `actividades/` | Actividades de un cultivo: navegación (`ActividadesNavigation.kt`, permiso `actividades.ver`), formatos y tarjeta de actividad (`ActividadCard.kt`, con la marca de sincronización). |
| `actividades/lista/` | Sección Actividades del cultivo (`ActividadesSection.kt`) y su ViewModel. |
| `actividades/detalle/` | Detalle de solo consulta: datos, evidencias y motivo del rechazo de pendientes antiguos. |
| `fitosanitario/` | Contingencias de un cultivo: navegación (`FitosanitarioNavigation.kt`, permisos `fitosanitario.ver` y `crear`), formatos y tarjeta (`ContingenciaCard.kt`). |
| `fitosanitario/lista/` | Sección Contingencias del cultivo (`ContingenciasSection.kt`) y su ViewModel. |
| `fitosanitario/formulario/` | Formulario "Registrar contingencia" (funciona sin internet, con fotos). |
| `ventas/` | Ventas de un cultivo: navegación (`VentasNavigation.kt`, permisos `ventas.ver` y `crear`), formatos (`VentasFormat.kt`) y tarjeta (`VentaCard.kt`). |
| `ventas/lista/` | Sección "Ventas" del cultivo con el botón "+ Nueva venta". |
| `ventas/formulario/` | Ventana "Nueva venta" (funciona sin internet). |
| `fitosanitario/detalle/` | Detalle en modo consulta (solo para quien no registra, como en el diseño). |
| `territorio/` | Pestaña Territorio y cultivos: lista de unidades productivas (con caché sin conexión). Incluye `TerritorioNavigation.kt` (rutas, permiso `territorio.ver` y ventana de crear cultivo con `territorio.crear`), `TerritorioFormat.kt` (formatos de fecha, área, dinero y estado) y `CultivoCard.kt` (resumen de un cultivo). |
| `territorio/unidad/` | Detalle de una unidad: cultivos, lotes y sublotes. |
| `territorio/cultivo/formulario/` | Ventana "Agregar cultivo" de una unidad (funciona sin internet). |
| `territorio/cultivo/` | Detalle de un cultivo: tarjeta compacta y secciones Ventas / Actividades / Contingencias en la misma pantalla (`CropSectionLinks.kt`). |
| `notificaciones/` | Pestaña Notificaciones: pantalla (`NotificacionesScreen.kt`), su ViewModel y estado, y el color por tipo de aviso (`NotificacionesFormat.kt`). |

> Este mapa se actualiza cada vez que se agrega una pantalla o un componente.
