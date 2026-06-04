package com.example.chaomufocus

import android.content.Context

private object PreferenceKeys {
    const val StoreName = "chaomu_data"
    const val DataVersion = "dataVersion"
    const val Plans = "plans"
    const val Records = "records"
    const val ExchangeRecords = "exchangeRecords"
    const val EmergencyExitRecords = "emergencyExitRecords"
    const val PauseRecords = "pauseRecords"
    const val FocusSessionState = "focusSessionState"
    const val OwnedGoodIds = "ownedGoodIds"
    const val WhitelistApps = "whitelistApps"
    const val TodayFocusMinutes = "todayFocusMinutes"
    const val TotalFocusMinutes = "totalFocusMinutes"
    const val CoinBalance = "coinBalance"
    const val DailyGoalMinutes = "dailyGoalMinutes"
    const val CurrentFocusDate = "currentFocusDate"
    const val CurrentStreakDays = "currentStreakDays"
    const val BestStreakDays = "bestStreakDays"
    const val LastGoalCompletedDate = "lastGoalCompletedDate"
    const val EmergencyPassword = "emergencyPassword"
    const val RewardCoinsPerCycle = "rewardCoinsPerCycle"
    const val DailyGoalBonusCoins = "dailyGoalBonusCoins"
    const val StreakBonusCoins = "streakBonusCoins"
    const val NotificationsEnabled = "notificationsEnabled"
    const val AlarmReminderEnabled = "alarmReminderEnabled"
    const val PauseOnLeaveEnabled = "pauseOnLeaveEnabled"
    const val AlarmSoundEnabled = "alarmSoundEnabled"
    const val AlarmVibrationEnabled = "alarmVibrationEnabled"
    const val AlarmDurationSeconds = "alarmDurationSeconds"
    const val ThemeMode = "themeMode"
}

const val CurrentDataVersion = 4

fun saveAppData(
    context: Context,
    plans: List<Plan>,
    records: List<FocusRecord>,
    exchangeRecords: List<ExchangeRecord>,
    emergencyExitRecords: List<EmergencyExitRecord>,
    pauseRecords: List<PauseRecord>,
    focusSessionState: FocusSessionState?,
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
    rewardCoinsPerCycle: Int,
    dailyGoalBonusCoins: Int,
    streakBonusCoins: Int,
    notificationsEnabled: Boolean,
    alarmReminderEnabled: Boolean,
    pauseOnLeaveEnabled: Boolean,
    alarmSoundEnabled: Boolean,
    alarmVibrationEnabled: Boolean,
    alarmDurationSeconds: Int,
    themeMode: String
) {
    context.getSharedPreferences(PreferenceKeys.StoreName, Context.MODE_PRIVATE)
        .edit()
        .putInt(PreferenceKeys.DataVersion, CurrentDataVersion)
        .putString(PreferenceKeys.Plans, encodePlans(plans))
        .putString(PreferenceKeys.Records, encodeFocusRecords(records))
        .putString(PreferenceKeys.ExchangeRecords, encodeExchangeRecords(exchangeRecords))
        .putString(PreferenceKeys.EmergencyExitRecords, encodeEmergencyExitRecords(emergencyExitRecords))
        .putString(PreferenceKeys.PauseRecords, encodePauseRecords(pauseRecords))
        .putString(PreferenceKeys.FocusSessionState, encodeFocusSessionState(focusSessionState))
        .putString(PreferenceKeys.OwnedGoodIds, encodeIntList(ownedGoodIds))
        .putString(PreferenceKeys.WhitelistApps, encodeStringList(whitelistApps))
        .putInt(PreferenceKeys.TodayFocusMinutes, todayFocusMinutes)
        .putInt(PreferenceKeys.TotalFocusMinutes, totalFocusMinutes)
        .putInt(PreferenceKeys.CoinBalance, coinBalance)
        .putInt(PreferenceKeys.DailyGoalMinutes, dailyGoalMinutes)
        .putString(PreferenceKeys.CurrentFocusDate, currentFocusDate)
        .putInt(PreferenceKeys.CurrentStreakDays, currentStreakDays)
        .putInt(PreferenceKeys.BestStreakDays, bestStreakDays)
        .putString(PreferenceKeys.LastGoalCompletedDate, lastGoalCompletedDate)
        .putString(PreferenceKeys.EmergencyPassword, emergencyPassword)
        .putInt(PreferenceKeys.RewardCoinsPerCycle, rewardCoinsPerCycle)
        .putInt(PreferenceKeys.DailyGoalBonusCoins, dailyGoalBonusCoins)
        .putInt(PreferenceKeys.StreakBonusCoins, streakBonusCoins)
        .putBoolean(PreferenceKeys.NotificationsEnabled, notificationsEnabled)
        .putBoolean(PreferenceKeys.AlarmReminderEnabled, alarmReminderEnabled)
        .putBoolean(PreferenceKeys.PauseOnLeaveEnabled, pauseOnLeaveEnabled)
        .putBoolean(PreferenceKeys.AlarmSoundEnabled, alarmSoundEnabled)
        .putBoolean(PreferenceKeys.AlarmVibrationEnabled, alarmVibrationEnabled)
        .putInt(PreferenceKeys.AlarmDurationSeconds, alarmDurationSeconds.coerceIn(15, 60))
        .putString(PreferenceKeys.ThemeMode, ThemeMode.normalize(themeMode))
        .apply()
}

