package com.example.chaomufocus

data class Plan(
    val id: Int,
    val name: String,
    val focusMinutes: Int,
    val restMinutes: Int,
    val cycleCount: Int
)

data class PlanTemplate(
    val name: String,
    val description: String,
    val focusMinutes: Int,
    val restMinutes: Int,
    val cycleCount: Int
)

data class ExchangeGood(
    val id: Int,
    val name: String,
    val description: String,
    val price: Int
)

data class FocusRecord(
    val id: Int,
    val dateText: String,
    val planName: String,
    val focusMinutes: Int,
    val rewardCoins: Int
)

data class ExchangeRecord(
    val id: Int,
    val dateText: String,
    val goodName: String,
    val costCoins: Int
)

data class EmergencyExitRecord(
    val id: Int,
    val dateText: String,
    val planName: String,
    val completedCycles: Int,
    val reason: String
)

data class Achievement(
    val title: String,
    val description: String,
    val unlocked: Boolean,
    val progressText: String
)

data class ChaomuBackupData(
    val plans: List<Plan>,
    val records: List<FocusRecord>,
    val exchangeRecords: List<ExchangeRecord>,
    val emergencyExitRecords: List<EmergencyExitRecord>,
    val ownedGoodIds: List<Int>,
    val whitelistApps: List<String>,
    val todayFocusMinutes: Int,
    val totalFocusMinutes: Int,
    val coinBalance: Int,
    val dailyGoalMinutes: Int,
    val currentFocusDate: String,
    val currentStreakDays: Int,
    val bestStreakDays: Int,
    val lastGoalCompletedDate: String,
    val emergencyPassword: String,
    val rewardCoinsPerCycle: Int,
    val dailyGoalBonusCoins: Int,
    val streakBonusCoins: Int,
    val notificationsEnabled: Boolean,
    val alarmReminderEnabled: Boolean,
    val pauseOnLeaveEnabled: Boolean
)

