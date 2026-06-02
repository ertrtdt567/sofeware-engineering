package com.example.chaomufocus

import android.content.Context

fun saveAppData(
    context: Context,
    plans: List<Plan>,
    records: List<FocusRecord>,
    exchangeRecords: List<ExchangeRecord>,
    ownedGoodIds: List<Int>,
    whitelistApps: List<String>,
    todayFocusMinutes: Int,
    totalFocusMinutes: Int,
    coinBalance: Int,
    dailyGoalMinutes: Int,
    currentFocusDate: String,
    currentStreakDays: Int,
    bestStreakDays: Int,
    lastGoalCompletedDate: String,
    emergencyPassword: String,
    rewardCoinsPerCycle: Int
) {
    val planText = plans.joinToString("|") { plan ->
        "${plan.id},${plan.name},${plan.focusMinutes},${plan.restMinutes},${plan.cycleCount}"
    }

    val recordText = records.joinToString("|") { record ->
        "${record.id},${record.dateText},${record.planName},${record.focusMinutes},${record.rewardCoins}"
    }

    val exchangeRecordText = exchangeRecords.joinToString("|") { record ->
        "${record.id},${record.dateText},${record.goodName},${record.costCoins}"
    }

    val ownedGoodText = ownedGoodIds.joinToString(",")
    val whitelistText = whitelistApps.joinToString(",")

    context.getSharedPreferences("chaomu_data", Context.MODE_PRIVATE)
        .edit()
        .putString("plans", planText)
        .putString("records", recordText)
        .putString("exchangeRecords", exchangeRecordText)
        .putString("ownedGoodIds", ownedGoodText)
        .putString("whitelistApps", whitelistText)
        .putInt("todayFocusMinutes", todayFocusMinutes)
        .putInt("totalFocusMinutes", totalFocusMinutes)
        .putInt("coinBalance", coinBalance)
        .putInt("dailyGoalMinutes", dailyGoalMinutes)
        .putString("currentFocusDate", currentFocusDate)
        .putInt("currentStreakDays", currentStreakDays)
        .putInt("bestStreakDays", bestStreakDays)
        .putString("lastGoalCompletedDate", lastGoalCompletedDate)
        .putString("emergencyPassword", emergencyPassword)
        .putInt("rewardCoinsPerCycle", rewardCoinsPerCycle)
        .apply()
}

fun loadPlans(context: Context): List<Plan> {
    val planText = context.getSharedPreferences("chaomu_data", Context.MODE_PRIVATE)
        .getString("plans", "") ?: ""

    if (planText.isBlank()) return emptyList()

    return planText.split("|").mapNotNull { item ->
        val parts = item.split(",")
        if (parts.size == 5) {
            val id = parts[0].toIntOrNull()
            val focusMinutes = parts[2].toIntOrNull()
            val restMinutes = parts[3].toIntOrNull()
            val cycleCount = parts[4].toIntOrNull()

            if (id != null && focusMinutes != null && restMinutes != null && cycleCount != null) {
                Plan(id, parts[1], focusMinutes, restMinutes, cycleCount)
            } else null
        } else null
    }
}

fun loadRecords(context: Context): List<FocusRecord> {
    val recordText = context.getSharedPreferences("chaomu_data", Context.MODE_PRIVATE)
        .getString("records", "") ?: ""

    if (recordText.isBlank()) return emptyList()

    return recordText.split("|").mapNotNull { item ->
        val parts = item.split(",")
        when (parts.size) {
            4 -> {
                val id = parts[0].toIntOrNull()
                val focusMinutes = parts[2].toIntOrNull()
                val rewardCoins = parts[3].toIntOrNull()

                if (id != null && focusMinutes != null && rewardCoins != null) {
                    FocusRecord(id, "历史记录", parts[1], focusMinutes, rewardCoins)
                } else null
            }

            5 -> {
                val id = parts[0].toIntOrNull()
                val focusMinutes = parts[3].toIntOrNull()
                val rewardCoins = parts[4].toIntOrNull()

                if (id != null && focusMinutes != null && rewardCoins != null) {
                    FocusRecord(id, parts[1], parts[2], focusMinutes, rewardCoins)
                } else null
            }

            else -> null
        }
    }
}

fun loadOwnedGoodIds(context: Context): List<Int> {
    val ownedGoodText = context.getSharedPreferences("chaomu_data", Context.MODE_PRIVATE)
        .getString("ownedGoodIds", "") ?: ""

    if (ownedGoodText.isBlank()) return emptyList()

    return ownedGoodText.split(",").mapNotNull { it.toIntOrNull() }
}

fun loadExchangeRecords(context: Context): List<ExchangeRecord> {
    val exchangeRecordText = context.getSharedPreferences("chaomu_data", Context.MODE_PRIVATE)
        .getString("exchangeRecords", "") ?: ""

    if (exchangeRecordText.isBlank()) return emptyList()

    return exchangeRecordText.split("|").mapNotNull { item ->
        val parts = item.split(",")
        val id = parts.getOrNull(0)?.toIntOrNull()
        val costCoins = parts.getOrNull(3)?.toIntOrNull()

        if (parts.size == 4 && id != null && costCoins != null) {
            ExchangeRecord(id, parts[1], parts[2], costCoins)
        } else null
    }
}

fun loadWhitelistApps(context: Context): List<String> {
    val whitelistText = context.getSharedPreferences("chaomu_data", Context.MODE_PRIVATE)
        .getString("whitelistApps", "") ?: ""

    if (whitelistText.isBlank()) {
        return listOf("电话", "短信")
    }

    return whitelistText.split(",").filter { it.isNotBlank() }
}

