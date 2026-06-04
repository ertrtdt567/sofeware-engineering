package com.example.chaomufocus

import android.content.Context
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel

class ChaomuViewModel : ViewModel() {
    val plans = mutableStateListOf<Plan>()
    val records = mutableStateListOf<FocusRecord>()
    val exchangeRecords = mutableStateListOf<ExchangeRecord>()
    val emergencyExitRecords = mutableStateListOf<EmergencyExitRecord>()
    val pauseRecords = mutableStateListOf<PauseRecord>()
    val ownedGoodIds = mutableStateListOf<Int>()
    val whitelistApps = mutableStateListOf<String>()

    val currentPage = mutableStateOf(AppPage.Home)
    val runningPlan = mutableStateOf<Plan?>(null)
    val editingPlan = mutableStateOf<Plan?>(null)
    val focusSessionState = mutableStateOf<FocusSessionState?>(null)

    val todayFocusMinutes = mutableStateOf(0)
    val totalFocusMinutes = mutableStateOf(0)
    val coinBalance = mutableStateOf(0)
    val dailyGoalMinutes = mutableStateOf(60)
    val currentFocusDate = mutableStateOf(currentDateText())
    val currentStreakDays = mutableStateOf(0)
    val bestStreakDays = mutableStateOf(0)
    val lastGoalCompletedDate = mutableStateOf("")
    val lastRewardMessage = mutableStateOf("")
    val shopMessage = mutableStateOf("")
    val dataMessage = mutableStateOf("")
    val emergencyPassword = mutableStateOf("")
    val rewardCoinsPerCycle = mutableStateOf(10)
    val dailyGoalBonusCoins = mutableStateOf(20)
    val streakBonusCoins = mutableStateOf(5)
    val notificationsEnabled = mutableStateOf(false)
    val alarmReminderEnabled = mutableStateOf(false)
    val pauseOnLeaveEnabled = mutableStateOf(true)
    val alarmSoundEnabled = mutableStateOf(true)
    val alarmVibrationEnabled = mutableStateOf(true)
    val alarmDurationSeconds = mutableStateOf(30)
    val themeMode = mutableStateOf(ThemeMode.FollowSystem)

    fun saveAllData(context: Context) {
        saveAppData(
            context = context,
            plans = plans,
            records = records,
            exchangeRecords = exchangeRecords,
            emergencyExitRecords = emergencyExitRecords,
            pauseRecords = pauseRecords,
            focusSessionState = focusSessionState.value,
            ownedGoodIds = ownedGoodIds,
            whitelistApps = whitelistApps,
            todayFocusMinutes = todayFocusMinutes.value,
            totalFocusMinutes = totalFocusMinutes.value,
            coinBalance = coinBalance.value,
            dailyGoalMinutes = dailyGoalMinutes.value,
            currentFocusDate = currentFocusDate.value,
            currentStreakDays = currentStreakDays.value,
            bestStreakDays = bestStreakDays.value,
            lastGoalCompletedDate = lastGoalCompletedDate.value,
            emergencyPassword = emergencyPassword.value,
            rewardCoinsPerCycle = rewardCoinsPerCycle.value,
            dailyGoalBonusCoins = dailyGoalBonusCoins.value,
            streakBonusCoins = streakBonusCoins.value,
            notificationsEnabled = notificationsEnabled.value,
            alarmReminderEnabled = alarmReminderEnabled.value,
            pauseOnLeaveEnabled = pauseOnLeaveEnabled.value,
            alarmSoundEnabled = alarmSoundEnabled.value,
            alarmVibrationEnabled = alarmVibrationEnabled.value,
            alarmDurationSeconds = alarmDurationSeconds.value,
            themeMode = themeMode.value
        )
    }

