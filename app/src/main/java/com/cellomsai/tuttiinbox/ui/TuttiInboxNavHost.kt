package com.cellomsai.tuttiinbox.ui

import android.content.Context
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
import com.cellomsai.tuttiinbox.core.TargetApp
import com.cellomsai.tuttiinbox.core.alert.AlertAction
import com.cellomsai.tuttiinbox.notification.NotificationAccess
import com.cellomsai.tuttiinbox.ui.screens.LoggerScreen
import com.cellomsai.tuttiinbox.ui.screens.MainScreen
import com.cellomsai.tuttiinbox.ui.screens.RULE_COLORS
import com.cellomsai.tuttiinbox.ui.screens.RuleDraft
import com.cellomsai.tuttiinbox.ui.screens.RulesScreen
import com.cellomsai.tuttiinbox.ui.screens.SettingsScreen

private object Routes {
    const val MAIN = "main"
    const val SETTINGS = "settings"
    const val RULES = "rules"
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

/** [app] を起動する。インストールされていなければ何もしない。 */
private fun launchApp(context: Context, app: TargetApp) {
    runCatching {
        context.packageManager.getLaunchIntentForPackage(app.packageName)?.let(context::startActivity)
    }
}

/** アプリ全体の画面遷移。 */
@Composable
fun TuttiInboxNavHost(container: AppContainer) {
    val context = LocalContext.current
    val navController = rememberNavController()
    val accessGranted = rememberNotificationAccessGranted()
    val rules by container.ruleRepository.rules.collectAsStateWithLifecycle()
    // 通知ロガーなど別の画面から「この内容でルールを作る」ための受け渡し
    var pendingDraft by remember { mutableStateOf<RuleDraft?>(null) }

    NavHost(navController = navController, startDestination = Routes.MAIN) {
        composable(Routes.MAIN) {
            val posts by container.postRepository.posts.collectAsStateWithLifecycle()
            MainScreen(
                accessGranted = accessGranted,
                posts = posts,
                rules = rules,
                onOpenSettings = { navController.navigate(Routes.SETTINGS) },
                onOpenRules = { navController.navigate(Routes.RULES) },
                onMarkRead = container.postRepository::markRead,
                onLaunchApp = { launchApp(context, it) },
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
                ruleCount = rules.size,
                alertSettings = alertSettings,
                ringerMode = ringerMode,
                lastTestResult = lastTestResult,
                onOpenRules = { navController.navigate(Routes.RULES) },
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
        composable(Routes.RULES) {
            RulesScreen(
                rules = rules,
                initialDraft = pendingDraft,
                onInitialDraftConsumed = { pendingDraft = null },
                onSave = container.ruleRepository::upsert,
                onDelete = container.ruleRepository::delete,
                onBack = { navController.popBackStack() },
            )
        }
        composable(Routes.LOGGER) {
            LoggerScreen(
                logBuffer = container.notificationLogBuffer,
                accessGranted = accessGranted,
                onCreateRule = { app, keyword ->
                    pendingDraft = RuleDraft(
                        app = app,
                        keyword = keyword,
                        displayName = keyword,
                        colorArgb = RULE_COLORS[rules.size % RULE_COLORS.size],
                    )
                    navController.navigate(Routes.RULES)
                },
                onBack = { navController.popBackStack() },
            )
        }
    }
}