fun loadPlans(context: Context): List<Plan> {
    val preferences = context.getSharedPreferences(PreferenceKeys.StoreName, Context.MODE_PRIVATE)
    val planText = preferences.getString(PreferenceKeys.Plans, "") ?: ""
    val result = decodePlansWithFormat(planText)

    if (result.wasLegacy) {
        preferences.edit()
            .putInt(PreferenceKeys.DataVersion, CurrentDataVersion)
            .putString(PreferenceKeys.Plans, encodePlans(result.value))
            .apply()
    }

    return result.value
}

fun loadRecords(context: Context): List<FocusRecord> {
    val preferences = context.getSharedPreferences(PreferenceKeys.StoreName, Context.MODE_PRIVATE)
    val recordText = preferences.getString(PreferenceKeys.Records, "") ?: ""
    val result = decodeFocusRecordsWithFormat(recordText)

    if (result.wasLegacy) {
        preferences.edit()
            .putInt(PreferenceKeys.DataVersion, CurrentDataVersion)
            .putString(PreferenceKeys.Records, encodeFocusRecords(result.value))
            .apply()
    }

    return result.value
}

fun loadOwnedGoodIds(context: Context): List<Int> {
    val preferences = context.getSharedPreferences(PreferenceKeys.StoreName, Context.MODE_PRIVATE)
    val ownedGoodText = preferences.getString(PreferenceKeys.OwnedGoodIds, "") ?: ""
    val result = decodeIntListWithFormat(ownedGoodText)

    if (result.wasLegacy) {
        preferences.edit()
            .putInt(PreferenceKeys.DataVersion, CurrentDataVersion)
            .putString(PreferenceKeys.OwnedGoodIds, encodeIntList(result.value))
            .apply()
    }

    return result.value
}

fun loadExchangeRecords(context: Context): List<ExchangeRecord> {
    val preferences = context.getSharedPreferences(PreferenceKeys.StoreName, Context.MODE_PRIVATE)
    val exchangeRecordText = preferences.getString(PreferenceKeys.ExchangeRecords, "") ?: ""
    val result = decodeExchangeRecordsWithFormat(exchangeRecordText)

    if (result.wasLegacy) {
        preferences.edit()
            .putInt(PreferenceKeys.DataVersion, CurrentDataVersion)
            .putString(PreferenceKeys.ExchangeRecords, encodeExchangeRecords(result.value))
            .apply()
    }

    return result.value
}

fun loadEmergencyExitRecords(context: Context): List<EmergencyExitRecord> {
    val preferences = context.getSharedPreferences(PreferenceKeys.StoreName, Context.MODE_PRIVATE)
    val emergencyExitRecordText = preferences.getString(PreferenceKeys.EmergencyExitRecords, "") ?: ""
    val result = decodeEmergencyExitRecordsWithFormat(emergencyExitRecordText)

    if (result.wasLegacy) {
        preferences.edit()
            .putInt(PreferenceKeys.DataVersion, CurrentDataVersion)
            .putString(PreferenceKeys.EmergencyExitRecords, encodeEmergencyExitRecords(result.value))
            .apply()
    }

    return result.value
}

