package com.agrosoft.app.core.di

import android.content.Context
import android.net.ConnectivityManager
import android.util.Log
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.room.Room
import com.agrosoft.app.core.database.AppDatabase
import com.agrosoft.app.core.network.AndroidConnectivityMonitor
import com.agrosoft.app.core.network.ApiCaller
import com.agrosoft.app.core.network.ApiBaseUrl
import com.agrosoft.app.core.network.ApiClient
import com.agrosoft.app.core.media.AndroidPhotoCompressor
import com.agrosoft.app.core.media.GalleryConsentStore
import com.agrosoft.app.core.media.PhotoCompressor
import com.agrosoft.app.core.media.PreferencesGalleryConsentStore
import com.agrosoft.app.core.network.ConnectivityMonitor
import com.agrosoft.app.core.notifications.AndroidSyncNotifier
import com.agrosoft.app.core.session.DataStoreSessionStore
import com.agrosoft.app.core.session.KeystoreTokenCipher
import com.agrosoft.app.core.session.LogoutReason
import com.agrosoft.app.core.session.SessionManager
import com.agrosoft.app.core.session.SessionState
import com.agrosoft.app.core.sync.OutboxRepository
import com.agrosoft.app.core.sync.SyncEngine
import com.agrosoft.app.core.sync.SyncHandler
import com.agrosoft.app.core.sync.SyncResult
import com.agrosoft.app.core.sync.SyncScheduler
import com.agrosoft.app.core.sync.WorkManagerSyncScheduler
import com.agrosoft.app.data.actividades.ActividadesApi
import com.agrosoft.app.data.actividades.ActividadesRepository
import com.agrosoft.app.data.actividades.ActividadesSyncHandler
import com.agrosoft.app.data.actividades.DirectoryEvidenceFiles
import com.agrosoft.app.data.actividades.EvidenceFiles
import com.agrosoft.app.data.auth.AuthApi
import com.agrosoft.app.data.auth.AuthRepository
import com.agrosoft.app.data.fitosanitario.FitosanitarioApi
import com.agrosoft.app.data.fitosanitario.FitosanitarioRepository
import com.agrosoft.app.data.fitosanitario.FitosanitarioSyncHandler
import com.agrosoft.app.data.permisos.PermisosApi
import com.agrosoft.app.data.permisos.PermisosStore
import com.agrosoft.app.data.permisos.RoomPermisosStore
import com.agrosoft.app.data.territorio.TerritorioApi
import com.agrosoft.app.data.territorio.TerritorioRepository
import com.agrosoft.app.data.territorio.TerritorioSyncHandler
import com.agrosoft.app.core.permissions.UserPermissions
import com.agrosoft.app.data.inicio.InicioRepository
import com.agrosoft.app.data.notificaciones.NotificacionesApi
import com.agrosoft.app.data.notificaciones.NotificacionesRepository
import com.agrosoft.app.data.notificaciones.NotificacionesSyncHandler
import com.agrosoft.app.data.ventas.VentasApi
import com.agrosoft.app.data.ventas.VentasRepository
import com.agrosoft.app.data.ventas.VentasSyncHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import java.io.File
import kotlinx.coroutines.launch

/** Crea y comparte las dependencias de la app (sin librería de inyección por ahora). */
class AppContainer(context: Context) {

    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    val connectivity: ConnectivityMonitor =
        AndroidConnectivityMonitor(appContext.getSystemService(ConnectivityManager::class.java))

    val sessionManager = SessionManager(DataStoreSessionStore(appContext, KeystoreTokenCipher()))

    private val database = Room.databaseBuilder(appContext, AppDatabase::class.java, "agrosoft.db")
        .addMigrations(AppDatabase.MIGRATION_1_2, AppDatabase.MIGRATION_2_3, AppDatabase.MIGRATION_3_4, AppDatabase.MIGRATION_4_5, AppDatabase.MIGRATION_5_6, AppDatabase.MIGRATION_6_7, AppDatabase.MIGRATION_7_8, AppDatabase.MIGRATION_8_9)
        .build()
    private val apiClient = ApiClient(ApiBaseUrl.current) { sessionManager.token }

