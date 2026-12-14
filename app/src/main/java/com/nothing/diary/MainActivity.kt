package com.nothing.diary

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.webkit.CookieManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.nothing.diary.data.local.AppThemeMode
import com.nothing.diary.ui.auth.AuthScreen
import com.nothing.diary.ui.main.MainScreen
import com.nothing.diary.ui.main.MainViewModel
import com.nothing.diary.ui.theme.NothingDiaryTheme
import com.nothing.diary.widget.NothingDiaryWidgetProvider

class MainActivity : ComponentActivity() {

    private val notifPermLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { _ -> }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }

        val container = (application as NothingDiaryApp).container

        setContent {
            val themeMode by container.sessionManager.themeMode.collectAsStateWithLifecycle()
            val isDark = when (themeMode) {
                AppThemeMode.DARK -> true
                AppThemeMode.LIGHT -> false
                AppThemeMode.SYSTEM -> isSystemInDarkTheme()
            }

            LaunchedEffect(isDark) {
                val barStyle = if (isDark) {
                    SystemBarStyle.dark(Color.BLACK)
                } else {
                    SystemBarStyle.light(0xFFF4F4F6.toInt(), 0xFFF4F4F6.toInt())
                }
                enableEdgeToEdge(
                    statusBarStyle = barStyle,
                    navigationBarStyle = barStyle
                )
            }

            NothingDiaryTheme(themeMode = themeMode) {
                DiaryNavGraph(container = container)
            }
        }
    }

    override fun onStart() {
        super.onStart()
        NothingDiaryWidgetProvider.refreshAll(this)
    }
}

private object Routes {
    const val AUTH = "auth"
    const val MAIN = "main"
}

@Composable
private fun DiaryNavGraph(container: AppContainer) {
    val navController = rememberNavController()
    val startDestination = if (container.sessionManager.isAuthenticated()) {
        Routes.MAIN
    } else {
        Routes.AUTH
    }

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(Routes.AUTH) {
            AuthScreen(
                sessionManager = container.sessionManager,
                onAuthSuccess = {
                    navController.navigate(Routes.MAIN) {
                        popUpTo(Routes.AUTH) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.MAIN) {
            val mainViewModel: MainViewModel = viewModel(
                factory = MainViewModel.Factory(
                    repository = container.repository,
                    sessionManager = container.sessionManager,
                    starostaStorage = container.starostaStorage
                )
            )
            MainScreen(
                viewModel = mainViewModel,
                onLoggedOut = {
                    CookieManager.getInstance().removeAllCookies(null)
                    CookieManager.getInstance().flush()
                    navController.navigate(Routes.AUTH) {
                        popUpTo(Routes.MAIN) { inclusive = true }
                    }
                }
            )
        }
    }
}