fun loadPauseRecords(context: Context): List<PauseRecord> {
    val preferences = context.getSharedPreferences(PreferenceKeys.StoreName, Context.MODE_PRIVATE)
    val pauseRecordText = preferences.getString(PreferenceKeys.PauseRecords, "") ?: ""
    return decodePauseRecordsWithFormat(pauseRecordText).value
}

fun loadFocusSessionState(context: Context): FocusSessionState? {
    val preferences = context.getSharedPreferences(PreferenceKeys.StoreName, Context.MODE_PRIVATE)
    val sessionText = preferences.getString(PreferenceKeys.FocusSessionState, "") ?: ""
    return decodeFocusSessionState(sessionText)
}

fun loadWhitelistApps(context: Context): List<String> {
    val preferences = context.getSharedPreferences(PreferenceKeys.StoreName, Context.MODE_PRIVATE)
    val whitelistText = preferences.getString(PreferenceKeys.WhitelistApps, "") ?: ""

    if (whitelistText.isBlank()) {
        return listOf("电话", "短信")
    }

    val result = decodeStringListWithFormat(whitelistText)

    if (result.wasLegacy) {
        preferences.edit()
            .putInt(PreferenceKeys.DataVersion, CurrentDataVersion)
            .putString(PreferenceKeys.WhitelistApps, encodeStringList(result.value))
            .apply()
    }

    return result.value.ifEmpty { listOf("电话", "短信") }
}

fun buildBackupJson(
    plans: List<Plan>,
    records: List<FocusRecord>,
    exchangeRecords: List<ExchangeRecord>,
    emergencyExitRecords: List<EmergencyExitRecord>,
    pauseRecords: List<PauseRecord>,
    focusSessionState: FocusSessionState?,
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
    rewardCoinsPerCycle: Int,
    dailyGoalBonusCoins: Int,
    streakBonusCoins: Int,
    notificationsEnabled: Boolean,
    alarmReminderEnabled: Boolean,
    pauseOnLeaveEnabled: Boolean,
    alarmSoundEnabled: Boolean,
    alarmVibrationEnabled: Boolean,
    alarmDurationSeconds: Int,
    themeMode: String
): String {
    return buildObjectJson(
        "dataVersion" to CurrentDataVersion.toString(),
        "plans" to encodePlans(plans),
        "records" to encodeFocusRecords(records),
        "exchangeRecords" to encodeExchangeRecords(exchangeRecords),
        "emergencyExitRecords" to encodeEmergencyExitRecords(emergencyExitRecords),
        "pauseRecords" to encodePauseRecords(pauseRecords),
        "focusSessionState" to encodeFocusSessionState(focusSessionState),
        "ownedGoodIds" to encodeIntList(ownedGoodIds),
        "whitelistApps" to encodeStringList(whitelistApps),
        "todayFocusMinutes" to todayFocusMinutes.toString(),
        "totalFocusMinutes" to totalFocusMinutes.toString(),
        "coinBalance" to coinBalance.toString(),
        "dailyGoalMinutes" to dailyGoalMinutes.toString(),
        "currentFocusDate" to quoteJson(currentFocusDate),
        "currentStreakDays" to currentStreakDays.toString(),
        "bestStreakDays" to bestStreakDays.toString(),
        "lastGoalCompletedDate" to quoteJson(lastGoalCompletedDate),
        "emergencyPassword" to quoteJson(emergencyPassword),
        "rewardCoinsPerCycle" to rewardCoinsPerCycle.toString(),
        "dailyGoalBonusCoins" to dailyGoalBonusCoins.toString(),
        "streakBonusCoins" to streakBonusCoins.toString(),
        "notificationsEnabled" to notificationsEnabled.toString(),
        "alarmReminderEnabled" to alarmReminderEnabled.toString(),
        "pauseOnLeaveEnabled" to pauseOnLeaveEnabled.toString(),
        "alarmSoundEnabled" to alarmSoundEnabled.toString(),
        "alarmVibrationEnabled" to alarmVibrationEnabled.toString(),
        "alarmDurationSeconds" to alarmDurationSeconds.coerceIn(15, 60).toString(),
        "themeMode" to quoteJson(ThemeMode.normalize(themeMode))
    )
}

