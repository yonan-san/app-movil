# Agrosoft móvil (Android)

App Android de Agrosoft (`com.agrosoft.app`, `minSdk` 24) basada en el backend NestJS y el frontend web React.

- Backend: `C:\Users\USUARIO\OneDrive\Desktop\backen web\Agrosoft_Backend`
- Web: `C:\Users\USUARIO\OneDrive\Desktop\agrosoft web\agrosoft-frontend`

Lo que sigue se obtuvo leyendo el código, sin ejecutar el backend ni la web. Si hay diferencias, manda el código. Los DTOs del backend son la fuente de los cuerpos que aquí no se detallan.

## Regla número 1 (obligatoria)

**Todas las pantallas deben quedar IGUALES al diseño de Figma Make: mismos textos, orden, campos, botones, colores, tamaños y estilos. No se inventa ni se agrega nada que no esté en el diseño; si algo no encaja con el backend, se pregunta antes de decidir. Todo elemento que se repite va como componente reutilizable en `core/ui/components/`, revisando antes si ya existe uno.**

## Reglas de la app (obligatorias)

- Todo el código en **Kotlin** con **Jetpack Compose** y arquitectura **MVVM**.
- Solo roles **Técnico** (`ENCARGADO_TECNICO`) y **Aprendiz** (`APRENDIZ`). En la interfaz de la móvil se muestran como **"Encargado técnico"** y **"Aprendiz"**. El Administrador usa solo la web: si inicia sesión en la móvil, **mostrar un mensaje y no dejarlo entrar** (no guardar el token; si `rol` es `ADMINISTRADOR` o `null`, no navegar). Aplicar la misma comprobación al restaurar una sesión, usando `GET /permisos/mios`, que devuelve `rol`.
- Los diseños salen de **Figma** (se pasa un enlace por pantalla).
- **URL del backend (2026-12-09):** por defecto la app usa el backend desplegado, `api.url` en `gradle.properties` (HTTPS, sin prefijo `/api`; se normaliza con una sola barra final). Debug y release la usan; el release siempre. Para probar contra el backend local, en `local.properties` (no se sube a Git): `api.use.local=true` + `api.host.device=<IP del equipo>` (el emulador usa `http://10.0.2.2:3000`); solo entonces el debug permite HTTP en claro hacia esos hosts. `main.ts` usa `PORT` o 3000.

## Regla de diseño (obligatoria)

- **Antes de dar una pantalla por terminada, compararla contra el código de Figma Make** (`src/agrosoft/MobileFieldClient.tsx`, rol Encargado técnico): textos, orden, campos, botones, colores, tamaños y estilos. Se entrega la lista de diferencias que queden. Lo que no está en el diseño no se añade; si el backend no encaja, se pregunta antes de decidir.

## Reglas de estructura (obligatorias)

- `feature/auth/login/` contiene `LoginScreen.kt`, `LoginViewModel.kt` y `LoginUiState.kt`.
- `feature/auth/register/` contiene `RegisterScreen.kt`, `RegisterViewModel.kt` y `RegisterUiState.kt`.
- `feature/auth/recover/` contiene `RecoverScreen.kt`, `RecoverViewModel.kt` y `RecoverUiState.kt`.
- Cada paso de un flujo va en su propia carpeta con el mismo patrón: `feature/auth/recover/sent/` ("Correo enviado") y `feature/auth/verify/` (código de verificación).
- **Nunca** mezclar dos pantallas en un mismo archivo.
- Cada módulo nuevo va en su propia carpeta dentro de `feature/` con el mismo patrón.
- Lo compartido va en `core/` y la conexión con el backend en `data/<modulo>/`.
- Los elementos de interfaz que se repiten van en `core/ui/components/`, cada uno en su propio archivo: por ejemplo `AgrosoftTextField.kt`, `AgrosoftPasswordField.kt`, `AgrosoftButton.kt`, `AgrosoftLogo.kt`, `AgrosoftTopBar.kt`, `ErrorMessage.kt`, `LoadingIndicator.kt`.
- Las pantallas (`LoginScreen`, `RecoverScreen`, etc.) **solo combinan** esos componentes; no definen sus propios campos o botones.
- Antes de crear un componente nuevo, revisar si ya existe uno que sirva.
- Colores, tipografías y tamaños salen **siempre** del tema en `core/ui/theme/`, nunca escritos a mano.

## Decisiones del proyecto

- **Sesión:** no hay refresh token. Al vencer el JWT se pide iniciar sesión de nuevo, **sin borrar los datos pendientes de sincronizar**.
- **Permisos:** se cargan con `GET /permisos/mios` al iniciar sesión y se guardan en **Room**. Las pantallas y los botones dependen de ellos.
- **Recuperar contraseña:** la app solo solicita el correo (`POST /auth/forgot-password`). El cambio se hace en la web, desde el enlace. La app no usa `/auth/reset-password` ni necesita deep link.
- **Registro:** solo para **Aprendiz**. `feature/auth/register/` no tiene selector de rol y siempre envía `rol = APRENDIZ` (`REGISTER_ROLE` en `data/auth/AuthRepository.kt`). El Encargado técnico **no se registra**: el administrador le crea la cuenta (web) y entra con esas credenciales.
- **Flujo de verificación (replica la web, `pages/Login.tsx` y `VerifyEmailForm.tsx`):**
  1. Registro → `POST /auth/register` (201, sin token; la cuenta queda `pendiente`) → pantalla del código (`verify`).
  2. Código de 6 caracteres → `POST /auth/verificar-correo` → **vuelve al Login** con el aviso verde "Correo verificado. Ya puedes iniciar sesión con tu cuenta." **No entra directo**: el backend no devuelve token al verificar.
  3. "Reenviar correo" → `POST /auth/reenviar-codigo`: vacía el código, reinicia la cuenta regresiva de 10 min y avisa; los errores (429 a los 60 s) muestran el mensaje del servidor.
  4. Cuenta regresiva real de 10 min (decisión del plan); el botón se deshabilita al vencer.
  5. Login sin verificar (401 "Debes verificar tu correo…"): **a diferencia de la web** (que muestra "Correo o contraseña incorrectos"), la móvil lleva a la pantalla del código y pide un código nuevo. Se reconoce por el texto del mensaje (`UNVERIFIED_MARKER`); si el backend lo cambia, hay que actualizarlo (hay prueba unitaria).
  6. Registro con 503 (el correo no salió): la cuenta quedó creada; se abre la verificación pidiendo un código nuevo.
- **Foto de perfil en el registro (2026-12-07):** opcional. El círculo abre el Photo Picker (sin permiso); la foto se comprime (`PhotoCompressor`, con `upright = true`) y viaja como `fotoPerfil` (data URL, máx. 1.400.000 caracteres) en `POST /auth/register`; no hay endpoint aparte. Con foto, el texto pasa a "Cambiar o eliminar foto" (tocarlo la quita; tocar el círculo la cambia), como la web. Si el servidor rechaza la foto (413, o 400 que menciona `fotoPerfil`) se registra sin ella y la pantalla del código lo avisa.
- **Errores del registro:** 409 → "Este correo ya está registrado…" (o "Esa identificación…" si el mensaje la menciona). La identificación es única en la base, pero `verificacion-correo.service.ts` no lo comprueba: un duplicado probablemente llega como 500 ("servidor no disponible"). Sin verificar con una llamada real.
- **Autenticación conectada** (`data/auth/`, `data/permisos/`, `core/network/`, `core/session/`, `core/di/`):
  - Retrofit + OkHttp (tiempos de espera cortos: conexión 5 s, lectura y escritura 10 s) + kotlinx.serialization; URL base por `BuildConfig.API_BASE_URL` (`http://10.0.2.2:3000/` en debug).
  - Login: `email.trim().lowercase()`. Con el token se llama a `GET /permisos/mios` **antes de guardarlo**; si `rol` es `ADMINISTRADOR` o `null` no se guarda nada y se muestra "El administrador usa la plataforma web". Un 403 en `/permisos/mios` o un 401 "inactiva" muestra "Tu cuenta está desactivada. Comunícate con el administrador".
  - Token cifrado con Android Keystore (AES-GCM) en DataStore; usuario en DataStore; permisos en Room (`permisos`).
  - Sesión vigente (lee `exp` del JWT, 24 h) abre directo en el inicio **sin internet**. Token vencido → Login con "Tu sesión venció" y se borra solo la sesión. Cerrar sesión borra token y permisos; los datos pendientes de sincronizar (aún no existen) nunca se tocan.
  - Revalidación (`GET /permisos/mios`) al abrir la app, al volver al primer plano y al recuperar red: 403 → cierra por desactivación; rol Administrador → cierra; 401 → vencida; sin red → no hace nada.
  - Inicio por rol: `feature/home/tecnico/` y `feature/home/aprendiz/` (provisionales: nombre, rol y "Cerrar sesión").
  - Errores: sin conexión, servidor no disponible (tiempo de espera o 5xx), mensaje del servidor en 4xx. El registro de errores técnicos va al Logcat con la etiqueta `Agrosoft`.