    fun loadInitialData(context: Context) {
        val preferences = context.getSharedPreferences("chaomu_data", Context.MODE_PRIVATE)

        plans.clear()
        plans.addAll(loadPlans(context))

        records.clear()
        records.addAll(loadRecords(context))

        exchangeRecords.clear()
        exchangeRecords.addAll(loadExchangeRecords(context))

        emergencyExitRecords.clear()
        emergencyExitRecords.addAll(loadEmergencyExitRecords(context))

        pauseRecords.clear()
        pauseRecords.addAll(loadPauseRecords(context))

        ownedGoodIds.clear()
        ownedGoodIds.addAll(loadOwnedGoodIds(context))

        whitelistApps.clear()
        whitelistApps.addAll(loadWhitelistApps(context))

        val todayDate = currentDateText()
        val savedDate = preferences.getString("currentFocusDate", null)
        val savedTodayFocusMinutes = preferences.getInt("todayFocusMinutes", 0)
        val savedTotalFocusMinutes = preferences.getInt("totalFocusMinutes", savedTodayFocusMinutes)

        todayFocusMinutes.value = if (savedDate == null || savedDate == todayDate) savedTodayFocusMinutes else 0
        totalFocusMinutes.value = savedTotalFocusMinutes
        currentFocusDate.value = todayDate
        coinBalance.value = preferences.getInt("coinBalance", 0)
        dailyGoalMinutes.value = preferences.getInt("dailyGoalMinutes", 60)
        currentStreakDays.value = preferences.getInt("currentStreakDays", 0)
        bestStreakDays.value = preferences.getInt("bestStreakDays", currentStreakDays.value)
        lastGoalCompletedDate.value = preferences.getString("lastGoalCompletedDate", "") ?: ""
        emergencyPassword.value = preferences.getString("emergencyPassword", "") ?: ""
        rewardCoinsPerCycle.value = preferences.getInt("rewardCoinsPerCycle", 10).coerceIn(1, 100)
        dailyGoalBonusCoins.value = preferences.getInt("dailyGoalBonusCoins", 20).coerceIn(0, 500)
        streakBonusCoins.value = preferences.getInt("streakBonusCoins", 5).coerceIn(0, 200)
        notificationsEnabled.value = preferences.getBoolean("notificationsEnabled", false)
        alarmReminderEnabled.value = preferences.getBoolean("alarmReminderEnabled", false)
        pauseOnLeaveEnabled.value = preferences.getBoolean("pauseOnLeaveEnabled", true)
        alarmSoundEnabled.value = preferences.getBoolean("alarmSoundEnabled", true)
        alarmVibrationEnabled.value = preferences.getBoolean("alarmVibrationEnabled", true)
        alarmDurationSeconds.value = preferences.getInt("alarmDurationSeconds", 30).coerceIn(15, 60)
        themeMode.value = ThemeMode.normalize(preferences.getString("themeMode", ThemeMode.FollowSystem))

        val loadedFocusSessionState = loadFocusSessionState(context)
        val normalizedFocusSessionState = loadedFocusSessionState?.let { session ->
            advanceFocusSessionState(session, System.currentTimeMillis()).session
        }
        val shouldSaveNormalizedSession = loadedFocusSessionState != normalizedFocusSessionState
        focusSessionState.value = normalizedFocusSessionState
        focusSessionState.value?.let { session ->
            runningPlan.value = session.toPlan()
            currentPage.value = AppPage.Focus
        }

        val daysAfterLastGoal = daysBetweenDateText(lastGoalCompletedDate.value, todayDate)
        val shouldResetBrokenStreak = daysAfterLastGoal != null && daysAfterLastGoal > 1
        if (shouldResetBrokenStreak) {
            currentStreakDays.value = 0
        }

        var shouldSaveAfterLoading = savedDate == null || savedDate != todayDate || shouldResetBrokenStreak || shouldSaveNormalizedSession
        if (
            dailyGoalMinutes.value > 0 &&
            todayFocusMinutes.value >= dailyGoalMinutes.value &&
            lastGoalCompletedDate.value != todayDate
        ) {
            currentStreakDays.value = when {
                lastGoalCompletedDate.value.isBlank() -> 1
                daysAfterLastGoal == 1L -> currentStreakDays.value + 1
                daysAfterLastGoal == 0L -> currentStreakDays.value
                else -> 1
            }
            bestStreakDays.value = maxOf(bestStreakDays.value, currentStreakDays.value)
            lastGoalCompletedDate.value = todayDate
            shouldSaveAfterLoading = true
        }

        if (shouldSaveAfterLoading) {
            saveAllData(context)
        }
    }

