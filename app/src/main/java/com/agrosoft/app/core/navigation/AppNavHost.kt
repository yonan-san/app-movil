package com.agrosoft.app.core.navigation

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.agrosoft.app.feature.auth.login.LoginScreen
import com.agrosoft.app.feature.auth.recover.RecoverScreen
import com.agrosoft.app.feature.auth.recover.sent.RecoverSentScreen
import com.agrosoft.app.feature.auth.register.RegisterScreen
import com.agrosoft.app.feature.auth.verify.VerifyScreen

object AppRoutes {
    /** Nombre del argumento con el correo que viaja entre pantallas. */
    const val ARG_EMAIL = "email"

    const val LOGIN = "login"
    const val REGISTER = "register"
    const val VERIFY = "verify?$ARG_EMAIL={$ARG_EMAIL}"
    const val RECOVER = "recover"
    const val RECOVER_SENT = "recover_sent?$ARG_EMAIL={$ARG_EMAIL}"

    fun verify(email: String) = "verify?$ARG_EMAIL=${Uri.encode(email)}"

    fun recoverSent(email: String) = "recover_sent?$ARG_EMAIL=${Uri.encode(email)}"
}

private val emailArgument = listOf(
    navArgument(AppRoutes.ARG_EMAIL) {
        type = NavType.StringType
        defaultValue = ""
    }
)

@Composable
fun AppNavHost() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = AppRoutes.LOGIN) {
        composable(AppRoutes.LOGIN) {
            LoginScreen(
                onNavigateToRegister = { navController.navigate(AppRoutes.REGISTER) },
                onNavigateToRecover = { navController.navigate(AppRoutes.RECOVER) },
            )
        }
        composable(AppRoutes.REGISTER) {
            RegisterScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToVerify = { email -> navController.navigate(AppRoutes.verify(email)) },
            )
        }
        composable(AppRoutes.VERIFY, arguments = emailArgument) {
            VerifyScreen(onNavigateBack = { navController.popBackStack() })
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
    }
}
