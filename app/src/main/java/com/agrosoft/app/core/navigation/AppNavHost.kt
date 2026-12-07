package com.agrosoft.app.core.navigation

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.agrosoft.app.core.di.LocalAppContainer
import com.agrosoft.app.core.session.AppRole
import com.agrosoft.app.core.session.SessionState
import com.agrosoft.app.feature.auth.login.LoginScreen
import com.agrosoft.app.feature.auth.recover.RecoverScreen
import com.agrosoft.app.feature.auth.recover.sent.RecoverSentScreen
import com.agrosoft.app.feature.auth.register.RegisterScreen
import com.agrosoft.app.feature.auth.verify.VerifyScreen
import com.agrosoft.app.feature.main.aprendiz.AprendizMainScreen
import com.agrosoft.app.feature.main.tecnico.TecnicoMainScreen

object AppRoutes {
    /** Nombre del argumento con el correo que viaja entre pantallas. */
    const val ARG_EMAIL = "email"

    /** Si es `true`, la verificación pide un código nuevo al abrirse. */
    const val ARG_RESEND = "resend"

    /** Si es `true`, la cuenta se creó pero la foto de perfil no se guardó. */
    const val ARG_PHOTO_FAILED = "photoFailed"

    /** Clave del aviso "correo verificado" que se deja en la entrada del Login. */
    const val KEY_EMAIL_VERIFIED = "email_verified"

    const val LOGIN = "login"
    const val REGISTER = "register"
    const val VERIFY = "verify?$ARG_EMAIL={$ARG_EMAIL}&$ARG_RESEND={$ARG_RESEND}&$ARG_PHOTO_FAILED={$ARG_PHOTO_FAILED}"
    const val RECOVER = "recover"
    const val RECOVER_SENT = "recover_sent?$ARG_EMAIL={$ARG_EMAIL}"
    const val HOME_TECNICO = "home_tecnico"
    const val HOME_APRENDIZ = "home_aprendiz"

    fun verify(email: String, resendCode: Boolean = false, photoFailed: Boolean = false) =
        "verify?$ARG_EMAIL=${Uri.encode(email)}&$ARG_RESEND=$resendCode&$ARG_PHOTO_FAILED=$photoFailed"

    fun recoverSent(email: String) = "recover_sent?$ARG_EMAIL=${Uri.encode(email)}"

    fun home(role: AppRole) = when (role) {
        AppRole.TECNICO -> HOME_TECNICO
        AppRole.APRENDIZ -> HOME_APRENDIZ
    }
}

private val emailArgument = listOf(
    navArgument(AppRoutes.ARG_EMAIL) {
        type = NavType.StringType
        defaultValue = ""
    }
)

private val verifyArguments = emailArgument + listOf(AppRoutes.ARG_RESEND, AppRoutes.ARG_PHOTO_FAILED).map { name ->
    navArgument(name) {
        type = NavType.BoolType
        defaultValue = false
    }
}

private val homeRoutes = setOf(AppRoutes.HOME_TECNICO, AppRoutes.HOME_APRENDIZ)

@Composable
fun AppNavHost() {
    val session by LocalAppContainer.current.sessionManager.state.collectAsStateWithLifecycle()

    // Mientras se lee la sesión guardada solo se ve el fondo, para no mostrar el Login un instante.
    if (session is SessionState.Loading) {
        Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background))
        return
    }

    val navController = rememberNavController()
    // El destino inicial se decide una sola vez, con la sesión ya leída (abre sin internet).
    val startDestination = remember {
        (session as? SessionState.LoggedIn)?.let { AppRoutes.home(it.role) } ?: AppRoutes.LOGIN
    }

    NavHost(navController = navController, startDestination = startDestination) {
        composable(AppRoutes.LOGIN) {
            LoginScreen(
                onNavigateToRegister = { navController.navigate(AppRoutes.REGISTER) },
                onNavigateToRecover = { navController.navigate(AppRoutes.RECOVER) },
                // Cuenta sin verificar: como la web, pero llevando directo a la pantalla del código.
                onNeedsVerification = { email -> navController.navigate(AppRoutes.verify(email, resendCode = true)) },
            )
        }
        composable(AppRoutes.REGISTER) {
            RegisterScreen(
                onNavigateBack = { navController.popBackStack() },
                onRegistered = { email, resendCode, photoNotSaved ->
                    navController.navigate(AppRoutes.verify(email, resendCode, photoNotSaved))
                },
            )
        }
        composable(AppRoutes.VERIFY, arguments = verifyArguments) {
            VerifyScreen(
                onNavigateBack = { navController.popBackStack() },
                onVerified = {
                    // Como la web: vuelve al Login con un aviso, sin abrir sesión.
                    navController.getBackStackEntry(AppRoutes.LOGIN).savedStateHandle[AppRoutes.KEY_EMAIL_VERIFIED] = true
                    navController.popBackStack(AppRoutes.LOGIN, inclusive = false)
                },
            )
        }
        composable(AppRoutes.RECOVER) {
            RecoverScreen(
                onNavigateBack = { navController.popBackStack() },
                onEmailSent = { email -> navController.navigate(AppRoutes.recoverSent(email)) },
            )
        }
        composable(AppRoutes.RECOVER_SENT, arguments = emailArgument) {
            RecoverSentScreen(
                onBackToLogin = { navController.popBackStack(AppRoutes.LOGIN, inclusive = false) },
            )
        }
        composable(AppRoutes.HOME_TECNICO) { TecnicoMainScreen() }
        composable(AppRoutes.HOME_APRENDIZ) { AprendizMainScreen() }
    }

    // Después del NavHost: el grafo ya existe cuando se decide a dónde navegar.
    SessionNavigation(navController, session)
}

/** Lleva al inicio del rol al abrir sesión y al Login al cerrarla, vaciando la pila. */
@Composable
private fun SessionNavigation(navController: NavHostController, session: SessionState) {
    LaunchedEffect(session) {
        val current = navController.currentDestination?.route
        when (session) {
            is SessionState.LoggedIn -> {
                val home = AppRoutes.home(session.role)
                if (current != home) {
                    navController.navigate(home) { popUpTo(0) { inclusive = true } }
                }
            }
            is SessionState.LoggedOut -> {
                if (current in homeRoutes) {
                    navController.navigate(AppRoutes.LOGIN) { popUpTo(0) { inclusive = true } }
                }
            }
            SessionState.Loading -> Unit
        }
    }
}
