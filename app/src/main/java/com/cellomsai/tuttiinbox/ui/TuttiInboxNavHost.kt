package com.cellomsai.tuttiinbox.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.cellomsai.tuttiinbox.AppContainer
import com.cellomsai.tuttiinbox.core.alert.AlertAction
import com.cellomsai.tuttiinbox.notification.NotificationAccess
import com.cellomsai.tuttiinbox.ui.screens.LoggerScreen
import com.cellomsai.tuttiinbox.ui.screens.MainScreen
import com.cellomsai.tuttiinbox.ui.screens.SettingsScreen

private object Routes {
    const val MAIN = "main"
    const val SETTINGS = "settings"
    const val LOGGER = "logger"
}

/**
 * 通知アクセスが許可されているかを返す。
 *
 * システム設定から戻ってきたときに反映されるよう、画面の再開ごとに確認し直す。
 */
@Composable
fun rememberNotificationAccessGranted(): Boolean {
    val context = LocalContext.current
    var granted by remember { mutableStateOf(NotificationAccess.isGranted(context)) }
    LifecycleResumeEffect(Unit) {
        granted = NotificationAccess.isGranted(context)
        onPauseOrDispose { }
    }
    return granted
}

/** アプリ全体の画面遷移。 */
@Composable
fun TuttiInboxNavHost(container: AppContainer) {
    val navController = rememberNavController()
    val accessGranted = rememberNotificationAccessGranted()

    NavHost(navController = navController, startDestination = Routes.MAIN) {
        composable(Routes.MAIN) {
            MainScreen(
                accessGranted = accessGranted,
                onOpenSettings = { navController.navigate(Routes.SETTINGS) },
                onOpenLogger = { navController.navigate(Routes.LOGGER) },
            )
        }
        composable(Routes.SETTINGS) {
            val alertSettings by container.alertSettingsRepository.settings.collectAsStateWithLifecycle()
            var ringerMode by remember { mutableStateOf(container.postAlerter.currentRingerMode()) }
            var lastTestResult by remember { mutableStateOf<AlertAction?>(null) }
            LifecycleResumeEffect(Unit) {
                ringerMode = container.postAlerter.currentRingerMode()
                onPauseOrDispose { }
            }
            SettingsScreen(
                accessGranted = accessGranted,
                alertSettings = alertSettings,
                ringerMode = ringerMode,
                lastTestResult = lastTestResult,
                onVolumeChange = { percent ->
                    container.alertSettingsRepository.update { it.copy(volumePercent = percent) }
                },
                onVibrateChange = { enabled ->
                    container.alertSettingsRepository.update { it.copy(vibrate = enabled) }
                },
                onTestAlert = {
                    ringerMode = container.postAlerter.currentRingerMode()
                    lastTestResult = container.postAlerter.alert(alertSettings)
                },
                onBack = { navController.popBackStack() },
                onOpenLogger = { navController.navigate(Routes.LOGGER) },
            )
        }
        composable(Routes.LOGGER) {
            LoggerScreen(
                logBuffer = container.notificationLogBuffer,
                accessGranted = accessGranted,
                onBack = { navController.popBackStack() },
            )
        }
    }
}
