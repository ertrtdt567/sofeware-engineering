package com.example.chaomufocus

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PreferenceStoreTest {
    @Test
    fun legacyPlanFormatStillDecodes() {
        val result = decodePlansWithFormat("1,英语复习,25,5,2|2,数学刷题,40,10,1")

        assertTrue(result.wasLegacy)
        assertEquals(
            listOf(
                Plan(1, "英语复习", 25, 5, 2),
                Plan(2, "数学刷题", 40, 10, 1)
            ),
            result.value
        )
    }

    @Test
    fun jsonPlanFormatPreservesCommaAndPipeInName() {
        val plans = listOf(
            Plan(1, "英语,阅读|听力", 25, 5, 2)
        )

        val encoded = encodePlans(plans)
        val result = decodePlansWithFormat(encoded)

        assertFalse(result.wasLegacy)
        assertEquals(plans, result.value)
    }

    @Test
    fun exchangeRecordsRoundTripThroughJson() {
        val records = listOf(
            ExchangeRecord(1, "2026-06-02", "专注徽章,高级|版", 30),
            ExchangeRecord(2, "2026-06-03", "鼓励音效包", 20)
        )

        val encoded = encodeExchangeRecords(records)
        val result = decodeExchangeRecordsWithFormat(encoded)

        assertFalse(result.wasLegacy)
        assertEquals(records, result.value)
    }

    @Test
    fun emergencyExitRecordsRoundTripThroughJson() {
        val records = listOf(
            EmergencyExitRecord(1, "2026-06-03", "英语,阅读|听力", 1, "用户主动触发紧急退出")
        )

        val encoded = encodeEmergencyExitRecords(records)
        val result = decodeEmergencyExitRecordsWithFormat(encoded)

        assertFalse(result.wasLegacy)
        assertEquals(records, result.value)
    }

    @Test
    fun intAndStringListsUseJsonFormat() {
        assertEquals(listOf(1, 2, 5), decodeIntListWithFormat(encodeIntList(listOf(1, 2, 5))).value)
        assertEquals(
            listOf("电话", "词典,专业版", "WPS|文档"),
            decodeStringListWithFormat(encodeStringList(listOf("电话", "词典,专业版", "WPS|文档"))).value
        )
    }

    @Test
    fun backupJsonContainsVersionAndStructuredSections() {
        val backupJson = buildBackupJson(
            plans = listOf(Plan(1, "英语,阅读|听力", 25, 5, 2)),
            records = listOf(FocusRecord(1, "2026-06-02", "英语,阅读|听力", 50, 20)),
            exchangeRecords = listOf(ExchangeRecord(1, "2026-06-02", "专注徽章", 30)),
            emergencyExitRecords = listOf(EmergencyExitRecord(1, "2026-06-03", "英语,阅读|听力", 1, "用户主动触发紧急退出")),
            pauseRecords = listOf(PauseRecord(1, "2026-06-03", "英语,阅读|听力", "离开应用", 1000L, 4000L, 3)),
            focusSessionState = FocusSessionState(1, "英语,阅读|听力", 25, 5, 2, 1, FocusSessionStage.Focus, 120, false, "", 1000L, 0L),
            ownedGoodIds = listOf(1),
            whitelistApps = listOf("电话", "WPS|文档"),
            todayFocusMinutes = 50,
            totalFocusMinutes = 120,
            coinBalance = 90,
            dailyGoalMinutes = 60,
            currentFocusDate = "2026-06-02",
            currentStreakDays = 2,
            bestStreakDays = 3,
            lastGoalCompletedDate = "2026-06-02",
            emergencyPassword = "123456",
            rewardCoinsPerCycle = 10,
            dailyGoalBonusCoins = 20,
            streakBonusCoins = 5,
            notificationsEnabled = true,
            alarmReminderEnabled = true,
            pauseOnLeaveEnabled = true,
            alarmSoundEnabled = true,
            alarmVibrationEnabled = true,
            alarmDurationSeconds = 30,
            themeMode = ThemeMode.Dark
        )

        assertTrue(backupJson.contains("\"dataVersion\":$CurrentDataVersion"))
        assertTrue(backupJson.contains("\"plans\":["))
        assertTrue(backupJson.contains("\"exchangeRecords\":["))
        assertTrue(backupJson.contains("\"emergencyExitRecords\":["))
        assertTrue(backupJson.contains("\"notificationsEnabled\":true"))
        assertTrue(backupJson.contains("\"alarmReminderEnabled\":true"))
        assertTrue(backupJson.contains("\"pauseOnLeaveEnabled\":true"))
        assertTrue(backupJson.contains("\"pauseRecords\":["))
        assertTrue(backupJson.contains("\"focusSessionState\":{"))
        assertTrue(backupJson.contains("\"alarmDurationSeconds\":30"))
        assertTrue(backupJson.contains("\"themeMode\":\"dark\""))
        assertTrue(backupJson.contains("英语,阅读|听力"))
    }

    @Test
    fun backupJsonParsesBackIntoFullData() {
        val backupJson = buildBackupJson(
            plans = listOf(Plan(1, "英语,阅读|听力", 25, 5, 2)),
            records = listOf(FocusRecord(1, "2026-06-02", "英语,阅读|听力", 50, 35)),
            exchangeRecords = listOf(ExchangeRecord(1, "2026-06-02", "专注徽章", 30)),
            emergencyExitRecords = listOf(EmergencyExitRecord(1, "2026-06-03", "英语,阅读|听力", 1, "用户主动触发紧急退出")),
            pauseRecords = listOf(PauseRecord(1, "2026-06-03", "英语,阅读|听力", "离开应用", 1000L, 4000L, 3)),
            focusSessionState = FocusSessionState(1, "英语,阅读|听力", 25, 5, 2, 1, FocusSessionStage.Focus, 120, false, "", 1000L, 0L),
            ownedGoodIds = listOf(1),
            whitelistApps = listOf("电话", "WPS|文档"),
            todayFocusMinutes = 50,
            totalFocusMinutes = 120,
            coinBalance = 90,
            dailyGoalMinutes = 60,
            currentFocusDate = "2026-06-02",
            currentStreakDays = 2,
            bestStreakDays = 3,
            lastGoalCompletedDate = "2026-06-02",
            emergencyPassword = "123456",
            rewardCoinsPerCycle = 10,
            dailyGoalBonusCoins = 20,
            streakBonusCoins = 5,
            notificationsEnabled = true,
            alarmReminderEnabled = true,
            pauseOnLeaveEnabled = false,
            alarmSoundEnabled = true,
            alarmVibrationEnabled = false,
            alarmDurationSeconds = 60,
            themeMode = ThemeMode.Light
        )

        val backup = parseBackupJson(backupJson)

        assertEquals(1, backup?.plans?.size)
        assertEquals(1, backup?.emergencyExitRecords?.size)
        assertEquals(35, backup?.records?.first()?.rewardCoins)
        assertEquals(20, backup?.dailyGoalBonusCoins)
        assertEquals(5, backup?.streakBonusCoins)
        assertTrue(backup?.notificationsEnabled == true)
        assertTrue(backup?.alarmReminderEnabled == true)
        assertFalse(backup?.pauseOnLeaveEnabled == true)
        assertEquals(1, backup?.pauseRecords?.size)
        assertEquals(FocusSessionStage.Focus, backup?.focusSessionState?.stage)
        assertTrue(backup?.alarmSoundEnabled == true)
        assertFalse(backup?.alarmVibrationEnabled == true)
        assertEquals(60, backup?.alarmDurationSeconds)
        assertEquals(ThemeMode.Light, backup?.themeMode)
    }

    @Test
    fun focusSessionStopsAtWaitingRestAfterFocusEnds() {
        val session = FocusSessionState(1, "英语", 25, 5, 2, 1, FocusSessionStage.Focus, 2, false, "", 1000L, 0L)

        val result = advanceFocusSessionState(session, 4000L)

        assertEquals(FocusSessionStage.WaitingRest, result.session.stage)
        assertEquals(0, result.session.remainingSeconds)
        assertTrue(result.session.isPaused)
        assertEquals("该休息了", result.event?.title)
    }

    @Test
    fun focusSessionStopsAtWaitingNextAfterRestEnds() {
        val session = FocusSessionState(1, "英语", 25, 5, 2, 1, FocusSessionStage.Rest, 2, false, "", 1000L, 0L)

        val result = advanceFocusSessionState(session, 4000L)

        assertEquals(FocusSessionStage.WaitingNext, result.session.stage)
        assertEquals(0, result.session.remainingSeconds)
        assertTrue(result.session.isPaused)
        assertEquals("下一轮专注开始", result.event?.title)
    }

    @Test
    fun pausedSessionDoesNotLoseRemainingTime() {
        val session = FocusSessionState(1, "英语", 25, 5, 2, 1, FocusSessionStage.Focus, 30, true, "离开应用", 1000L, 1000L)

        val result = advanceFocusSessionState(session, 31000L)

        assertEquals(30, result.session.remainingSeconds)
        assertEquals(FocusSessionStage.Focus, result.session.stage)
        assertEquals(null, result.event)
    }
}