fun parseBackupJson(text: String): ChaomuBackupData? {
    if (!looksLikeJson(text)) return null
    val fields = parseJsonObject(text)
    if (fields.isEmpty()) return null

    return ChaomuBackupData(
        plans = fields["plans"]?.let(::decodePlansJson) ?: emptyList(),
        records = fields["records"]?.let(::decodeFocusRecordsJson) ?: emptyList(),
        exchangeRecords = fields["exchangeRecords"]?.let(::decodeExchangeRecordsJson) ?: emptyList(),
        emergencyExitRecords = fields["emergencyExitRecords"]?.let(::decodeEmergencyExitRecordsJson) ?: emptyList(),
        pauseRecords = fields["pauseRecords"]?.let(::decodePauseRecordsJson) ?: emptyList(),
        focusSessionState = fields["focusSessionState"]?.let(::decodeFocusSessionState),
        ownedGoodIds = fields["ownedGoodIds"]?.let { parseJsonArray(it).mapNotNull { value -> value.toIntOrNull() } } ?: emptyList(),
        whitelistApps = fields["whitelistApps"]?.let { parseJsonArray(it).map(::unquoteJson) } ?: listOf("电话", "短信"),
        todayFocusMinutes = fields["todayFocusMinutes"]?.toIntOrNull() ?: 0,
        totalFocusMinutes = fields["totalFocusMinutes"]?.toIntOrNull() ?: 0,
        coinBalance = fields["coinBalance"]?.toIntOrNull() ?: 0,
        dailyGoalMinutes = fields["dailyGoalMinutes"]?.toIntOrNull() ?: 60,
        currentFocusDate = fields["currentFocusDate"]?.let(::unquoteJson) ?: currentDateText(),
        currentStreakDays = fields["currentStreakDays"]?.toIntOrNull() ?: 0,
        bestStreakDays = fields["bestStreakDays"]?.toIntOrNull() ?: 0,
        lastGoalCompletedDate = fields["lastGoalCompletedDate"]?.let(::unquoteJson) ?: "",
        emergencyPassword = fields["emergencyPassword"]?.let(::unquoteJson) ?: "",
        rewardCoinsPerCycle = fields["rewardCoinsPerCycle"]?.toIntOrNull() ?: 10,
        dailyGoalBonusCoins = fields["dailyGoalBonusCoins"]?.toIntOrNull() ?: 20,
        streakBonusCoins = fields["streakBonusCoins"]?.toIntOrNull() ?: 5,
        notificationsEnabled = fields["notificationsEnabled"]?.toBooleanStrictOrNull() ?: false,
        alarmReminderEnabled = fields["alarmReminderEnabled"]?.toBooleanStrictOrNull() ?: false,
        pauseOnLeaveEnabled = fields["pauseOnLeaveEnabled"]?.toBooleanStrictOrNull() ?: true,
        alarmSoundEnabled = fields["alarmSoundEnabled"]?.toBooleanStrictOrNull() ?: true,
        alarmVibrationEnabled = fields["alarmVibrationEnabled"]?.toBooleanStrictOrNull() ?: true,
        alarmDurationSeconds = fields["alarmDurationSeconds"]?.toIntOrNull()?.coerceIn(15, 60) ?: 30,
        themeMode = ThemeMode.normalize(fields["themeMode"]?.let(::unquoteJson))
    )
}

data class DecodeResult<T>(
    val value: T,
    val wasLegacy: Boolean
)

fun encodePlans(plans: List<Plan>): String {
    return buildArrayJson(
        plans.map { plan ->
            buildObjectJson(
                "id" to plan.id.toString(),
                "name" to quoteJson(plan.name),
                "focusMinutes" to plan.focusMinutes.toString(),
                "restMinutes" to plan.restMinutes.toString(),
                "cycleCount" to plan.cycleCount.toString()
            )
        }
    )
}

