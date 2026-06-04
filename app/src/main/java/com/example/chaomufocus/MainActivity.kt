package com.example.chaomufocus

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.media.Ringtone
import android.media.RingtoneManager
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.chaomufocus.ui.theme.ChaomuFocusTheme

private const val StopFocusAlarmAction = "com.example.chaomufocus.STOP_FOCUS_ALARM"

class AlarmStopReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == StopFocusAlarmAction) {
            FocusAlarmFeedback.stop()
            NotificationManagerCompat.from(context).cancel(1002)
        }
    }
}

private object FocusAlarmFeedback {
    private var ringtone: Ringtone? = null
    private var vibrator: Vibrator? = null
    private val handler = Handler(Looper.getMainLooper())
    private var alarmToken = 0

    fun start(
        context: Context,
        soundEnabled: Boolean,
        vibrationEnabled: Boolean,
        durationSeconds: Int
    ) {
        stop()
        alarmToken += 1
        val currentToken = alarmToken

        if (vibrationEnabled) {
            runCatching {
                vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    context.getSystemService(VibratorManager::class.java).defaultVibrator
                } else {
                    @Suppress("DEPRECATION")
                    context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
                }

                val pattern = longArrayOf(0, 500, 250, 500, 250, 700)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vibrator?.vibrate(VibrationEffect.createWaveform(pattern, 0))
                } else {
                    @Suppress("DEPRECATION")
                    vibrator?.vibrate(pattern, 0)
                }
            }
        }

        if (soundEnabled) {
            runCatching {
                ringtone = RingtoneManager.getRingtone(
                    context,
                    RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                        ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
                )
                ringtone?.play()
            }
        }

        handler.postDelayed(
            {
                if (alarmToken == currentToken) {
                    stop()
                }
            },
            durationSeconds.coerceIn(15, 60) * 1000L
        )
    }

    fun stop() {
        alarmToken += 1
        runCatching { ringtone?.stop() }
        ringtone = null
        runCatching { vibrator?.cancel() }
        vibrator = null
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        requestNotificationPermissionIfNeeded()

        setContent {
            val context = LocalContext.current
            val appState: ChaomuViewModel = viewModel()

            LaunchedEffect(Unit) {
                appState.loadInitialData(context)
            }

            ChaomuFocusTheme(themeMode = appState.themeMode.value) {
                ChaomuApp(appState = appState, loadInitialData = false)
            }
        }
    }
}

private fun ComponentActivity.requestNotificationPermissionIfNeeded() {
    if (
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
        ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
    ) {
        ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1003)
    }
}