    val permisosStore: PermisosStore = RoomPermisosStore(database.permisosDao())

    private val caller = ApiCaller(connectivity::isOnline) { Log.w(TAG, "Fallo de red", it) }

    // --- Sincronización: cola de pendientes, enviada por WorkManager cuando hay red ---

    private val syncScheduler: SyncScheduler = WorkManagerSyncScheduler(appContext)

    val outbox = OutboxRepository(database.outboxDao(), sessionManager, syncScheduler)

    private val territorioApi = apiClient.create<TerritorioApi>()

    /** Territorio con caché en Room; los cultivos nuevos se registran sin internet y quedan pendientes hasta enviarse. */
    val territorioRepository = TerritorioRepository(
        api = territorioApi,
        dao = database.territorioDao(),
        caller = caller,
        outbox = outbox,
        userId = { (sessionManager.state.value as? SessionState.LoggedIn)?.user?.id },
    )

    /** Fotos de las evidencias: archivos privados de la app. */
    val evidenceFiles: EvidenceFiles = DirectoryEvidenceFiles(File(appContext.filesDir, "evidencias"))

    val photoCompressor: PhotoCompressor = AndroidPhotoCompressor(appContext)

    val galleryConsent: GalleryConsentStore = PreferencesGalleryConsentStore(appContext)

    private val actividadesApi = apiClient.create<ActividadesApi>()

    /** Actividades y evidencias: se hacen sin internet y quedan pendientes hasta enviarse. */
    val actividadesRepository = ActividadesRepository(
        api = actividadesApi,
        dao = database.actividadesDao(),
        outbox = outbox,
        files = evidenceFiles,
        caller = caller,
        userId = { (sessionManager.state.value as? SessionState.LoggedIn)?.user?.id },
    )

    private val fitosanitarioApi = apiClient.create<FitosanitarioApi>()

    /** Contingencias fitosanitarias: se registran sin internet y quedan pendientes hasta enviarse. */
    val fitosanitarioRepository = FitosanitarioRepository(
        api = fitosanitarioApi,
        dao = database.contingenciasDao(),
        outbox = outbox,
        files = evidenceFiles,
        caller = caller,
        userId = { (sessionManager.state.value as? SessionState.LoggedIn)?.user?.id },
    )

    private val ventasApi = apiClient.create<VentasApi>()

    /** Ventas del cultivo: se registran sin internet y quedan pendientes hasta enviarse. */
    val ventasRepository = VentasRepository(
        api = ventasApi,
        dao = database.ventasDao(),
        outbox = outbox,
        caller = caller,
        userId = { (sessionManager.state.value as? SessionState.LoggedIn)?.user?.id },
    )

    private val notificacionesApi = apiClient.create<NotificacionesApi>()

    /** Notificaciones del usuario: se leen sin internet y marcarlas como leídas queda en la cola. */
    val notificacionesRepository = NotificacionesRepository(
        api = notificacionesApi,
        dao = database.notificacionesDao(),
        outbox = outbox,
        caller = caller,
        userId = { (sessionManager.state.value as? SessionState.LoggedIn)?.user?.id },
    )

    /** Resumen de Inicio: se calcula con lo guardado de Territorio, Ventas, Actividades y Contingencias. */
    val inicioRepository = InicioRepository(
        territorio = territorioRepository,
        ventas = ventasRepository,
        actividades = actividadesRepository,
        fitosanitario = fitosanitarioRepository,
        permissions = { currentPermissions() },
    )

    /** Permisos de la sesión actual; para el Aprendiz, en modo de solo lectura. */
    private fun currentPermissions() = UserPermissions(
        keys = permisosStore.current.toSet(),
        readOnly = (sessionManager.state.value as? SessionState.LoggedIn)?.role?.readOnly == true,
    )