fun decodePlansWithFormat(text: String): DecodeResult<List<Plan>> {
    if (text.isBlank()) return DecodeResult(emptyList(), wasLegacy = false)
    if (looksLikeJson(text)) return DecodeResult(decodePlansJson(text), wasLegacy = false)
    return DecodeResult(decodeLegacyPlans(text), wasLegacy = true)
}

fun encodeFocusRecords(records: List<FocusRecord>): String {
    return buildArrayJson(
        records.map { record ->
            buildObjectJson(
                "id" to record.id.toString(),
                "dateText" to quoteJson(record.dateText),
                "planName" to quoteJson(record.planName),
                "focusMinutes" to record.focusMinutes.toString(),
                "rewardCoins" to record.rewardCoins.toString()
            )
        }
    )
}

fun decodeFocusRecordsWithFormat(text: String): DecodeResult<List<FocusRecord>> {
    if (text.isBlank()) return DecodeResult(emptyList(), wasLegacy = false)
    if (looksLikeJson(text)) return DecodeResult(decodeFocusRecordsJson(text), wasLegacy = false)
    return DecodeResult(decodeLegacyFocusRecords(text), wasLegacy = true)
}

fun encodeExchangeRecords(records: List<ExchangeRecord>): String {
    return buildArrayJson(
        records.map { record ->
            buildObjectJson(
                "id" to record.id.toString(),
                "dateText" to quoteJson(record.dateText),
                "goodName" to quoteJson(record.goodName),
                "costCoins" to record.costCoins.toString()
            )
        }
    )
}

fun decodeExchangeRecordsWithFormat(text: String): DecodeResult<List<ExchangeRecord>> {
    if (text.isBlank()) return DecodeResult(emptyList(), wasLegacy = false)
    if (looksLikeJson(text)) return DecodeResult(decodeExchangeRecordsJson(text), wasLegacy = false)
    return DecodeResult(decodeLegacyExchangeRecords(text), wasLegacy = true)
}

fun encodeEmergencyExitRecords(records: List<EmergencyExitRecord>): String {
    return buildArrayJson(
        records.map { record ->
            buildObjectJson(
                "id" to record.id.toString(),
                "dateText" to quoteJson(record.dateText),
                "planName" to quoteJson(record.planName),
                "completedCycles" to record.completedCycles.toString(),
                "reason" to quoteJson(record.reason)
            )
        }
    )
}

fun decodeEmergencyExitRecordsWithFormat(text: String): DecodeResult<List<EmergencyExitRecord>> {
    if (text.isBlank()) return DecodeResult(emptyList(), wasLegacy = false)
    if (looksLikeJson(text)) return DecodeResult(decodeEmergencyExitRecordsJson(text), wasLegacy = false)
    return DecodeResult(decodeLegacyEmergencyExitRecords(text), wasLegacy = true)
}

fun encodePauseRecords(records: List<PauseRecord>): String {
    return buildArrayJson(
        records.map { record ->
            buildObjectJson(
                "id" to record.id.toString(),
                "dateText" to quoteJson(record.dateText),
                "planName" to quoteJson(record.planName),
                "reason" to quoteJson(record.reason),
                "pausedAtEpochMillis" to record.pausedAtEpochMillis.toString(),
                "resumedAtEpochMillis" to record.resumedAtEpochMillis.toString(),
                "durationSeconds" to record.durationSeconds.toString()
            )
        }
    )
}

fun decodePauseRecordsWithFormat(text: String): DecodeResult<List<PauseRecord>> {
    if (text.isBlank()) return DecodeResult(emptyList(), wasLegacy = false)
    if (looksLikeJson(text)) return DecodeResult(decodePauseRecordsJson(text), wasLegacy = false)
    return DecodeResult(emptyList(), wasLegacy = true)
}

