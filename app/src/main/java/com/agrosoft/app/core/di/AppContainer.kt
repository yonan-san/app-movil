package com.agrosoft.app.core.di

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.util.Log
import android.net.NetworkCapabilities
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.room.Room
import com.agrosoft.app.BuildConfig
import com.agrosoft.app.core.network.ApiCaller
import com.agrosoft.app.core.network.ApiClient
import com.agrosoft.app.core.session.DataStoreSessionStore
import com.agrosoft.app.core.session.KeystoreTokenCipher
import com.agrosoft.app.core.session.SessionManager
import com.agrosoft.app.data.auth.AuthApi
import com.agrosoft.app.data.auth.AuthRepository
import com.agrosoft.app.data.permisos.AppDatabase
import com.agrosoft.app.data.permisos.PermisosApi
import com.agrosoft.app.data.permisos.RoomPermisosStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/** Crea y comparte las dependencias de la app (sin librería de inyección por ahora). */
class AppContainer(context: Context) {

    private val appContext = context.applicationContext
    private val connectivity = appContext.getSystemService(ConnectivityManager::class.java)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    val sessionManager = SessionManager(DataStoreSessionStore(appContext, KeystoreTokenCipher()))

    private val database = Room.databaseBuilder(appContext, AppDatabase::class.java, "agrosoft.db").build()
    private val apiClient = ApiClient(BuildConfig.API_BASE_URL) { sessionManager.token }

    val authRepository = AuthRepository(
        authApi = apiClient.create<AuthApi>(),
        permisosApi = apiClient.create<PermisosApi>(),
        permisosStore = RoomPermisosStore(database.permisosDao()),
        session = sessionManager,
        caller = ApiCaller(::isOnline) { Log.w(TAG, "Fallo de red", it) },
    )

    init {
        // Primero se lee la sesión guardada y después se comprueba con el servidor (si hay red).
        scope.launch {
            sessionManager.restore()
            authRepository.revalidateSession()
        }
        // Al recuperar la conexión se comprueba que la cuenta siga activa.
        connectivity.registerDefaultNetworkCallback(object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                scope.launch { authRepository.revalidateSession() }
            }
        })
    }

    private companion object {
        const val TAG = "Agrosoft"
    }

    /** Se llama cuando la app vuelve al primer plano. */
    fun revalidateSession() {
        scope.launch { authRepository.revalidateSession() }
    }

    private fun isOnline(): Boolean {
        val capabilities = connectivity.getNetworkCapabilities(connectivity.activeNetwork) ?: return false
        return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }
}

val LocalAppContainer = staticCompositionLocalOf<AppContainer> {
    error("AppContainer no está disponible")
}