    fun buildCurrentBackupJson(): String {
        return buildBackupJson(
            plans = plans,
            records = records,
            exchangeRecords = exchangeRecords,
            emergencyExitRecords = emergencyExitRecords,
            pauseRecords = pauseRecords,
            focusSessionState = focusSessionState.value,
            ownedGoodIds = ownedGoodIds,
            whitelistApps = whitelistApps,
            todayFocusMinutes = todayFocusMinutes.value,
            totalFocusMinutes = totalFocusMinutes.value,
            coinBalance = coinBalance.value,
            dailyGoalMinutes = dailyGoalMinutes.value,
            currentFocusDate = currentFocusDate.value,
            currentStreakDays = currentStreakDays.value,
            bestStreakDays = bestStreakDays.value,
            lastGoalCompletedDate = lastGoalCompletedDate.value,
            emergencyPassword = emergencyPassword.value,
            rewardCoinsPerCycle = rewardCoinsPerCycle.value,
            dailyGoalBonusCoins = dailyGoalBonusCoins.value,
            streakBonusCoins = streakBonusCoins.value,
            notificationsEnabled = notificationsEnabled.value,
            alarmReminderEnabled = alarmReminderEnabled.value,
            pauseOnLeaveEnabled = pauseOnLeaveEnabled.value,
            alarmSoundEnabled = alarmSoundEnabled.value,
            alarmVibrationEnabled = alarmVibrationEnabled.value,
            alarmDurationSeconds = alarmDurationSeconds.value,
            themeMode = themeMode.value
        )
    }

    fun restoreFromBackupJson(context: Context, text: String): Boolean {
        val backup = parseBackupJson(text) ?: return false

        plans.clear()
        plans.addAll(backup.plans)
        records.clear()
        records.addAll(backup.records)
        exchangeRecords.clear()
        exchangeRecords.addAll(backup.exchangeRecords)
        emergencyExitRecords.clear()
        emergencyExitRecords.addAll(backup.emergencyExitRecords)
        pauseRecords.clear()
        pauseRecords.addAll(backup.pauseRecords)
        ownedGoodIds.clear()
        ownedGoodIds.addAll(backup.ownedGoodIds)
        whitelistApps.clear()
        whitelistApps.addAll(backup.whitelistApps)

        todayFocusMinutes.value = backup.todayFocusMinutes
        totalFocusMinutes.value = backup.totalFocusMinutes
        coinBalance.value = backup.coinBalance
        dailyGoalMinutes.value = backup.dailyGoalMinutes.coerceIn(1, 1440)
        currentFocusDate.value = backup.currentFocusDate
        currentStreakDays.value = backup.currentStreakDays
        bestStreakDays.value = backup.bestStreakDays
        lastGoalCompletedDate.value = backup.lastGoalCompletedDate
        emergencyPassword.value = backup.emergencyPassword
        rewardCoinsPerCycle.value = backup.rewardCoinsPerCycle.coerceIn(1, 100)
        dailyGoalBonusCoins.value = backup.dailyGoalBonusCoins.coerceIn(0, 500)
        streakBonusCoins.value = backup.streakBonusCoins.coerceIn(0, 200)
        notificationsEnabled.value = backup.notificationsEnabled
        alarmReminderEnabled.value = backup.alarmReminderEnabled
        pauseOnLeaveEnabled.value = backup.pauseOnLeaveEnabled
        alarmSoundEnabled.value = backup.alarmSoundEnabled
        alarmVibrationEnabled.value = backup.alarmVibrationEnabled
        alarmDurationSeconds.value = backup.alarmDurationSeconds.coerceIn(15, 60)
        themeMode.value = ThemeMode.normalize(backup.themeMode)
        focusSessionState.value = backup.focusSessionState
        runningPlan.value = backup.focusSessionState?.toPlan()
        if (backup.focusSessionState != null) {
            currentPage.value = AppPage.Focus
        }

        saveAllData(context)
        return true
    }

