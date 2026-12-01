package com.agrosoft.app.core.ui

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.agrosoft.app.R
import com.agrosoft.app.core.network.ApiError

/** Texto que el ViewModel elige y la pantalla resuelve: así el ViewModel no usa Context. */
sealed interface UiText {
    data class Resource(@StringRes val id: Int) : UiText

    /** Texto que llega tal cual del servidor. */
    data class Plain(val value: String) : UiText
}

@Composable
fun UiText.asString(): String = when (this) {
    is UiText.Resource -> stringResource(id)
    is UiText.Plain -> value
}

/** Mensaje claro para los errores de red que son iguales en todas las pantallas. */
fun ApiError.toUiText(): UiText = when (this) {
    ApiError.Network -> UiText.Resource(R.string.error_no_connection)
    is ApiError.Server -> UiText.Resource(R.string.error_server_unavailable)
    is ApiError.Http -> if (message.isNotBlank()) UiText.Plain(message) else UiText.Resource(R.string.error_unknown)
}
