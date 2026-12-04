package com.agrosoft.app.core.network

import android.os.Build
import com.agrosoft.app.BuildConfig

/** Elige la URL del backend: emulador (10.0.2.2) o celular real (IP de local.properties). */
object ApiBaseUrl {
    val current: String
        get() = if (isEmulator()) BuildConfig.API_BASE_URL_EMULATOR else BuildConfig.API_BASE_URL_DEVICE

    private fun isEmulator(): Boolean =
        Build.FINGERPRINT.startsWith("generic") ||
            Build.FINGERPRINT.contains("emulator") ||
            Build.HARDWARE.contains("ranchu") ||
            Build.HARDWARE.contains("goldfish") ||
            Build.PRODUCT.contains("sdk_gphone") ||
            Build.MODEL.contains("Emulator")
}