fun encodeFocusSessionState(session: FocusSessionState?): String {
    if (session == null) return "null"
    return buildObjectJson(
        "planId" to session.planId.toString(),
        "planName" to quoteJson(session.planName),
        "focusMinutes" to session.focusMinutes.toString(),
        "restMinutes" to session.restMinutes.toString(),
        "cycleCount" to session.cycleCount.toString(),
        "currentCycle" to session.currentCycle.toString(),
        "stage" to quoteJson(session.stage),
        "remainingSeconds" to session.remainingSeconds.toString(),
        "isPaused" to session.isPaused.toString(),
        "pauseReason" to quoteJson(session.pauseReason),
        "lastUpdatedEpochMillis" to session.lastUpdatedEpochMillis.toString(),
        "leavePausedAtEpochMillis" to session.leavePausedAtEpochMillis.toString()
    )
}

fun decodeFocusSessionState(text: String): FocusSessionState? {
    if (text.isBlank() || text.trim() == "null" || !looksLikeJson(text)) return null
    val fields = parseJsonObject(text)
    val planId = fields["planId"]?.toIntOrNull()
    val planName = fields["planName"]?.let(::unquoteJson)
    val focusMinutes = fields["focusMinutes"]?.toIntOrNull()
    val restMinutes = fields["restMinutes"]?.toIntOrNull()
    val cycleCount = fields["cycleCount"]?.toIntOrNull()
    val currentCycle = fields["currentCycle"]?.toIntOrNull()
    val stage = fields["stage"]?.let(::unquoteJson)
    val remainingSeconds = fields["remainingSeconds"]?.toIntOrNull()
    val isPaused = fields["isPaused"]?.toBooleanStrictOrNull()
    val pauseReason = fields["pauseReason"]?.let(::unquoteJson)
    val lastUpdatedEpochMillis = fields["lastUpdatedEpochMillis"]?.toLongOrNull()
    val leavePausedAtEpochMillis = fields["leavePausedAtEpochMillis"]?.toLongOrNull() ?: 0L

    return if (
        planId != null &&
        planName != null &&
        focusMinutes != null &&
        restMinutes != null &&
        cycleCount != null &&
        currentCycle != null &&
        stage != null &&
        remainingSeconds != null &&
        isPaused != null &&
        pauseReason != null &&
        lastUpdatedEpochMillis != null
    ) {
        FocusSessionState(
            planId = planId,
            planName = planName,
            focusMinutes = focusMinutes,
            restMinutes = restMinutes,
            cycleCount = cycleCount,
            currentCycle = currentCycle.coerceIn(1, cycleCount.coerceAtLeast(1)),
            stage = stage,
            remainingSeconds = remainingSeconds.coerceAtLeast(0),
            isPaused = isPaused,
            pauseReason = pauseReason,
            lastUpdatedEpochMillis = lastUpdatedEpochMillis,
            leavePausedAtEpochMillis = leavePausedAtEpochMillis
        )
    } else null
}

fun encodeIntList(values: List<Int>): String {
    return buildArrayJson(values.map { it.toString() })
}

fun decodeIntListWithFormat(text: String): DecodeResult<List<Int>> {
    if (text.isBlank()) return DecodeResult(emptyList(), wasLegacy = false)
    if (looksLikeJson(text)) return DecodeResult(parseJsonArray(text).mapNotNull { it.toIntOrNull() }, wasLegacy = false)
    return DecodeResult(text.split(",").mapNotNull { it.toIntOrNull() }, wasLegacy = true)
}

fun encodeStringList(values: List<String>): String {
    return buildArrayJson(values.map { quoteJson(it) })
}

fun decodeStringListWithFormat(text: String): DecodeResult<List<String>> {
    if (text.isBlank()) return DecodeResult(emptyList(), wasLegacy = false)
    if (looksLikeJson(text)) return DecodeResult(parseJsonArray(text).map { unquoteJson(it) }, wasLegacy = false)
    return DecodeResult(text.split(",").filter { it.isNotBlank() }, wasLegacy = true)
}

private fun decodePlansJson(text: String): List<Plan> {
    return parseJsonArray(text).mapNotNull { item ->
        val fields = parseJsonObject(item)
        val id = fields["id"]?.toIntOrNull()
        val focusMinutes = fields["focusMinutes"]?.toIntOrNull()
        val restMinutes = fields["restMinutes"]?.toIntOrNull()
        val cycleCount = fields["cycleCount"]?.toIntOrNull()
        val name = fields["name"]?.let(::unquoteJson)

        if (id != null && name != null && focusMinutes != null && restMinutes != null && cycleCount != null) {
            Plan(id, name, focusMinutes, restMinutes, cycleCount)
        } else null
    }
}