- **Android 17 (debug):** con `targetSdk` 37, hablar con `10.0.2.2` exige el permiso `ACCESS_LOCAL_NETWORK` (en `app/src/debug/AndroidManifest.xml`); `MainActivity` lo pide al abrir solo en debug. Sin él, las llamadas fallan con `SocketTimeoutException` y la app muestra "El servidor no está disponible".
- **Recuperar contraseña (interfaz):** `feature/auth/recover/` pide el correo y `feature/auth/recover/sent/` confirma. El diseño no tiene pantalla de contraseña nueva, de acuerdo con la decisión anterior.

## Decisiones: Encargado técnico y offline (aprobadas)

- **Diseño de referencia:** Figma Make `DZZsf0U1NpSciuwlvSFCh1` (archivo `src/agrosoft/MobileFieldClient.tsx`). Las herramientas de capturas de Figma no sirven con Make: el código se lee con `get_design_context` (nodo `0:1`) y los recursos `file://figma/make/source/...`.
- **Navegación del técnico (según Figma):** barra superior verde (AGROSOFT, "nombre · Encargado técnico", botón cerrar sesión), aviso ámbar de sincronización y barra inferior de **3 pestañas**: Inicio, Territorio, Notificaciones. Ventas, actividades y contingencias se abren **dentro del cultivo** (Territorio → unidad → cultivo), no como pestañas. Cada pestaña sale de un permiso (`MainTab`); una pestaña sin permiso ni se muestra ni se registra en la navegación.
- **Pendientes por usuario:** la cola (`outbox`) guarda `userId`. Nadie ve ni envía los pendientes de otra cuenta; cerrar sesión o vencer el token **no los borra**.
- **Territorio:** ver sin internet. **Decisión del 2026-12-03 (reemplaza la de "solo con internet"): lo que el técnico registra en Territorio también funciona sin internet** (Room + `outbox`, aparece de inmediato como "Pendiente de sincronizar"). El diseño del técnico solo trae **"Agregar cultivo"**: unidad, lote y sublote no tienen formulario ni edición (no se inventan hasta tener diseño). Finalizar o reabrir un cultivo sigue sin diseño.
- **Trabajo de campo sin internet:** registrar observaciones/contingencias y ventas (cola de pendientes). **Actividades es solo de consulta** (ver "Actividades (solo consulta)").
- **Ventas sin internet:** se registran y quedan pendientes; **no hay factura ni QR hasta sincronizar**.
- **Regla de ventas (obligatoria):** el Encargado técnico puede **crear y ver** ventas, pero **no editarlas ni eliminarlas**: eso solo lo hace el Administrador desde la web. En la app **no hay botones de editar, anular ni eliminar** ventas (ni sus detalles, facturas o pagos ya registrados). Registrar un pago nuevo sobre una venta es una operación aparte (ver hallazgo 5 sobre el permiso que exige el backend).
- **Fuera de la primera versión:** Reportes y Sensores.
- **Orden de construcción:** 0 base offline y navegación (hecho) → Territorio (solo lectura) → Actividades y evidencias → Fitosanitario → Inventario → Producción → Wiki → Ventas → Notificaciones → Perfil.

### Territorio (hecho, solo lectura)

- **Alcance:** unidades productivas, lotes, sublotes y cultivos. Sin crear, editar, finalizar ni reabrir (siguiente versión, solo con internet).
- **Datos:** `GET /unidades-productivas`, `/lotes`, `/sublotes`, `/cultivos` y `/usuarios` (solo para nombres de responsables y encargados). Room es la fuente de verdad (`territorio_*`, DB v3); cada carga **reemplaza todo** el caché en una transacción y, si cualquier llamada falla, no se toca. Sin conexión ni siquiera se intenta la llamada. El caché se borra al cerrar sesión por decisión del usuario, no al vencer el token.
- **Particularidades del backend:** `areaHa`/`areaM2` de lotes y sublotes llegan como **texto** (`"1.2270"`); las unidades, lotes y sublotes usan snake_case y los cultivos camelCase. Estados de cultivo de la web: `activo`, `en_desarrollo`, `finalizado`, `cancelado` (cuentan como activos `activo` y `en_desarrollo`); de unidad: `activa`, `inactiva`, `en_seguimiento`, `en_riesgo`. El área de una unidad se calcula sumando sus lotes.
- **Reutilizable por otros roles:** `territorioGraph(...)` registra las pantallas solo si hay `territorio.ver`, sin mirar el rol. El Aprendiz solo tendrá que llamarla en su navegación.
- **Detalle del cultivo (como el diseño):** botón con borde "Volver a Cultivos", tarjeta compacta (ícono de planta, nombre, "Unidad · Lote · Sublote", chip de estado, Encargado y Fecha de siembra) y tres tarjetas seleccionables **Ventas / Actividades / Contingencias**; el contenido de la elegida va debajo, **en la misma pantalla** (`CultivoScreen`, `CropSectionLinks`). Cada sección sale de su permiso (`ventas.ver`, `actividades.ver`, `fitosanitario.ver`); empieza en la primera disponible. **Ventas** muestra su encabezado (título y "Registros asociados a {cultivo}." a la izquierda, botón "+ Nueva venta" a la derecha, solo con `ventas.crear`) y "Aún no hay ventas registradas" hasta que exista el módulo. El botón abre la ventana "Nueva venta" (ver "Ventas (hecho, sin internet)"). Las tres tarjetas de sección van **en fila** (grid de 3 columnas en el diseño), no una debajo de otra.
- **Detalle de unidad:** tarjeta de la unidad, dos tarjetas de métrica, pestañas Cultivos | Mapa. La pestaña **Mapa** del diseño (polígonos de lotes y sublotes y sensores) está pendiente: mientras tanto muestra los lotes y sublotes de la unidad. Cada cultivo lleva el marcador de imagen del diseño (el backend no tiene foto del cultivo).
- **Aviso de sincronización:** siempre visible, solo "N registro(s) pendiente(s) de sincronizar" (también con 0), como el diseño. No hay "Sin conexión ·" ni "Última actualización" para el técnico.
- **Pendiente:** actualizar con "tirar para refrescar".
- **Datos de prueba** en la base local del backend: ver `docs/datos-de-prueba-territorio.md`.
- **Arranque sin conexión (corregido):** al abrir la app se leen en paralelo la sesión guardada y la base de datos (Room se abre de antemano y los permisos quedan en memoria con `PermisosStore.current`), así que la estructura del técnico se dibuja completa (nombre, pestañas y aviso de pendientes) en el primer cuadro. La revalidación con el servidor corre en segundo plano y **solo si `ConnectivityMonitor.isOnline()`** (`AppContainer.revalidateIfOnline`). La medición en el emulador depende de su lentitud general: una app del sistema como Ajustes tarda ~5 s en abrir; la debug sin precompilar, ~14 s, y con el código precompilado (`cmd package compile -m speed -f`), ~6-7 s. Un perfil de arranque (baseline profile) en la versión release es el siguiente paso si hace falta bajar más.

