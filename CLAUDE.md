# Agrosoft móvil (Android)

App Android de Agrosoft (`com.agrosoft.app`, `minSdk` 24) basada en el backend NestJS y el frontend web React.

- Backend: `C:\Users\USUARIO\OneDrive\Desktop\backen web\Agrosoft_Backend`
- Web: `C:\Users\USUARIO\OneDrive\Desktop\agrosoft web\agrosoft-frontend`

Lo que sigue se obtuvo leyendo el código, sin ejecutar el backend ni la web. Si hay diferencias, manda el código. Los DTOs del backend son la fuente de los cuerpos que aquí no se detallan.

## Reglas de la app (obligatorias)

- Todo el código en **Kotlin** con **Jetpack Compose** y arquitectura **MVVM**.
- Solo roles **Técnico** (`ENCARGADO_TECNICO`) y **Aprendiz** (`APRENDIZ`). En la interfaz de la móvil se muestran como **"Encargado técnico"** y **"Aprendiz"**. El Administrador usa solo la web: si inicia sesión en la móvil, **mostrar un mensaje y no dejarlo entrar** (no guardar el token; si `rol` es `ADMINISTRADOR` o `null`, no navegar). Aplicar la misma comprobación al restaurar una sesión, usando `GET /permisos/mios`, que devuelve `rol`.
- Los diseños salen de **Figma** (se pasa un enlace por pantalla).
- URL base en el emulador: `http://10.0.2.2:3000`. `main.ts` usa `PORT` o 3000, y el `.env` actual no define `PORT`.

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
- **Registro y verificación:** solo está hecha la **interfaz** (`feature/auth/register/` y `feature/auth/verify/`), sin validaciones ni backend. Pendientes de decisión del equipo:
  - **Rol solicitado:** el registro tiene el selector "Rol solicitado" (Aprendiz por defecto, o Encargado técnico). Es un rol **solicitado**: la móvil lo envía en `rol` (`APRENDIZ` / `ENCARGADO_TECNICO`, enum `RolNombre`; el Administrador no se puede pedir) y **el administrador decide**. Hoy el backend no lo aplica así: asigna directamente el rol elegido al verificar el correo. Pendiente de confirmar con el backend cómo se aprueba o se cambia el rol solicitado.
  - **Aviso del registro** ("Tu solicitud será revisada por un administrador antes de activar el acceso"): se muestra igual que el diseño porque lo quiere el equipo, pero está **pendiente de confirmar con el backend**: hoy no existe aprobación de cuentas (ver sección 4); al verificar el código la cuenta queda activa.
  - El código vence en **10 min** (backend), no en 4 como el prototipo; el texto es fijo, sin cuenta regresiva.
- **Recuperar contraseña (interfaz):** `feature/auth/recover/` pide el correo y `feature/auth/recover/sent/` confirma. El diseño no tiene pantalla de contraseña nueva, de acuerdo con la decisión anterior.

## Notas Android

- El permiso `INTERNET` está en el manifest principal.
- HTTP en claro: permitido **solo en debug y solo hacia `10.0.2.2`** (`app/src/debug/AndroidManifest.xml` y `app/src/debug/res/xml/network_security_config.xml`). No usar `usesCleartextTraffic="true"`.
- Hay navegación (`core/navigation/AppNavHost.kt`) y ViewModel para Compose. Todavía no hay dependencias de red, Room ni almacenamiento seguro.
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

**No existe aprobación de cuentas.** `estado = "pendiente"` significa solo **correo sin verificar**: al verificar el código la cuenta pasa a `activo` con el rol elegido, incluido Técnico. No crear una pantalla "esperando aprobación"; sí la de verificación de código. El selector de la web se llama "Rol solicitado", pero el backend lo asigna directamente.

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
4. El `.env` no define `IOT_API_KEY`; con esa configuración, `POST /sensor-lecturas` y `POST /riego/balance` aceptan peticiones sin autenticación.