private fun decodeFocusRecordsJson(text: String): List<FocusRecord> {
    return parseJsonArray(text).mapNotNull { item ->
        val fields = parseJsonObject(item)
        val id = fields["id"]?.toIntOrNull()
        val focusMinutes = fields["focusMinutes"]?.toIntOrNull()
        val rewardCoins = fields["rewardCoins"]?.toIntOrNull()
        val dateText = fields["dateText"]?.let(::unquoteJson)
        val planName = fields["planName"]?.let(::unquoteJson)

        if (id != null && dateText != null && planName != null && focusMinutes != null && rewardCoins != null) {
            FocusRecord(id, dateText, planName, focusMinutes, rewardCoins)
        } else null
    }
}

private fun decodeExchangeRecordsJson(text: String): List<ExchangeRecord> {
    return parseJsonArray(text).mapNotNull { item ->
        val fields = parseJsonObject(item)
        val id = fields["id"]?.toIntOrNull()
        val costCoins = fields["costCoins"]?.toIntOrNull()
        val dateText = fields["dateText"]?.let(::unquoteJson)
        val goodName = fields["goodName"]?.let(::unquoteJson)

        if (id != null && dateText != null && goodName != null && costCoins != null) {
            ExchangeRecord(id, dateText, goodName, costCoins)
        } else null
    }
}

private fun decodeEmergencyExitRecordsJson(text: String): List<EmergencyExitRecord> {
    return parseJsonArray(text).mapNotNull { item ->
        val fields = parseJsonObject(item)
        val id = fields["id"]?.toIntOrNull()
        val completedCycles = fields["completedCycles"]?.toIntOrNull()
        val dateText = fields["dateText"]?.let(::unquoteJson)
        val planName = fields["planName"]?.let(::unquoteJson)
        val reason = fields["reason"]?.let(::unquoteJson)

        if (id != null && dateText != null && planName != null && completedCycles != null && reason != null) {
            EmergencyExitRecord(id, dateText, planName, completedCycles, reason)
        } else null
    }
}

private fun decodePauseRecordsJson(text: String): List<PauseRecord> {
    return parseJsonArray(text).mapNotNull { item ->
        val fields = parseJsonObject(item)
        val id = fields["id"]?.toIntOrNull()
        val dateText = fields["dateText"]?.let(::unquoteJson)
        val planName = fields["planName"]?.let(::unquoteJson)
        val reason = fields["reason"]?.let(::unquoteJson)
        val pausedAtEpochMillis = fields["pausedAtEpochMillis"]?.toLongOrNull()
        val resumedAtEpochMillis = fields["resumedAtEpochMillis"]?.toLongOrNull()
        val durationSeconds = fields["durationSeconds"]?.toIntOrNull()

        if (
            id != null &&
            dateText != null &&
            planName != null &&
            reason != null &&
            pausedAtEpochMillis != null &&
            resumedAtEpochMillis != null &&
            durationSeconds != null
        ) {
            PauseRecord(id, dateText, planName, reason, pausedAtEpochMillis, resumedAtEpochMillis, durationSeconds)
        } else null
    }
}