### Agregar cultivo (hecho, sin internet)

- **Diseño (`TechnicalCropCreateForm`):** ventana modal "Agregar cultivo" (subtítulo "Registra un cultivo nuevo en {unidad}."), campos Nombre, Categoría, Ubicación, Fecha de siembra, Encargado y Costo total (todos obligatorios), botones "Cancelar" y "Guardar cultivo". Se abre con el botón "Agregar cultivo" a la derecha del título "Cultivos" del detalle de la unidad; solo con `territorio.crear`.
- **Decisión del usuario:** en Figma Ubicación ("Lote y sublote") y Encargado son texto libre, pero el backend necesita ids: en la app son **selectores** (lotes y sublotes de la unidad; usuarios). Encargado empieza siendo el responsable de la unidad. Fecha de siembra empieza en hoy (en el diseño es una fecha fija de ejemplo). Costo se escribe como `412.500,00`.
- **Valores hacia el backend:** `nombreCultivo`, `tipoCultivo` (= Categoría), `loteId`, `subloteId`, `encargadoId`, `fechaSiembra` (`yyyy-MM-dd`), `costoTotal`, `estado = activo`.
- **Sin internet:** `territorio_cultivos` (DB v6) guarda `syncState`/`syncError`/`ownerId`; id local negativo; `outbox` módulo `territorio`, operación `CREATE_CULTIVO`. La descarga de Territorio **no borra** los cultivos pendientes y cada cuenta ve solo los suyos. Al confirmar, el cultivo local se reemplaza por el del servidor y las actividades y contingencias hechas sobre él (y sus envíos en cola) pasan al id real. Sin idempotencia: antes de reenviar se busca si el servidor ya lo tiene. Rechazo: queda "Rechazada" con el motivo y se avisa.
- **Pendiente:** reintentar/descartar un cultivo rechazado desde la interfaz (el repositorio ya lo tiene: `retryCultivo`, `discardCultivo`); irá en la pantalla global "Pendientes".

### Ventas (hecho, sin internet)

- **Alcance:** la sección Ventas del cultivo (lista y botón "+ Nueva venta") y la ventana "Nueva venta". Sin editar, anular ni eliminar. Permisos: sección `ventas.ver`, botón y ventana `ventas.crear`.
- **Diseño (`TechnicalCropSaleForm`):** ventana modal con subtítulo "Completa los datos comerciales.", tarjeta "CONTEXTO DEL CULTIVO" (Unidad, Cultivo, Lote, Sublote) y campos Producto, Cantidad (kg), Precio por kg, Cliente y Estado; botones "Cancelar" y "Guardar venta".
- **Decisiones del usuario (2026-12-03):** Producto es un selector de las **cosechas** del cultivo (`GET /lotes-produccion`, solo con stock; etiqueta "Cultivo · Calidad", con la fecha si dos se repiten); Cliente es un selector de `GET /clientes`. **El campo Estado se muestra deshabilitado y fijo en "Pendiente de pago"**, como en la web (`NewSale.tsx`): no se envía, el servidor calcula el estado y toda venta nace "Pendiente de pago"; los pagos se registran aparte (la web no registra pago al elegir "Pagada" y `CrearVentaDto` no acepta estado). Los campos del formulario **no llevan ícono**, porque Figma no los tiene.
- **Sin internet:** `ventas`, `ventas_clientes` y `ventas_cosechas` (DB v7) guardan lo descargado, así que los selectores funcionan sin conexión (se actualizan al abrir la sección y al volver la red). La venta se guarda con id local negativo y `syncState`, y se envía por la cola (`outbox`, módulo `ventas`, `CREATE_VENTA`). Sin idempotencia: antes de reenviar se busca en el servidor una venta con el mismo cliente y fecha. Rechazo (por ejemplo, stock insuficiente): queda "Rechazada" con el motivo, se avisa y la tarjeta permite reintentar o descartar. **No hay factura ni QR hasta sincronizar.**
- **Particularidades:** una venta del backend puede traer cosechas de varios cultivos: se guarda una fila por cultivo (cantidad y total de sus líneas). La hora se muestra en la zona del teléfono (el servidor la guarda en UTC). Una venta del servidor sin líneas con cultivo se guarda igual en una fila `SIN_CULTIVO`. La app no valida el stock (puede estar desactualizado): lo valida el servidor.

### Actividades (solo consulta)

- **Regla (obligatoria, 2026-12-03): en la móvil Actividades es SOLO de consulta.** El técnico ve las actividades registradas desde la web, pero **no registra, edita, completa ni agrega evidencias desde la app**, aunque tenga `actividades.crear` o `actividades.editar`. **No agregar** botones de "Registrar actividad", "Editar", "Completar" ni "Agregar evidencia", ni rutas de formulario. En el diseño del técnico solo existe "Ver actividades" (el formulario `ActivityForm` es del flujo del Administrador).
- **Alcance:** lista y detalle dentro del cultivo (Territorio → unidad → cultivo → tarjeta Actividades). Rutas solo con `actividades.ver` (`ActividadesRoutes.DETAIL`, único destino de `actividadesGraph`).
- **Sin internet:** la lista y el detalle se leen de Room (`actividades`, `actividad_evidencias`, `actividades_meta`) con lo de la última descarga; sin conexión no se intenta la llamada y no se muestra error. Se actualiza al abrir la sección y al volver la red.
- **Código eliminado (2026-12-03):** formulario, evidencias y las escrituras del repositorio (crear, editar, completar, agregar evidencia). Se quedan `ActividadesSyncHandler` y `EvidenceFiles` (lo usa Fitosanitario): el manejador solo envía lo que quedó pendiente de versiones anteriores y se puede borrar cuando no queden pendientes.
- **Datos de prueba:** ver `docs/datos-de-prueba-actividades.md`.
- **Hallazgo 6 del backend:** `POST /actividades` con un `usuarioId` inexistente en `responsables` responde 500 pero deja la actividad creada (sin transacción). Ya no aplica a la app, que no crea actividades.

### Notificaciones (hecho, sin internet)

- **Diseño (`TechnicalNotificationsScreen`):** título "Notificaciones", subtítulo "Avisos recientes de cultivos, actividades y operaciones.", y tarjetas con ícono de campana tintado en cuadro redondeado, título, mensaje, fecha y un punto verde "Sin leer". Los tres avisos de Figma (actividad pendiente, contingencia de gravedad alta, venta pendiente de pago) son solo datos de ejemplo. Sin "marcar todas", eliminar ni filtros. El técnico no lleva aviso de lista sin conexión.
- **Datos reales (`GET /notificaciones?limite=50`):** título, mensaje y fecha tal como los manda el backend. Sin permiso de módulo (solo token). Room (`notificaciones`, `notificaciones_meta` con la hora de la última descarga, DB v9) guarda lo de la última descarga por usuario; sin conexión no se intenta la llamada.
- **Punto verde y número del menú:** el punto sale de `leida = false`. El número de la pestaña sale de `GET /notificaciones/conteo` con internet (menos las leídas sin avisar) y de las no leídas guardadas en Room sin internet. Se actualiza al abrir la app, al volver al primer plano, al recuperar la red y al abrir la pestaña.
- **Tocar un aviso:** lo marca como leído y no navega (igual que la web). Sin internet queda leído en el teléfono y se avisa por la cola (`outbox`, módulo `notificaciones`, `MARK_READ`, `PATCH /notificaciones/:id/leida`); un 404 se da por enviado. Una descarga nueva no la vuelve a dejar "sin leer".
- **Color por tipo (`noticeTone`):** ámbar para `actividad_*`; rojo para `contingencia_fitosanitaria` y `alerta_sensor`; verde para todo lo demás. Los tipos del backend: `actividad_asignada`, `actividad_proxima`, `actividad_vencida`, `contingencia_fitosanitaria`, `alerta_sensor`, `tratamiento_pendiente`, `tratamiento_aprobado`, `tratamiento_rechazado`, `stock_bajo`, `reserva_vencida`, `factura_por_vencer`, `factura_vencida`, `cosecha_proxima`, `riego_pendiente`.
- **Vacío del diseño:** Figma no tiene estado vacío para esta pantalla; se usa "Aún no tienes notificaciones".