    /** Cada módulo con datos sin conexión agrega aquí el manejador que envía sus pendientes. */
    private val syncHandlers: List<SyncHandler> = listOf(
        NotificacionesSyncHandler(api = notificacionesApi, dao = database.notificacionesDao(), caller = caller),
        VentasSyncHandler(
            api = ventasApi,
            dao = database.ventasDao(),
            caller = caller,
            notifier = AndroidSyncNotifier(appContext),
        ),
        TerritorioSyncHandler(
            api = territorioApi,
            dao = database.territorioDao(),
            actividadesDao = database.actividadesDao(),
            contingenciasDao = database.contingenciasDao(),
            outboxDao = database.outboxDao(),
            caller = caller,
            notifier = AndroidSyncNotifier(appContext),
        ),
        ActividadesSyncHandler(
            api = actividadesApi,
            dao = database.actividadesDao(),
            outboxDao = database.outboxDao(),
            files = evidenceFiles,
            caller = caller,
            notifier = AndroidSyncNotifier(appContext),
        ),
        FitosanitarioSyncHandler(
            api = fitosanitarioApi,
            dao = database.contingenciasDao(),
            files = evidenceFiles,
            caller = caller,
            notifier = AndroidSyncNotifier(appContext),
        ),
    )

    private val syncEngine = SyncEngine(database.outboxDao(), syncHandlers)

    val authRepository = AuthRepository(
        authApi = apiClient.create<AuthApi>(),
        permisosApi = apiClient.create<PermisosApi>(),
        permisosStore = permisosStore,
        session = sessionManager,
        caller = caller,
        onLoggedOut = {
            territorioRepository.clear()
            actividadesRepository.clearSynced()
            fitosanitarioRepository.clearSynced()
            ventasRepository.clearSynced()
            notificacionesRepository.clearSynced()
        },
    )

    /** Envía la cola del usuario con la sesión abierta. Lo llama el [com.agrosoft.app.core.sync.SyncWorker]. */
    suspend fun syncOutbox(): SyncResult {
        val user = (sessionManager.state.value as? SessionState.LoggedIn)?.user ?: return SyncResult.DONE
        val result = syncEngine.run(user.id)
        // Token vencido: se pide iniciar sesión de nuevo y los pendientes se conservan.
        if (result == SyncResult.UNAUTHORIZED) sessionManager.close(LogoutReason.EXPIRED)
        return result
    }

    init {
        // Offline-first: la sesión guardada y la base de datos se preparan en paralelo, sin tocar la red,
        // para que la pantalla abra al instante con lo guardado.
        scope.launch(Dispatchers.IO) {
            // Room abre la base la primera vez que alguien la consulta; hacerlo aquí evita esa espera en pantalla.
            database.openHelper.writableDatabase
            // Deja los permisos en memoria para que la barra de pestañas se dibuje completa en el primer cuadro.
            permisosStore.keys()
        }
        scope.launch {
            sessionManager.restore()
            // La revalidación con el servidor va en segundo plano y solo si hay red.
            revalidateIfOnline()
        }
        // Al recuperar la conexión se comprueba que la cuenta siga activa y se envían los pendientes.
        connectivity.online
            .drop(1)
            .filter { it }
            .onEach {
                revalidateIfOnline()
                syncScheduler.requestSync()
            }
            .launchIn(scope)
        // Al abrir sesión (o restaurarla) se retoman los pendientes de ese usuario.
        sessionManager.state
            .map { (it as? SessionState.LoggedIn)?.user?.id }
            .distinctUntilChanged()
            .filter { it != null }
            .onEach { syncScheduler.requestSync() }
            .launchIn(scope)
    }

    private companion object {
        const val TAG = "Agrosoft"
    }

    /** Se llama cuando la app vuelve al primer plano. */
    fun revalidateSession() {
        scope.launch { revalidateIfOnline() }
    }

    /** Sin red no hay nada que comprobar: la sesión guardada sigue abierta y no se espera al servidor. */
    private suspend fun revalidateIfOnline() {
        if (!connectivity.isOnline()) return
        authRepository.revalidateSession()
        // Con la sesión vigente se actualizan las notificaciones y el número del menú.
        if (sessionManager.state.value is SessionState.LoggedIn) notificacionesRepository.refresh()
    }
}

val LocalAppContainer = staticCompositionLocalOf<AppContainer> {
    error("AppContainer no está disponible")
}
