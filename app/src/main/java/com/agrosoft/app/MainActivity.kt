package com.agrosoft.app

import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.CompositionLocalProvider
import com.agrosoft.app.core.di.LocalAppContainer
import com.agrosoft.app.core.navigation.AppNavHost
import com.agrosoft.app.core.ui.theme.AgrosoftTheme

class MainActivity : ComponentActivity() {

    private val container get() = (application as AgrosoftApplication).container

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestLocalNetworkAccessInDebug()
        // La app solo tiene modo claro: iconos oscuros en las barras del sistema.
        val barStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        enableEdgeToEdge(statusBarStyle = barStyle, navigationBarStyle = barStyle)
        setContent {
            CompositionLocalProvider(LocalAppContainer provides container) {
                AgrosoftTheme {
                    AppNavHost()
                }
            }
        }
    }

    /**
     * Solo en debug: el backend local (10.0.2.2) está en la red local y Android 17 pide
     * `ACCESS_LOCAL_NETWORK`. En release el backend es público y no hace falta.
     */
    private fun requestLocalNetworkAccessInDebug() {
        if (!BuildConfig.DEBUG) return
        val permission = LOCAL_NETWORK_PERMISSION
        if (checkSelfPermission(permission) == PackageManager.PERMISSION_GRANTED) return
        registerForActivityResult(ActivityResultContracts.RequestPermission()) {}.launch(permission)
    }

    override fun onStart() {
        super.onStart()
        container.revalidateSession()
    }

    private companion object {
        const val LOCAL_NETWORK_PERMISSION = "android.permission.ACCESS_LOCAL_NETWORK"
    }
}