### Fitosanitario / contingencias (hecho, sin internet)

- **Alcance (según Figma):** la sección "Contingencias" **dentro del cultivo** (Territorio → unidad → cultivo → tarjeta Contingencias). No hay pestaña propia, ni tratamientos, ni aprobaciones, ni pantalla de contingencias fuera del cultivo para el técnico.
- **Formulario del técnico (tal cual el diseño):** contexto del cultivo (Unidad, Cultivo, Lote, Sublote), "EPA relacionada" (**texto libre**), Gravedad (Alta, Media, Baja), Estado (Abierta, Resuelta), Descripción y Evidencias; botones "Cancelar" y "Guardar contingencia". Sin campo de fecha: se usa el día de hoy. Fotos: hasta 5 (diseño del 2026-12-07; el backend admite 6), cámara o galería.
- **Evidencias y permisos (2026-12-07):** botones grandes grises "Tomar foto" y "Elegir de la galería" (deshabilitados al llegar al máximo), cuadrícula de 3 con "x" y contador "N/5 evidencias" (solo con fotos). Antes de la cámara y la galería sale una hoja inferior ("Permitir" / "Ahora no"). La cámara usa el permiso `CAMERA`; si se niega, caja ámbar con "Cómo activarlo" (abre los ajustes de la app). **Decisión del usuario:** la galería usa el selector de fotos de Android, sin permiso, así que **no tiene caja de permiso negado**; su hoja sale solo hasta que se acepta (`GalleryConsentStore`). Este cambio no está en el archivo de Figma Make: manda esta descripción.
- **Valores hacia el backend:** Gravedad `alta|media|baja`; Estado Abierta = `activa`, Resuelta = `resuelta`. Lo que el backend tiene y el diseño no (`critica`, `en_seguimiento`, `cerrada`) solo se muestra ("En seguimiento" se ve como "Abierta").
- **Vacío del diseño (decisión del usuario): el backend exige `tipo` y el diseño no lo tiene.** Se envía siempre **"Otro"** (genérico de la web, cuyas opciones son Plaga, Enfermedad, Nutricional, Clima, Infraestructura y Otro; el backend acepta cualquier texto). `nombre` = el texto de la EPA y `epaId` no se envía. Si el equipo decide otra cosa, cambiar `TIPO_CONTINGENCIA` en `data/fitosanitario/FitosanitarioModels.kt`.
- **Sin detalle para el técnico:** en el diseño sus tarjetas no se abren; el detalle (modo consulta) solo existe para quien tiene `fitosanitario.ver` sin `crear` (Aprendiz). No hay botones de editar ni de cambiar el estado.
- **Sin internet:** registrar queda en Room (`contingencias`, DB v5) como pendiente y se envía por la cola; la tarjeta muestra "Pendiente de sincronizar". Si el servidor rechaza, queda "Rechazada" con el motivo, se avisa, y en la tarjeta se puede **reintentar o descartar** (único añadido al diseño, necesario porque no hay detalle). Sin idempotencia en el backend: antes de reenviar se busca si ya existe.
- **Particularidades del backend:** `GET /contingencias` no trae las fotos (solo `totalEvidencias`); `GET /contingencias/:id` sí. La lista no filtra por cultivo (se filtra en el cliente).
- **Datos de prueba:** ver `docs/datos-de-prueba-fitosanitario.md`.

### Inicio del Encargado técnico (hecho, sin internet)

- **Diseño (`HomeScreen`, rol técnico):** fecha ("Viernes, 23 de octubre", gris 13 sp), saludo "Hola, {nombre}" (solo el nombre de pila, `#166534`, 23 sp), "Resumen del día" y cuadrícula **2x2** de `AgrosoftSummaryCard` (ícono, número en Outfit 23 del mismo color, etiqueta y detalle). Son **solo informativas: no se tocan**. El técnico no lleva "Accesos rápidos".
- **Reglas de cada tarjeta (acordadas el 2026-12-03; el diseño tiene cifras fijas y el backend no tiene endpoint de resumen, así que se calculan con Room en `data/inicio/`, `ReglasInicio`):**
  - **Territorio** (ícono y número verdes): unidades con estado `activa`; detalle fijo "unidades activas".
  - **Ventas** (verde): **todas las del sistema** (de cualquier mes, creadas en la web o en la app), sin las anuladas; una venta con cosechas de varios cultivos cuenta una vez. También cuentan las ventas **sin cultivo** (se guardan con `cultivoId = 0`, `VentasRepository.SIN_CULTIVO`: no salen en ningún cultivo). Detalle: suma de sus totales, "$438.000". (Cambio del 2026-12-04: antes solo las del mes en curso; el dashboard de la web es mock y no sirve de referencia.)
  - **Actividades** (azul `#2563eb`): número = todas las actividades guardadas; detalle = "N pendientes" (estado `pendiente` o `en_progreso`).
  - **Contingencias** (rojo): abiertas (`activa` o `en_seguimiento`) de **cualquier gravedad**; detalle fijo "Prioridad alta", tal como el diseño (cambio del 2026-12-04: antes solo las de gravedad `alta` o `critica`).
- **Permisos:** cada tarjeta sale de su `.ver` (`territorio`, `ventas`, `actividades`, `fitosanitario`); sin permiso **no se muestra** (no sale en cero). Una sola tarjeta ocupa media fila.
- **Sin aviso de fallo de descarga (decisión del 2026-12-04):** si una descarga falla, la tarjeta conserva la cifra guardada; el diseño del técnico no trae ese aviso y no se agrega.
- **Datos:** se leen de Room (también lo pendiente del usuario); con internet, `InicioRepository.refresh()` descarga los módulos permitidos al abrir Inicio y al recuperar la red. Sin datos aún, las cifras son 0.
- **Fecha:** la real del teléfono, en español, día de la semana con mayúscula, día y mes, sin año (el ejemplo de Figma "Miércoles, 23 de octubre" es un valor de muestra).

### Base offline (`core/`)

- `core/database/AppDatabase.kt`: Room único (v2: `permisos` y `outbox`). Cada cambio de esquema lleva su `Migration`.
- `core/sync/`: `OutboxEntity`/`OutboxDao` (cola), `OutboxRepository.enqueue(...)` (los módulos guardan aquí lo que hacen sin red), `SyncHandler` (un manejador por módulo, se registra en `AppContainer.syncHandlers`), `SyncEngine` (envía en orden; sin red o 5xx se detiene; un 4xx queda en `ERROR`; 401 detiene y pide iniciar sesión conservando todo), `SyncWorker` + `WorkManagerSyncScheduler` (trabajo único `outbox-sync`, exige red, reintento exponencial).
- Se pide sincronizar al guardar un pendiente, al abrir o restaurar sesión y al recuperar la red.
- `core/network/ConnectivityMonitor.kt`: estado de la conexión como `Flow`.
- `core/permissions/UserPermissions.kt`: claves (`Permiso`) y comprobación `can(...)`; sin permisos cargados no se concede ninguno. `PermisosStore.observe()` emite los cambios. Con `readOnly = true` (Aprendiz, `AppRole.readOnly`) solo cuentan las claves `.ver` y se oculta `ventas.ver`: el modo de solo lectura gana a los permisos del servidor.
- Componentes: `AgrosoftTopBar`, `AgrosoftSyncBar` (solo se ve sin conexión o con pendientes), `AgrosoftBottomBar`.
- **Riesgos conocidos del backend:** no hay clave de idempotencia ni parámetro `since`; un POST reintentado puede duplicar el registro (cada manejador debe comprobar antes de reintentar) y la actualización de datos es por carga completa. Los IDs los asigna el servidor: lo creado sin red usa un id local negativo hasta sincronizar.
- Pendiente: pantalla "Pendientes" (ver, reintentar con `retryFailed()` y descartar). El logo del SENA ya está en la barra superior (`res/drawable-nodpi/logo_sena.png`, sacado de Figma Make).