@Composable
fun ChaomuApp(
    appState: ChaomuViewModel = viewModel(),
    loadInitialData: Boolean = true
) {
    val context = LocalContext.current
    val installedAppNames = remember {
        runCatching {
            context.packageManager.getInstalledApplications(0)
                .map { context.packageManager.getApplicationLabel(it).toString() }
                .filter { it.isNotBlank() }
                .distinct()
                .sorted()
                .take(60)
        }.getOrElse { emptyList() }
    }

    if (loadInitialData) {
        LaunchedEffect(Unit) {
            appState.loadInitialData(context)
        }
    }

    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        when (appState.currentPage.value) {
            AppPage.Home -> {
                HomeScreen(
                    plans = appState.plans,
                    todayFocusMinutes = appState.todayFocusMinutes.value,
                    totalFocusMinutes = appState.totalFocusMinutes.value,
                    dailyGoalMinutes = appState.dailyGoalMinutes.value,
                    currentStreakDays = appState.currentStreakDays.value,
                    bestStreakDays = appState.bestStreakDays.value,
                    completedFocusCount = appState.records.size,
                    coinBalance = appState.coinBalance.value,
                    ownedGoodCount = appState.ownedGoodIds.size,
                    exchangeRecordCount = appState.exchangeRecords.size,
                    emergencyExitCount = appState.emergencyExitRecords.size,
                    whitelistCount = appState.whitelistApps.size,
                    lastRewardMessage = appState.lastRewardMessage.value,
                    hasEmergencyPassword = appState.emergencyPassword.value.isNotBlank(),
                    rewardCoinsPerCycle = appState.rewardCoinsPerCycle.value,
                    onCreatePlan = {
                        appState.editingPlan.value = null
                        appState.currentPage.value = AppPage.Edit
                    },
                    onStartPlan = { plan ->
                        appState.lastRewardMessage.value = ""
                        appState.startFocusSession(context, plan)
                    },
                    onEditPlan = { plan ->
                        appState.editingPlan.value = plan
                        appState.currentPage.value = AppPage.Edit
                    },
                    onDeletePlan = { plan ->
                        appState.plans.remove(plan)
                        appState.saveAllData(context)
                    },
                    onOpenStats = { appState.currentPage.value = AppPage.Stats },
                    onOpenSettings = { appState.currentPage.value = AppPage.Settings },
                    onOpenTemplates = { appState.currentPage.value = AppPage.Templates },
                    onOpenShop = {
                        appState.shopMessage.value = ""
                        appState.currentPage.value = AppPage.Shop
                    },
                    onOpenWhitelist = { appState.currentPage.value = AppPage.Whitelist },
                    onOpenAchievements = { appState.currentPage.value = AppPage.Achievements },
                    onOpenDataManagement = {
                        appState.dataMessage.value = ""
                        appState.currentPage.value = AppPage.DataManagement
                    },
                    modifier = Modifier.padding(innerPadding)
                )
            }

            AppPage.Edit -> {
                PlanEditScreen(
                    existingPlan = appState.editingPlan.value,
                    onSave = { planName, focusMinutes, restMinutes, cycleCount ->
                        val planBeingEdited = appState.editingPlan.value

                        if (planBeingEdited == null) {
                            appState.plans.add(
                                Plan(
                                    id = (appState.plans.maxOfOrNull { it.id } ?: 0) + 1,
                                    name = planName,
                                    focusMinutes = focusMinutes,
                                    restMinutes = restMinutes,
                                    cycleCount = cycleCount
                                )
                            )
                        } else {
                            val index = appState.plans.indexOfFirst { it.id == planBeingEdited.id }
                            if (index >= 0) {
                                appState.plans[index] = Plan(
                                    id = planBeingEdited.id,
                                    name = planName,
                                    focusMinutes = focusMinutes,
                                    restMinutes = restMinutes,
                                    cycleCount = cycleCount
                                )
                            }
                        }

                        appState.editingPlan.value = null
                        appState.saveAllData(context)
                        appState.currentPage.value = AppPage.Home
                    },
                    onCancel = {
                        appState.editingPlan.value = null
                        appState.currentPage.value = AppPage.Home
                    },
                    modifier = Modifier.padding(innerPadding)
                )
            }

            AppPage.Focus -> {
                val session = appState.focusSessionState.value
                if (session != null) {
                    FocusScreen(
                        session = session,
                        emergencyPassword = appState.emergencyPassword.value,
                        alarmReminderEnabled = appState.alarmReminderEnabled.value,
                        pauseOnLeaveEnabled = appState.pauseOnLeaveEnabled.value,
                        alarmSoundEnabled = appState.alarmSoundEnabled.value,
                        alarmVibrationEnabled = appState.alarmVibrationEnabled.value,
                        alarmDurationSeconds = appState.alarmDurationSeconds.value,
                        onTick = { appState.advanceCurrentFocusSession(context) },
                        onAlarmReminder = { title, content ->
                            showFocusNotification(
                                context = context,
                                title = title,
                                content = content,
                                highPriority = true,
                                soundEnabled = appState.alarmSoundEnabled.value,
                                vibrationEnabled = appState.alarmVibrationEnabled.value,
                                alarmDurationSeconds = appState.alarmDurationSeconds.value
                            )
                        },
                        onStopAlarm = {
                            stopFocusAlarm(context)
                        },
                        onLeavePaused = {
                            appState.pauseFocusSession(context, ChaomuViewModel.LeavePauseReason)
                            appState.lastRewardMessage.value = "检测到离开应用，本次专注已自动暂停，返回后可继续"
                        },
                        onManualPause = {
                            appState.pauseFocusSession(context, ChaomuViewModel.ManualPauseReason)
                        },
                        onResumeSession = {
                            appState.resumeFocusSession(context)
                        },
                        onBeginRest = {
                            stopFocusAlarm(context)
                            appState.beginRest(context)
                        },
                        onBeginNextCycle = {
                            stopFocusAlarm(context)
                            appState.beginNextCycle(context)
                        },
                        onFinish = { completedMinutes ->
                            val finishedSession = appState.focusSessionState.value ?: session
                            val baseReward = finishedSession.cycleCount * appState.rewardCoinsPerCycle.value
                            var bonusReward = 0
                            val wasGoalCompletedToday = appState.todayFocusMinutes.value >= appState.dailyGoalMinutes.value

                            appState.todayFocusMinutes.value += completedMinutes
                            appState.totalFocusMinutes.value += completedMinutes

                            if (!wasGoalCompletedToday && appState.todayFocusMinutes.value >= appState.dailyGoalMinutes.value) {
                                val todayDate = currentDateText()
                                val dayGap = daysBetweenDateText(appState.lastGoalCompletedDate.value, todayDate)

                                appState.currentStreakDays.value = when {
                                    appState.lastGoalCompletedDate.value.isBlank() -> 1
                                    dayGap == 1L -> appState.currentStreakDays.value + 1
                                    dayGap == 0L -> appState.currentStreakDays.value
                                    else -> 1
                                }
                                appState.bestStreakDays.value = maxOf(appState.bestStreakDays.value, appState.currentStreakDays.value)
                                appState.lastGoalCompletedDate.value = todayDate
                                bonusReward += appState.dailyGoalBonusCoins.value
                                if (appState.currentStreakDays.value > 1) {
                                    bonusReward += appState.streakBonusCoins.value * (appState.currentStreakDays.value - 1)
                                }
                            }

                            val rewardCoins = baseReward + bonusReward
                            appState.coinBalance.value += rewardCoins
                            appState.records.add(
                                FocusRecord(
                                    id = (appState.records.maxOfOrNull { it.id } ?: 0) + 1,
                                    dateText = currentDateText(),
                                    planName = finishedSession.planName,
                                    focusMinutes = completedMinutes,
                                    rewardCoins = rewardCoins
                                )
                            )

                            appState.lastRewardMessage.value = if (bonusReward > 0) {
                                "刚刚完成 ${finishedSession.planName}，获得 $baseReward 基础金币 + $bonusReward 目标奖励"
                            } else {
                                "刚刚完成 ${finishedSession.planName}，获得 $rewardCoins 金币"
                            }

                            appState.clearFocusSession(context)
                            if (appState.notificationsEnabled.value) {
                                showFocusNotification(context, "专注完成", "${finishedSession.planName} 已完成，获得 $rewardCoins 金币")
                            }

                            appState.currentPage.value = AppPage.Home
                        },
                        onEmergencyExit = { completedCycles, reason ->
                            appState.emergencyExitRecords.add(
                                EmergencyExitRecord(
                                    id = (appState.emergencyExitRecords.maxOfOrNull { it.id } ?: 0) + 1,
                                    dateText = currentDateText(),
                                    planName = session.planName,
                                    completedCycles = completedCycles,
                                    reason = reason
                                )
                            )
                            appState.clearFocusSession(context)
                            appState.currentPage.value = AppPage.Home
                            appState.lastRewardMessage.value = "本次专注已紧急退出，已记录退出原因，未发放奖励"
                        },
                        modifier = Modifier.padding(innerPadding)
                    )
                } else {
                    appState.currentPage.value = AppPage.Home
                }
            }

            AppPage.Stats -> {
                StatsScreen(
                    records = appState.records,
                    exchangeRecords = appState.exchangeRecords,
                    emergencyExitRecords = appState.emergencyExitRecords,
                    pauseRecords = appState.pauseRecords,
                    totalFocusMinutes = appState.totalFocusMinutes.value,
                    coinBalance = appState.coinBalance.value,
                    onBack = { appState.currentPage.value = AppPage.Home },
                    modifier = Modifier.padding(innerPadding)
                )
            }

            AppPage.Settings -> {
                SettingsScreen(
                    currentGoalMinutes = appState.dailyGoalMinutes.value,
                    currentPassword = appState.emergencyPassword.value,
                    rewardCoinsPerCycle = appState.rewardCoinsPerCycle.value,
                    dailyGoalBonusCoins = appState.dailyGoalBonusCoins.value,
                    streakBonusCoins = appState.streakBonusCoins.value,
                    notificationsEnabled = appState.notificationsEnabled.value,
                    alarmReminderEnabled = appState.alarmReminderEnabled.value,
                    pauseOnLeaveEnabled = appState.pauseOnLeaveEnabled.value,
                    alarmSoundEnabled = appState.alarmSoundEnabled.value,
                    alarmVibrationEnabled = appState.alarmVibrationEnabled.value,
                    alarmDurationSeconds = appState.alarmDurationSeconds.value,
                    themeMode = appState.themeMode.value,
                    onSaveSettings = { newGoalMinutes, newPassword, newRewardCoinsPerCycle, newDailyGoalBonus, newStreakBonus, newNotificationsEnabled, newAlarmReminderEnabled, newPauseOnLeaveEnabled, newAlarmSoundEnabled, newAlarmVibrationEnabled, newAlarmDurationSeconds, newThemeMode ->
                        appState.dailyGoalMinutes.value = newGoalMinutes
                        appState.emergencyPassword.value = newPassword
                        appState.rewardCoinsPerCycle.value = newRewardCoinsPerCycle
                        appState.dailyGoalBonusCoins.value = newDailyGoalBonus
                        appState.streakBonusCoins.value = newStreakBonus
                        appState.notificationsEnabled.value = newNotificationsEnabled
                        appState.alarmReminderEnabled.value = newAlarmReminderEnabled
                        appState.pauseOnLeaveEnabled.value = newPauseOnLeaveEnabled
                        appState.alarmSoundEnabled.value = newAlarmSoundEnabled
                        appState.alarmVibrationEnabled.value = newAlarmVibrationEnabled
                        appState.alarmDurationSeconds.value = newAlarmDurationSeconds.coerceIn(15, 60)
                        appState.themeMode.value = ThemeMode.normalize(newThemeMode)
                        appState.saveAllData(context)
                        appState.currentPage.value = AppPage.Home
                    },
                    onBack = { appState.currentPage.value = AppPage.Home },
                    modifier = Modifier.padding(innerPadding)
                )
            }

            AppPage.Templates -> {
                TemplateScreen(
                    onUseTemplate = { template ->
                        appState.plans.add(
                            Plan(
                                id = (appState.plans.maxOfOrNull { it.id } ?: 0) + 1,
                                name = template.name,
                                focusMinutes = template.focusMinutes,
                                restMinutes = template.restMinutes,
                                cycleCount = template.cycleCount
                            )
                        )
                        appState.lastRewardMessage.value = "已根据模板创建：${template.name}"
                        appState.saveAllData(context)
                        appState.currentPage.value = AppPage.Home
                    },
                    onBack = { appState.currentPage.value = AppPage.Home },
                    modifier = Modifier.padding(innerPadding)
                )
            }

            AppPage.Shop -> {
                ExchangeShopScreen(
                    coinBalance = appState.coinBalance.value,
                    ownedGoodIds = appState.ownedGoodIds,
                    exchangeRecords = appState.exchangeRecords,
                    message = appState.shopMessage.value,
                    onExchange = { good ->
                        when {
                            appState.ownedGoodIds.contains(good.id) -> {
                                appState.shopMessage.value = "你已经兑换过「${good.name}」"
                            }

                            appState.coinBalance.value < good.price -> {
                                appState.shopMessage.value = "金币不足，还需要 ${good.price - appState.coinBalance.value} 金币"
                            }

                            else -> {
                                appState.coinBalance.value -= good.price
                                appState.ownedGoodIds.add(good.id)
                                appState.exchangeRecords.add(
                                    ExchangeRecord(
                                        id = (appState.exchangeRecords.maxOfOrNull { it.id } ?: 0) + 1,
                                        dateText = currentDateText(),
                                        goodName = good.name,
                                        costCoins = good.price
                                    )
                                )
                                appState.lastRewardMessage.value = "兑换成功：${good.name}"
                                appState.shopMessage.value = ""
                                appState.saveAllData(context)
                                appState.currentPage.value = AppPage.Home
                            }
                        }
                    },
                    onBack = { appState.currentPage.value = AppPage.Home },
                    modifier = Modifier.padding(innerPadding)
                )
            }

            AppPage.Whitelist -> {
                WhitelistScreen(
                    selectedApps = appState.whitelistApps,
                    installedAppNames = installedAppNames,
                    onToggleApp = { appName ->
                        if (appName != "电话" && appName != "短信") {
                            if (appState.whitelistApps.contains(appName)) {
                                appState.whitelistApps.remove(appName)
                            } else {
                                appState.whitelistApps.add(appName)
                            }

                            appState.saveAllData(context)
                        }
                    },
                    onBack = { appState.currentPage.value = AppPage.Home },
                    modifier = Modifier.padding(innerPadding)
                )
            }

            AppPage.Achievements -> {
                AchievementScreen(
                    totalFocusMinutes = appState.totalFocusMinutes.value,
                    currentStreakDays = appState.currentStreakDays.value,
                    bestStreakDays = appState.bestStreakDays.value,
                    completedCount = appState.records.size,
                    coinBalance = appState.coinBalance.value,
                    planCount = appState.plans.size,
                    whitelistCount = appState.whitelistApps.size,
                    ownedGoodCount = appState.ownedGoodIds.size,
                    onBack = { appState.currentPage.value = AppPage.Home },
                    modifier = Modifier.padding(innerPadding)
                )
            }

            AppPage.DataManagement -> {
                DataManagementScreen(
                    planCount = appState.plans.size,
                    recordCount = appState.records.size,
                    exchangeRecordCount = appState.exchangeRecords.size,
                    emergencyExitCount = appState.emergencyExitRecords.size,
                    whitelistCount = appState.whitelistApps.size,
                    coinBalance = appState.coinBalance.value,
                    message = appState.dataMessage.value,
                    onGenerateBackup = {
                        appState.dataMessage.value = "备份文本已生成，可复制保存"
                        appState.buildCurrentBackupJson()
                    },
                    onRestoreBackup = { text ->
                        val restored = appState.restoreFromBackupJson(context, text)
                        appState.dataMessage.value = if (restored) {
                            "恢复成功，当前数据已更新"
                        } else {
                            "恢复失败，请检查备份文本是否完整"
                        }
                    },
                    onBack = { appState.currentPage.value = AppPage.Home },
                    modifier = Modifier.padding(innerPadding)
                )
            }
        }
    }
}