    fun startFocusSession(context: Context, plan: Plan) {
        val now = System.currentTimeMillis()
        focusSessionState.value = FocusSessionState(
            planId = plan.id,
            planName = plan.name,
            focusMinutes = plan.focusMinutes,
            restMinutes = plan.restMinutes,
            cycleCount = plan.cycleCount,
            currentCycle = 1,
            stage = FocusSessionStage.Focus,
            remainingSeconds = plan.focusMinutes * 60,
            isPaused = false,
            pauseReason = "",
            lastUpdatedEpochMillis = now,
            leavePausedAtEpochMillis = 0L
        )
        runningPlan.value = plan
        currentPage.value = AppPage.Focus
        saveAllData(context)
    }

    fun advanceCurrentFocusSession(context: Context): FocusStageEvent? {
        val session = focusSessionState.value ?: return null
        val result = advanceFocusSessionState(session, System.currentTimeMillis())
        if (result.session != session) {
            focusSessionState.value = result.session
            runningPlan.value = result.session.toPlan()
            saveAllData(context)
        }
        return result.event
    }

    fun beginRest(context: Context) {
        val session = focusSessionState.value ?: return
        if (session.stage != FocusSessionStage.WaitingRest) return
        updateSession(
            context,
            session.copy(
                stage = FocusSessionStage.Rest,
                remainingSeconds = session.restMinutes * 60,
                isPaused = false,
                pauseReason = "",
                lastUpdatedEpochMillis = System.currentTimeMillis(),
                leavePausedAtEpochMillis = 0L
            )
        )
    }

    fun beginNextCycle(context: Context) {
        val session = focusSessionState.value ?: return
        if (session.stage != FocusSessionStage.WaitingNext) return
        updateSession(
            context,
            session.copy(
                currentCycle = (session.currentCycle + 1).coerceAtMost(session.cycleCount),
                stage = FocusSessionStage.Focus,
                remainingSeconds = session.focusMinutes * 60,
                isPaused = false,
                pauseReason = "",
                lastUpdatedEpochMillis = System.currentTimeMillis(),
                leavePausedAtEpochMillis = 0L
            )
        )
    }

    fun pauseFocusSession(context: Context, reason: String) {
        val session = focusSessionState.value ?: return
        if (session.isPaused || session.stage !in listOf(FocusSessionStage.Focus, FocusSessionStage.Rest)) return
        val now = System.currentTimeMillis()
        updateSession(
            context,
            session.copy(
                isPaused = true,
                pauseReason = reason,
                lastUpdatedEpochMillis = now,
                leavePausedAtEpochMillis = if (reason == LeavePauseReason) now else 0L
            )
        )
    }

    fun resumeFocusSession(context: Context) {
        val session = focusSessionState.value ?: return
        if (!session.isPaused || session.stage !in listOf(FocusSessionStage.Focus, FocusSessionStage.Rest)) return
        val now = System.currentTimeMillis()
        val durationSeconds = ((now - session.lastUpdatedEpochMillis) / 1000L).coerceAtLeast(0L).toInt()
        if (session.pauseReason == ManualPauseReason || session.pauseReason == LeavePauseReason) {
            pauseRecords.add(
                PauseRecord(
                    id = (pauseRecords.maxOfOrNull { it.id } ?: 0) + 1,
                    dateText = currentDateText(),
                    planName = session.planName,
                    reason = session.pauseReason,
                    pausedAtEpochMillis = session.lastUpdatedEpochMillis,
                    resumedAtEpochMillis = now,
                    durationSeconds = durationSeconds
                )
            )
        }
        updateSession(
            context,
            session.copy(
                isPaused = false,
                pauseReason = "",
                lastUpdatedEpochMillis = now,
                leavePausedAtEpochMillis = 0L
            )
        )
    }

    fun clearFocusSession(context: Context) {
        focusSessionState.value = null
        runningPlan.value = null
        saveAllData(context)
    }

    private fun updateSession(context: Context, session: FocusSessionState) {
        focusSessionState.value = session
        runningPlan.value = session.toPlan()
        saveAllData(context)
    }

    private fun FocusSessionState.toPlan(): Plan {
        return Plan(planId, planName, focusMinutes, restMinutes, cycleCount)
    }

    companion object {
        const val ManualPauseReason = "手动暂停"
        const val LeavePauseReason = "离开应用"
    }
}