## Aprendiz (solo lectura, en construcción)

- **Regla (2026-12-04):** el Aprendiz **solo consulta**. No crea, edita ni elimina nada, **aunque el administrador le dé esos permisos en la web**. Se decide por rol (`AppRole.APRENDIZ.readOnly`), no por permiso: `UserPermissions(keys, readOnly = true)` solo concede claves `.ver` y oculta `ventas.ver` (el diseño del Aprendiz no tiene Ventas). Todo el código que ya pregunta `can(...)` queda cubierto sin tocarlo; el contenedor (`AppContainer.currentPermissions`) y `MainViewModel` aplican la misma regla.
- **Reutilización:** las pantallas del técnico se reutilizan, no se copian. `feature/main/MainScaffold.kt` es la estructura compartida (barra superior, aviso de sincronización, barra inferior de las mismas 3 pestañas y navegación); `feature/main/tecnico/` y `feature/main/aprendiz/` solo la envuelven con su inicio y su rol.
- **Diseño (`MobileFieldClient.tsx`, rol Aprendiz):** Territorio y cultivos solo lectura con aviso "Última actualización"; el cultivo solo trae las secciones Actividades y Contingencias (empieza en Actividades) y las tarjetas de contingencia abren su detalle; notificaciones con el mismo aviso. Inicio: 3 tarjetas en una fila (Territorios, Actividades, Contingencias) y "Accesos rápidos" con solo "Consultar territorio". Aviso de sincronización en **naranja**.
- **Inicio del Aprendiz (hecho):** `feature/home/aprendiz/AprendizHomeScreen.kt` reutiliza `HomeViewModel` y las reglas del técnico (`ReglasInicio`). Fecha y saludo (`AgrosoftHomeHeader`), "Resumen del día" (`AgrosoftHomeSectionTitle`) y **3 tarjetas en una fila** (`AgrosoftSummaryCard(compact = true)`: esquinas de 12, sin sombra, padding 12/9, separación de 8): **"Territorios"** (unidades `activa`, detalle "N activos", texto de Figma), **Actividades** ("N pendientes") y **Contingencias** (abiertas de cualquier gravedad, "Prioridad alta"). Sin Ventas. Luego "Accesos rápidos" con un solo `AgrosoftShortcutCard`, "Consultar territorio", que abre la pestaña Territorio (solo con `territorio.ver`). `HomeViewModel`, `HomeUiState` e `InicioFormat` viven ahora en `feature/home/`.
- **Solo lectura en Territorio, Cultivo y Contingencias (hecho):** se reutilizan las pantallas del técnico, sin copiarlas. Con `permissions.readOnly`: no se registra la ventana "Agregar cultivo" ni aparece su botón; el cultivo ofrece solo Actividades y Contingencias (sin Ventas ni "+ Nueva venta"; empieza en Actividades) y sus tarjetas de contingencia abren el detalle; sin "Registrar contingencia", "Reintentar" ni "Descartar" (`CropSectionLinks.from(...)` decide todo, `CropSectionLinks.readOnly`). Vacíos del diseño del Aprendiz: lista de unidades y de cultivos "Aún no hay registros" (`list_empty_default`). Las pruebas `AprendizTest` comprueban, con todos los permisos de escritura concedidos, que no queda ninguna acción de crear/editar/eliminar.
- **Aviso de sincronización naranja y "Última actualización" (hecho):** `AgrosoftSyncBar(tone = SyncBarTone.Orange)` (`#fff7ed` / borde `#fed7aa` / texto `#9a3412`) es un parámetro del componente existente; el técnico usa `Amber`. `AgrosoftLastUpdatedNotice(millis)` (restilado a Figma: alto 40, radio 10, fondo `#f8faf9`, borde `#d9e2dc`, 10,5 sp) muestra "Última actualización: dd/MM/yyyy HH:mm" con la **hora real de la última descarga guardada en Room**: bajo el título de Territorio, bajo "Cultivos" de la unidad, y en las secciones Actividades y Contingencias del cultivo y en Notificaciones. Solo la lleva el Aprendiz (solo lectura). Sin descarga previa no se muestra. Territorio, Actividades y Contingencias ya guardaban esa hora (`*_meta.updatedAt`); a Notificaciones se le agregó (`notificaciones_meta.updatedAt`, DB v9, `MIGRATION_8_9`).
- **Decisión (2026-12-04):** el Aprendiz sí puede marcar sus notificaciones como leídas (igual que la web); no es un dato del negocio.
- **Estados vacíos (2026-12-04):** `EmptyListState` de Figma = tarjeta (radio 16, sombra, padding 18, **alto mínimo 130**, texto gris de 12 sp centrado). `AgrosoftEmptyState` la dibuja por defecto y se usa en todas las listas (técnico y Aprendiz); con `card = false` queda solo el texto, para los avisos "no encontrado" y las evidencias vacías del detalle. Textos: Territorio "Aún no hay registros"; cultivos de la unidad "Aún no hay registros" (Aprendiz) o "Aún no hay cultivos en esta unidad" (técnico); Actividades, Contingencias y Ventas conservan los suyos. **Cultivos de la unidad vacíos (técnico):** `AgrosoftEmptyState(icon, actionText, onAction)` es la variante de Figma `EmptyCropsState` (210 de alto, padding 22, ícono de planta de 34 en verde, texto en negrita de 14 sp `#166534` con margen 10/14 y botón "Agregar cultivo"). El botón sigue la misma regla del botón del encabezado: solo existe si `onAddCrop` no es nulo (`territorio.crear` y no `readOnly`); sin él se ve el ícono y el texto. El Aprendiz ve la tarjeta simple "Aún no hay registros" sin botón.

## Notas Android

- El permiso `INTERNET` está en el manifest principal.
- HTTP en claro: permitido **solo en debug y solo hacia `10.0.2.2`** (`app/src/debug/AndroidManifest.xml` y `app/src/debug/res/xml/network_security_config.xml`). No usar `usesCleartextTraffic="true"`.
- Hay navegación (`core/navigation/AppNavHost.kt`), red (Retrofit), Room y sesión cifrada. Sin Hilt: las dependencias salen de `core/di/AppContainer.kt`.
- En un teléfono físico `10.0.2.2` no funciona.

---

## 1. Autenticación

No hay prefijo global (`/api`). Todo `/auth/*` es público. Enviar y recibir JSON.

`ValidationPipe` usa `whitelist` y `forbidNonWhitelisted`: **un campo no declarado produce 400**. No enviar `null` ni cadenas vacías en campos opcionales; omitirlos.

Errores: `{ "statusCode": 400, "message": "texto" | ["texto", ...], "error": "..." }`. `message` puede ser cadena o arreglo.

### `POST /auth/login` → 201

```json
{ "email": "ana@correo.com", "password": "..." }
```

```json
{
  "token": "<jwt>",
  "usuario": {
    "id": 5, "nombre": "Ana", "apellido": "Pérez", "correo": "ana@correo.com",
    "telefono": null, "identificacion": "123456", "estado": "activo",
    "rol": "APRENDIZ", "rolLabel": "Aprendiz",
    "fotoPerfil": null, "passwordActualizadoAt": null
  }
}
```