private fun decodeLegacyPlans(text: String): List<Plan> {
    return text.split("|").mapNotNull { item ->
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

private fun decodeLegacyFocusRecords(text: String): List<FocusRecord> {
    return text.split("|").mapNotNull { item ->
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

private fun decodeLegacyExchangeRecords(text: String): List<ExchangeRecord> {
    return text.split("|").mapNotNull { item ->
        val parts = item.split(",")
        val id = parts.getOrNull(0)?.toIntOrNull()
        val costCoins = parts.getOrNull(3)?.toIntOrNull()

        if (parts.size == 4 && id != null && costCoins != null) {
            ExchangeRecord(id, parts[1], parts[2], costCoins)
        } else null
    }
}

private fun decodeLegacyEmergencyExitRecords(text: String): List<EmergencyExitRecord> {
    return text.split("|").mapNotNull { item ->
        val parts = item.split(",")
        val id = parts.getOrNull(0)?.toIntOrNull()
        val completedCycles = parts.getOrNull(3)?.toIntOrNull()

        if (parts.size == 5 && id != null && completedCycles != null) {
            EmergencyExitRecord(id, parts[1], parts[2], completedCycles, parts[4])
        } else null
    }
}

private fun looksLikeJson(text: String): Boolean {
    val trimmed = text.trim()
    return trimmed.startsWith("[") || trimmed.startsWith("{")
}

private fun buildArrayJson(values: List<String>): String {
    return values.joinToString(prefix = "[", postfix = "]")
}

private fun buildObjectJson(vararg fields: Pair<String, String>): String {
    return fields.joinToString(prefix = "{", postfix = "}") { (key, value) ->
        "${quoteJson(key)}:$value"
    }
}

private fun quoteJson(value: String): String {
    return buildString {
        append('"')
        value.forEach { char ->
            when (char) {
                '\\' -> append("\\\\")
                '"' -> append("\\\"")
                '\n' -> append("\\n")
                '\r' -> append("\\r")
                '\t' -> append("\\t")
                else -> append(char)
            }
        }
        append('"')
    }
}

private fun unquoteJson(value: String): String {
    val trimmed = value.trim()
    if (trimmed.length < 2 || trimmed.first() != '"' || trimmed.last() != '"') {
        return trimmed
    }

    val content = trimmed.substring(1, trimmed.lastIndex)
    return buildString {
        var index = 0
        while (index < content.length) {
            val char = content[index]
            if (char == '\\' && index + 1 < content.length) {
                val escaped = content[index + 1]
                append(
                    when (escaped) {
                        'n' -> '\n'
                        'r' -> '\r'
                        't' -> '\t'
                        '"' -> '"'
                        '\\' -> '\\'
                        else -> escaped
                    }
                )
                index += 2
            } else {
                append(char)
                index += 1
            }
        }
    }
}

private fun parseJsonArray(text: String): List<String> {
    val trimmed = text.trim()
    if (trimmed.length < 2 || trimmed.first() != '[' || trimmed.last() != ']') {
        return emptyList()
    }

    val body = trimmed.substring(1, trimmed.lastIndex)
    if (body.isBlank()) return emptyList()

    return splitTopLevel(body)
}

private fun parseJsonObject(text: String): Map<String, String> {
    val trimmed = text.trim()
    if (trimmed.length < 2 || trimmed.first() != '{' || trimmed.last() != '}') {
        return emptyMap()
    }

    val body = trimmed.substring(1, trimmed.lastIndex)
    if (body.isBlank()) return emptyMap()

    return splitTopLevel(body).mapNotNull { field ->
        val separatorIndex = field.indexOfTopLevelColon()
        if (separatorIndex < 0) return@mapNotNull null

        val key = unquoteJson(field.substring(0, separatorIndex))
        val value = field.substring(separatorIndex + 1)
        key to value
    }.toMap()
}

private fun splitTopLevel(text: String): List<String> {
    val result = mutableListOf<String>()
    var start = 0
    var depth = 0
    var inString = false
    var escaped = false

    text.forEachIndexed { index, char ->
        when {
            escaped -> escaped = false
            char == '\\' && inString -> escaped = true
            char == '"' -> inString = !inString
            !inString && (char == '[' || char == '{') -> depth += 1
            !inString && (char == ']' || char == '}') -> depth -= 1
            !inString && char == ',' && depth == 0 -> {
                result += text.substring(start, index).trim()
                start = index + 1
            }
        }
    }

    result += text.substring(start).trim()
    return result.filter { it.isNotEmpty() }
}

private fun String.indexOfTopLevelColon(): Int {
    var inString = false
    var escaped = false

    forEachIndexed { index, char ->
        when {
            escaped -> escaped = false
            char == '\\' && inString -> escaped = true
            char == '"' -> inString = !inString
            !inString && char == ':' -> return index
        }
    }

    return -1
}
