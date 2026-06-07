package com.example.securebrowser.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.securebrowser.ui.screens.HistoryScreen
import com.example.securebrowser.ui.screens.HomeScreen
import com.example.securebrowser.ui.screens.SignInScreen
import com.example.securebrowser.ui.screens.WebViewScreen
import com.example.securebrowser.viewmodel.AuthViewModel
import com.example.securebrowser.viewmodel.BrowserViewModel
import com.example.securebrowser.viewmodel.HistoryViewModel

object Routes {
    const val SIGN_IN = "signin"
    const val HOME = "home"
    const val WEBVIEW = "webview/{url}"
    const val HISTORY = "history"

    fun webView(url: String): String {
        return "webview/${java.net.URLEncoder.encode(url, "UTF-8")}"
    }
}


@Composable
fun AppNavigation(modifier: Modifier = Modifier) {

    val navController = rememberNavController()
    val authViewModel: AuthViewModel = viewModel()
    val browserViewModel: BrowserViewModel = viewModel()
    val historyViewModel: HistoryViewModel = viewModel()

    Surface(
        color = MaterialTheme.colorScheme.background,
        modifier = Modifier
            .fillMaxSize(),
    ) {

        NavHost(
            navController = navController, startDestination = Routes.SIGN_IN
        ) {

            // sign in screen
            composable(Routes.SIGN_IN) {
                SignInScreen(
                    authViewModel = authViewModel,
                    onNavigateToHome = {
                        historyViewModel.refreshUser()
                        navController.navigate(Routes.HOME) {
                            popUpTo(Routes.SIGN_IN){
                                inclusive = true
                            }
                            launchSingleTop = true
                        }
                    }
                )
            }

            // Home Screen
            composable(Routes.HOME) {
                HomeScreen(
                    authViewModel = authViewModel,
                    browserViewModel = browserViewModel,
                    onOpenUrl = { url ->
                        navController.navigate(Routes.webView(url))
                    },
                    onNavigateToHistory = {
                        navController.navigate(Routes.HISTORY)
                    },
                    onLogout = {
                        navController.navigate(Routes.SIGN_IN) {
                            popUpTo(0) {
                                inclusive = true
                            }
                            launchSingleTop = true
                        }
                    }
                )
            }

            // WebView
            composable(Routes.WEBVIEW) { backStackEntry ->

                val encodedUrl = backStackEntry.arguments?.getString("url") ?: ""
                val url = java.net.URLDecoder.decode(encodedUrl, "UTF-8")

                WebViewScreen(
                    url = url,
                    browserViewModel = browserViewModel,
                    historyViewModel = historyViewModel,
                    onBack = {
                        navController.popBackStack()
                    },
                    onClose = {
                        navController.navigate(Routes.HOME) {
                            popUpTo(Routes.HOME)
                            launchSingleTop = false
                        }
                    }
                )
            }

            // History
            composable(Routes.HISTORY) {
                HistoryScreen(
                    historyViewModel = historyViewModel,
                    onBack = {
                        navController.popBackStack()
                    },
                    onUrlClick = { url ->
                        navController.navigate(Routes.webView(url))
                    }
                )
            }

        }
    }
}