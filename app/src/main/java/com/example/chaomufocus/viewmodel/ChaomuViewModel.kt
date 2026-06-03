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
    val ownedGoodIds = mutableStateListOf<Int>()
    val whitelistApps = mutableStateListOf<String>()

    val currentPage = mutableStateOf(AppPage.Home)
    val runningPlan = mutableStateOf<Plan?>(null)
    val editingPlan = mutableStateOf<Plan?>(null)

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

    fun saveAllData(context: Context) {
        saveAppData(
            context = context,
            plans = plans,
            records = records,
            exchangeRecords = exchangeRecords,
            emergencyExitRecords = emergencyExitRecords,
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
            pauseOnLeaveEnabled = pauseOnLeaveEnabled.value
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

        val daysAfterLastGoal = daysBetweenDateText(lastGoalCompletedDate.value, todayDate)
        val shouldResetBrokenStreak = daysAfterLastGoal != null && daysAfterLastGoal > 1
        if (shouldResetBrokenStreak) {
            currentStreakDays.value = 0
        }

        var shouldSaveAfterLoading = savedDate == null || savedDate != todayDate || shouldResetBrokenStreak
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
            pauseOnLeaveEnabled = pauseOnLeaveEnabled.value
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

        saveAllData(context)
        return true
    }
}
