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

data class Achievement(
    val title: String,
    val description: String,
    val unlocked: Boolean,
    val progressText: String
)