- El campo es `email` (en registro y verificación es `correo`).
- El login no normaliza el correo: enviar con `trim().lowercase()`, como la web.
- 401: `Credenciales inválidas`, cuenta `pendiente` (falta verificar el correo) o cuenta inactiva. Mostrar el `message` del servidor (la web muestra "correo o contraseña incorrectos" para cualquier 401).

### `POST /auth/register` → 201

| Campo | Regla |
|---|---|
| `nombre`, `apellido`, `identificacion` | string, obligatorios |
| `correo` | email, obligatorio |
| `password` | mínimo 8 (la web exige además una mayúscula y un número) |
| `rol` | opcional: `APRENDIZ` (por defecto) o `ENCARGADO_TECNICO` |
| `programaFormacion` | `ADSO` o `AGRICULTORES`; obligatorio para Aprendiz |
| `idFicha` | entero; obligatorio para Aprendiz |
| `telefono` | opcional |
| `fotoPerfil` | opcional; data URL jpeg/png/webp, máx. 1.400.000 caracteres |

Respuesta: `{ "mensaje": "Te enviamos un código de 6 caracteres...", "correo": "ana@correo.com" }` (sin token).

- 409: ya existe una cuenta no pendiente con ese correo.
- 503: no se pudo enviar el correo (la cuenta ya quedó creada: ofrecer reenviar el código).
- Registrar de nuevo un correo `pendiente` sobrescribe sus datos y envía otro código.
- Opciones para los selectores (públicas): `GET /roles/opciones` y `GET /programas-formacion/opciones` → `[{ "value", "label" }]`.

### `POST /auth/verificar-correo` → 200

`{ "correo", "codigo" }` (6 caracteres) → `{ "mensaje": "Correo verificado. Ya puedes iniciar sesión." }`. El código vence en 10 minutos y admite 5 intentos. Errores: 400.

### `POST /auth/reenviar-codigo` → 200

`{ "correo" }` → `{ "mensaje" }` (genérico). 429 si no han pasado 60 s desde el envío anterior.

### `POST /auth/forgot-password` → 200

`{ "email" }` → `{ "mensaje": "Si el correo está registrado, recibirás un enlace de recuperación." }`. La respuesta es la misma exista o no la cuenta.

El correo lleva un enlace **web**: `${FRONTEND_URL}/restablecer-password?token=...` (vence en 30 min, un solo uso). En la móvil solo se pide la recuperación; el cambio se completa en la web (ver "Decisiones del proyecto").

Sin SMTP configurado (desarrollo), el enlace y el código de verificación se imprimen en la consola del backend.

### `POST /auth/reset-password` → 200

`{ "token", "passwordNueva" }` (mínimo 8) → `{ "mensaje": "Contraseña restablecida correctamente" }`. 400 si el enlace no es válido o venció.

### Refresh

**No existe** endpoint de refresh, refresh token ni logout en el servidor. No implementarlos en la app.

### Cambiar contraseña (con token)

`PATCH /usuarios/me/password` con `{ "passwordActual", "passwordNueva" }` → `{ "mensaje", "passwordActualizadoAt" }`.

## 2. JWT

- Header: `Authorization: Bearer <token>`.
- Payload: `{ "id": "5", "email": "ana@correo.com", "iat": ..., "exp": ... }`. `id` es **string**. No incluye rol, nombre ni permisos.
- Duración: **24 h**, fija en `usuarios.module.ts` (`expiresIn: "24h"`). La variable `JWT_EXPIRES_IN` del `.env` no se usa.
- Firma con `JWT_SECRET` (el código tiene un valor por defecto si falta).
- **No se renueva.** Al vencer hay que iniciar sesión de nuevo.
- Cambiar o restablecer la contraseña no invalida tokens ya emitidos.

En la app: guardar el token cifrado; ante un 401 en un endpoint protegido, descartar el token y pedir login de nuevo, **conservando los datos pendientes de sincronizar**. Un 401 de `/auth/login` es un error de inicio de sesión, no un vencimiento. Un 403 es falta de permiso o cuenta no activa: no cerrar sesión automáticamente (si `/permisos/mios` responde 403, la cuenta ya no está activa: cerrar sesión).

No hay endpoint `/auth/me`. Los datos del usuario llegan en el login (la foto solo llega ahí: `GET /usuarios` no la incluye), así que hay que conservarlos localmente.

## 3. Roles y permisos

Roles: `ADMINISTRADOR`, `ENCARGADO_TECNICO` ("Encargado Técnico"; la web lo llama internamente `productor`) y `APRENDIZ`.

Asignación:
- El Administrador solo se crea con el seeder (`ADMIN_CORREO`, `ADMIN_PASSWORD`). No se acepta en el registro.
- En el registro público **el usuario elige** Aprendiz o Encargado Técnico.
- El Administrador cambia rol o estado con `PATCH /usuarios/:id`.

Guards globales, en este orden (`app.module.ts`):

1. `JwtAuthGuard`: exige token salvo `@Public()`.
2. `RolesGuard` (`@Roles`): consulta el rol en la base; exige cuenta `activo`.
3. `PermisosGuard` (`@Permiso("modulo.accion")`): permisos del rol (`rol_permisos`) más los propios del usuario (`usuario_permisos`); exige cuenta `activo` y **todas** las claves. El Administrador siempre pasa.

`AdminGuard` se añade en algunos endpoints. Los cambios de permisos rigen de inmediato.

Los endpoints sin `@Permiso` ni `@Roles` solo validan el JWT y **no comprueban el estado de la cuenta** (`/notificaciones`, `/usuarios`, `/permisos/mios` sí lo comprueba por su cuenta).

### `GET /permisos/mios`

`{ "rol": "APRENDIZ", "permisos": ["actividades.ver", ...] }`

**La UI debe decidirse por estas claves, no por el nombre del rol**: el Administrador puede cambiarlas. En la móvil se cargan al iniciar sesión y se guardan en Room; sin permisos cargados no se concede ninguno. (La web, además, las recarga cada 60 s.) El backend vuelve a validarlas en cada petición.

### Permisos por defecto (`catalogo-permisos.ts`)

La base real puede diferir. El seeder solo asigna los permisos recién creados.

| Módulo | Técnico | Aprendiz |
|---|---|---|
| territorio | ver, crear, editar | ver |
| actividades | ver, crear, editar | ver |
| fitosanitario | ver, crear, editar | ver |
| inventario | ver, crear, editar | ver |
| produccion | ver, crear, editar | ver |
| wiki | ver, crear, editar | ver |
| sensores | ver, tipos | ver |
| ventas | ver, crear, editar | — |
| reportes | ver | — |
| finanzas | — | — |
| usuarios | — | — |

Ninguno tiene `*.eliminar`, `sensores.gestionar` ni `fitosanitario.aprobar`.

## 4. "Pendiente de aprobación"

**No existe aprobación de cuentas.** `estado = "pendiente"` significa solo **correo sin verificar**: al verificar el código la cuenta pasa a `activo` con el rol elegido, incluido Técnico. No crear una pantalla "esperando aprobación"; sí la de verificación de código. El selector de la web se llama "Rol solicitado", pero el backend lo asigna directamente. La móvil no ofrece ese selector: siempre registra Aprendiz (el backend igualmente acepta `ENCARGADO_TECNICO` en `rol`; ver hallazgo 2).

El Administrador no asigna el rol como paso de alta. Puede:
- Cambiarlo después: `PATCH /usuarios/:id` con `{ "rol": "ENCARGADO_TECNICO" | "APRENDIZ" }` (también `estado`: `activo` o `inactivo`, `programaFormacion`, `idFicha`). Un Aprendiz requiere `programaFormacion`.
- Crear cuentas ya activas desde la web con `POST /usuarios`.

La única aprobación del sistema es la de **tratamientos fitosanitarios**: los que no crea un administrador nacen `pendiente`; el administrador decide con `POST /tratamientos-fitosanitarios/:id/aprobacion`. Uno aprobado solo admite cambiar su estado; uno rechazado que se edita vuelve a `pendiente`.