private fun showFocusNotification(
    context: Context,
    title: String,
    content: String,
    highPriority: Boolean = false,
    soundEnabled: Boolean = true,
    vibrationEnabled: Boolean = true,
    alarmDurationSeconds: Int = 30
) {
    val channelId = if (highPriority) "focus_alarm_v2" else "focus_done"
    val alarmSound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val manager = context.getSystemService(NotificationManager::class.java)
        val channel = NotificationChannel(
            channelId,
            if (highPriority) "专注闹钟提醒" else "专注完成提醒",
            if (highPriority) NotificationManager.IMPORTANCE_HIGH else NotificationManager.IMPORTANCE_DEFAULT
        )
        if (highPriority) {
            if (soundEnabled) {
                channel.setSound(
                    alarmSound,
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
            } else {
                channel.setSound(null, null)
            }
            channel.enableVibration(vibrationEnabled)
            if (vibrationEnabled) {
                channel.vibrationPattern = longArrayOf(0, 500, 250, 500)
            }
        }
        manager.createNotificationChannel(channel)
    }

    if (
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
    ) {
        if (highPriority) {
            FocusAlarmFeedback.start(context, soundEnabled, vibrationEnabled, alarmDurationSeconds)
        }
        return
    }

    val notification = NotificationCompat.Builder(context, channelId)
        .setSmallIcon(R.mipmap.ic_launcher)
        .setContentTitle(title)
        .setContentText(content)
        .setPriority(if (highPriority) NotificationCompat.PRIORITY_HIGH else NotificationCompat.PRIORITY_DEFAULT)
        .setSound(if (highPriority && !soundEnabled) null else alarmSound)
        .setVibrate(if (highPriority && vibrationEnabled) longArrayOf(0, 500, 250, 500) else null)
        .setDefaults(if (highPriority) 0 else NotificationCompat.DEFAULT_ALL)
        .setAutoCancel(true)
        .apply {
            if (highPriority) {
                addAction(
                    R.mipmap.ic_launcher,
                    "关闭闹钟",
                    PendingIntent.getBroadcast(
                        context,
                        1004,
                        Intent(context, AlarmStopReceiver::class.java).setAction(StopFocusAlarmAction),
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                    )
                )
            }
        }
        .build()

    NotificationManagerCompat.from(context).notify(if (highPriority) 1002 else 1001, notification)
    if (highPriority) {
        FocusAlarmFeedback.start(context, soundEnabled, vibrationEnabled, alarmDurationSeconds)
    }
}

private fun stopFocusAlarm(context: Context) {
    FocusAlarmFeedback.stop()
    NotificationManagerCompat.from(context).cancel(1002)
}