## 5. Módulos y endpoints

Columnas **T** (Técnico) y **A** (Aprendiz):
- `W` = la web lo usa para ese rol.
- `API` = el backend lo permite con los permisos por defecto, pero la web no ofrece la función a ese rol.
- `—` = sin permiso.

`ver/crear/...` entre paréntesis es la clave exigida. "CRUD" = GET lista, GET `:id`, POST, PATCH/PUT `:id`, DELETE `:id`.

### Identidad

| Endpoint | Permiso | T | A |
|---|---|---|---|
| `GET /permisos/mios` | token | W | W |
| `GET /usuarios` | solo token | W | W (nombres de responsables) |
| `PATCH /usuarios/:id` (propio: `nombre`, `apellido`, `telefono`, `fotoPerfil`) | token | W | W |
| `PATCH /usuarios/me/password` | token | W | W |
| `POST /usuarios` | solo token (ver "Hallazgos") | — en web | — en web |
| `DELETE /usuarios/:id` | AdminGuard | — | — |
| `GET /notificaciones?limite=`, `GET /notificaciones/conteo` | token | W | W |
| `PATCH /notificaciones/:id/leida`, `PATCH /notificaciones/leer-todas`, `DELETE /notificaciones/:id` | token (propias) | W | W |
| `GET`, `PUT /notificaciones/preferencias` (`{ "desactivadas": [claves] }`) | token | W | W |
| `POST`, `PATCH /notificaciones[/:id]` | Admin | — | — |
| `GET /clientes`; `POST`; `PATCH /:id`; `DELETE /:id` | ventas.* | W: GET, POST | — |
| `/permisos` (salvo `mios`), `/rol-permisos`, `/usuario-permisos`, `/email-codes`, `PATCH/DELETE /roles/:id` | Admin | — | — |

Notificaciones: `{ id, titulo, mensaje, leida, tipo, metadata, fecha }`; el conteo es `{ noLeidas }`.

### Formación

- `GET /programas-formacion/opciones` (público). `GET /programas-formacion` (usuarios.ver): — / —. `POST/PATCH/DELETE`: Admin.
- `POST/PATCH/DELETE /tipos-formacion` (usuarios.*): — / —.

### Territorio y cultivos

| Endpoint | Permiso | T | A |
|---|---|---|---|
| `GET /unidades-productivas`, `/lotes`, `/sublotes`, `/cultivos` (y `/:id`) | territorio.ver | W | W |
| `POST` en esos cuatro | territorio.crear | W | — |
| `PATCH /:id` en esos cuatro | territorio.editar | W | — |
| `DELETE /:id` en esos cuatro | AdminGuard | — | — |
| `GET /cultivo-historial` / `POST` | territorio.ver / editar | API | API (solo GET) |

### Actividades

| Endpoint | Permiso | T | A |
|---|---|---|---|
| `GET /actividades` (incluye responsables, insumos, herramientas, usos, servicios, historial) | actividades.ver | W | W |
| `GET /actividades/:id` | ver | API | API |
| `POST /actividades` | crear | W | — |
| `PATCH /actividades/:id`, `POST /actividades/:id/completar` | editar | W | — |
| `POST /actividades/:id/servicios` | editar | API | — |
| `GET /actividades/:actividadId/evidencias` | ver | W | W |
| `POST /actividades/:actividadId/evidencias` | editar | W | — |
| `GET/POST /actividades/:actividadId/{responsables,historial,herramientas,insumos,insumos-reserva,insumos-uso,usos-herramientas}` | ver / editar | API | API (solo GET) |
| `GET /actividades/:actividadId/servicios` | ver | API | API |

Usar los datos incluidos en `GET /actividades`. Los GET de `herramientas`, `insumos`, `insumos-reserva`, `insumos-uso` y `usos-herramientas` no pasan `actividadId` al caso de uso: no confiar en que filtren.

La lista **no filtra por usuario**: "mis actividades" habría que filtrarlas en el cliente por los responsables.

Cuerpos (`produccion/actividad/application/dto/crear-actividad.dto.ts`):
- Crear: `nombre`, `tipo`, `cultivoId`, `fecha` obligatorios; opcionales `subtipo`, `loteId`, `subLoteId`, `descripcion`, `estado`, `cantidadPlantas`, `kgRecolectados`, `productoAgroId`, `responsables[{usuarioId,horas,precioHora}]`, `insumos[{insumoId,cantidad}]`, `herramientas[{insumoId,horasEstimadas}]`.
- Completar: `insumos[{insumoId,cantidadUsada}]`, `herramientas[{insumoId,horasUsadas}]`, `motivo` (todos opcionales). Completar descuenta inventario y genera costos; para pasar a completada usar este endpoint, no el PATCH.
- Evidencia: `descripcion` e `imagenes` (máx. 4, data URL de hasta 600.000 caracteres cada una).

### Control fitosanitario

| Endpoint | Permiso | T | A |
|---|---|---|---|
| `GET /contingencias[/:id]` (el detalle trae las fotos) | fitosanitario.ver | W | W |
| `POST /contingencias` / `PATCH /contingencias/:id` | crear / editar | W | — |
| `DELETE /contingencias/:id` | eliminar | — | — |
| `GET /tratamientos-fitosanitarios` | ver | W | W |
| `GET /tratamientos-fitosanitarios/:id` | ver | API | API |
| `POST /tratamientos-fitosanitarios` | crear | W | — |
| `PATCH /tratamientos-fitosanitarios/:id` | editar | API | — |
| `POST /tratamientos-fitosanitarios/:id/aprobacion` | aprobar | — | — |

Cuerpos y valores en `control-fitosanitario.dto.ts`: gravedad `baja|media|alta|critica`; estado de contingencia `activa|en_seguimiento|resuelta|cerrada`; estado de tratamiento `programado|en_ejecucion|seguimiento|finalizado`; contingencia admite hasta 6 fotos.

### Inventario y catálogos

| Endpoint | Permiso | T | A |
|---|---|---|---|
| `GET /insumos`, `/categorias`, `/proveedores`, `/almacenes` | inventario.ver | W | W |
| `GET /insumos/:id` y `/:id` de catálogos | ver | API | API |
| `POST /insumos`, `PUT /insumos/:id` | crear / editar | W | — |
| `POST /categorias`, `/proveedores`, `/almacenes` | crear | W (en Catálogos) | — |
| `PATCH /categorias/:id`, `/proveedores/:id`; `PUT /almacenes/:id` | editar | W | — |
| `DELETE` en insumos y catálogos | eliminar | — | — |
| `POST /movimientos-insumos` | crear | W | — |
| `GET /movimientos-insumos` | ver | W (Reportes) | API |
| `GET /movimientos-insumos/insumo/:insumoId` | ver | API | API |
| `/reservas` CRUD | inventario.* | API (sin eliminar) | API (solo GET) |

La pantalla Reservas de la web **no usa `/reservas`**: las calcula a partir de `GET /actividades` e insumos (`buildReservations` en `services/actividades.ts`).

### Producción

| Endpoint | Permiso | T | A |
|---|---|---|---|
| `GET /lotes-produccion` (cosechas) | produccion.ver | W | W |
| `POST`, `PATCH /lotes-produccion[/:id]` | crear / editar | W | — |
| `DELETE /lotes-produccion/:id` | eliminar | — | — |
| `/movimientos-produccion` GET, POST | ver / crear | API | API (solo GET) |
| `/productos_agro` CRUD | produccion.* | API (sin eliminar) | API (solo GET) |
| `GET /riego/balance?cultivoId=&dias=`, `PATCH /riego/balance/:id/estado` | ver / editar | API | API (solo GET) |
| `POST /riego/balance` | público (`x-api-key` si hay `IOT_API_KEY`) | dispositivos | dispositivos |

### Sensores IoT

| Endpoint | Permiso | T | A |
|---|---|---|---|
| `GET /sensores`, `/sensores/:id/lecturas?horas=`, `/sensor-alertas`, `/iot-global-config` | sensores.ver | W | W |
| `GET /sensores/:id` | ver | API | API |
| `GET /tipos-sensores[/:id]` | sensores.tipos | W: lista | — |
| Escritura en sensores, lecturas manuales, tipos y configuración; `POST /iot-global-config/probar` | sensores.gestionar | — | — |
| `POST /sensor-lecturas` | público (`x-api-key` si hay `IOT_API_KEY`) | dispositivos | dispositivos |

### Wiki

| Endpoint | Permiso | T | A |
|---|---|---|---|
| `GET /epas[/:id]`, `/wiki-tipo-epa`, `/tipos-cultivos-wiki` | wiki.ver | W | W |
| `POST /epas`, `PATCH /epas/:id`, `POST /wiki-tipo-epa`, `POST /tipos-cultivos-wiki` | crear / editar | W | — |
| `DELETE /epas/:id` | eliminar | — | — |

### Comercial y finanzas

| Endpoint | Permiso | T | A |
|---|---|---|---|
| `GET /ventas`, `POST /ventas` | ventas.ver / crear | W | — |
| `POST /ventas/:id/pagos` | ventas.editar | W | — |
| `GET /ventas/:id` | ver | API | — |
| `POST /ventas/:id/anular` | eliminar | — | — |
| `GET /ventas/factura-publica/:codigo` | público | W (QR) | W (QR) |
| `/facturas`, `/pagos`, `/ventas-detalles`, `/historial-precios-lote` CRUD | ventas.* | API (sin eliminar) | — |
| `/transacciones-financieras` (GET, POST, `POST /generar`), `/metas-produccion` (GET, POST) | finanzas.* | — | — |

`GET /facturas` está defectuoso en el código (devuelve `execute` sin llamarlo).

## 6. Pantallas web de Técnico y Aprendiz

La web tiene dos modos de menú:
- **General:** Dashboard, Territorio, Inventario, Wiki y (Técnico) Reportes.
- **Cultivo activo** (se elige con "trabajar" sobre un cultivo activo o en desarrollo): Dashboard, Territorio, Actividades, Control fitosanitario, Sensores, Producción y (Técnico) Ventas. Las pantallas se filtran por ese cultivo.

Siempre: Perfil, Configuración, Notificaciones y cerrar sesión. Cada opción del menú se muestra según `*.ver`. Con una URL directa la web no bloquea la mayoría de las pantallas; la móvil debe controlar también la navegación.

Origen de datos: **API** = backend real; **Mock** = valores fijos.

| Pantalla | Datos | Técnico | Aprendiz |
|---|---|---|---|
| Login, registro, verificación, recuperación | API | todo | todo |
| **Dashboard** | **Mock** | 3 KPIs fijos (unidades, actividades, incidencias) con accesos | "Mis tareas pendientes", "Mis unidades", "Incidencias" (cifras fijas) |
| Territorio y detalle de unidad (lotes, sublotes, cultivos, mapa, rotación) | API | ver, crear, editar; finalizar y reabrir cultivo; trabajar sobre un cultivo | ver y trabajar sobre un cultivo |
| Actividades (tabla, calendario, detalle) | API | registrar, editar, completar, agregar evidencias | solo consulta (incluye evidencias) |
| Contingencias | API | ver, registrar, editar, cambiar estado | solo consulta |
| Tratamientos | API | ver, registrar (quedan pendientes) | solo consulta |
| Aprobaciones | API | ve el estado de los que registró | oculta |
| Sensores (monitoreo, alertas, tipos) | API | consulta; pestaña Tipos sin edición; sin pestaña Conexión | consulta; sin Tipos ni Conexión |
| Inventario: ítems | API | ver, registrar, editar (sin valores monetarios en la lista, por `!finanzas.ver`) | consulta |
| Inventario: movimientos y catálogos | API | registrar movimientos; crear y editar catálogos | ocultas |
| Inventario: reservas | API (calculadas en el cliente) | lista con indicadores | lista sin indicadores |
| Producción y cosecha | API | ver; editar; se registra al finalizar un cultivo | solo consulta |
| Ventas y clientes | API | ver, vender, registrar pagos, crear clientes; no anula | sin acceso |
| Reportes (ventas, producción, inventario) | API (armados en el cliente) | generar y consultar | sin acceso |
| Wiki EPA | API | ver, crear, editar | solo consulta |
| Notificaciones | API | leer, marcar, eliminar | igual |
| Configuración: preferencias de notificación | API | editar | editar |
| Configuración: idioma, zona horaria, formato de fecha | **Estático** (guardar no persiste) | — | — |
| Perfil | API | editar nombre, apellido, teléfono, foto; cambiar contraseña | igual |
| Finanzas, Usuarios | API | sin acceso | sin acceso |

Notas sobre mocks:
- De `data/mock.ts`, solo el **Dashboard** muestra datos (`DASHBOARD_KPIS`; las gráficas de sensores son del Dashboard de admin). `App.tsx` importa `MOCK_USERS`, pero no se usa para autenticar. El resto son tipos. **No copiar el Dashboard mock**: calcular con la API o acordarlo con el usuario.
- Los otros archivos de `data/` aportan tipos y constantes de UI. `RESPONSABLES`, las listas de almacenes, proveedores y categorías, y `ACTIVITY_DETAIL` / `ACTIVITY_META` empiezan con valores fijos y los servicios los reemplazan o completan con datos de la API. Si una carga falla, pueden quedar valores de ejemplo.
- Los arreglos `MOCK_ACTIVIDADES`, `MOCK_COSECHAS`, `MOCK_VENTAS`, etc. no se usan.
- El comentario de `App.tsx` "El resto de módulos sigue con datos de demostración" está desactualizado.
- En Perfil, la web envía `correo` si cambió, pero el backend lo rechaza (403) para no administradores: en la móvil el correo es de solo lectura.

## Hallazgos del backend (informar; no corregir sin pedirlo)

1. **`POST /usuarios` no tiene `@Permiso` ni `AdminGuard`:** cualquier usuario autenticado, incluido un Aprendiz, puede crear cuentas activas de Aprendiz o Técnico. La app no debe usarlo.
2. **Cualquiera puede registrarse como Técnico** y obtener sus permisos con solo verificar el correo.
3. `GET /usuarios` entrega correo, teléfono e identificación de todos los usuarios a cualquier usuario autenticado.
5. **El backend no impide que el técnico edite ventas** (revisado en el código): `venta.controller.ts` no tiene `PATCH/PUT` de la venta ni `DELETE`, y `POST /ventas/:id/anular` exige `ventas.eliminar` (el técnico no lo tiene), pero con `ventas.editar` (que el técnico trae por defecto) puede llamar `PUT /ventas-detalles/:id` (cambiar cantidades y precios de una línea), `PATCH /facturas/:id`, `PATCH /pagos/:id`, `PATCH /historial-precios-lote/:id` y `PATCH /clientes/:id`. Además `POST /ventas/:id/pagos` (registrar un pago) exige esa misma clave `ventas.editar`, así que quitársela al técnico también le quita los pagos. Solución sugerida (no aplicada): un permiso aparte para pagos (por ejemplo `ventas.pagar`) y exigir `AdminGuard` en esos `PUT/PATCH`.
4. El `.env` no define `IOT_API_KEY`; con esa configuración, `POST /sensor-lecturas` y `POST /riego/balance` aceptan peticiones sin autenticación.

## Mantenimiento del README

- Cada vez que se agregue o elimine una pantalla (`feature/`), un componente (`core/ui/components/`) o un archivo de `core/` o `data/`, actualizar la sección "Mapa del proyecto" del `README.md` en el mismo cambio, con una línea por archivo.
