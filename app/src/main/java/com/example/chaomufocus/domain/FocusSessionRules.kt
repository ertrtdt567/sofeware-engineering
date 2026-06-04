package com.example.chaomufocus

fun advanceFocusSessionState(
    session: FocusSessionState,
    nowEpochMillis: Long
): FocusSessionAdvanceResult {
    if (session.isPaused || session.stage !in listOf(FocusSessionStage.Focus, FocusSessionStage.Rest)) {
        return FocusSessionAdvanceResult(session, null)
    }

    val elapsedSeconds = ((nowEpochMillis - session.lastUpdatedEpochMillis) / 1000L)
        .coerceAtLeast(0L)
        .toInt()

    if (elapsedSeconds == 0) {
        return FocusSessionAdvanceResult(session, null)
    }

    val remainingSeconds = session.remainingSeconds - elapsedSeconds
    if (remainingSeconds > 0) {
        return FocusSessionAdvanceResult(
            session.copy(
                remainingSeconds = remainingSeconds,
                lastUpdatedEpochMillis = nowEpochMillis
            ),
            null
        )
    }

    return when (session.stage) {
        FocusSessionStage.Focus -> {
            val waitingSession = session.copy(
                stage = FocusSessionStage.WaitingRest,
                remainingSeconds = 0,
                isPaused = true,
                pauseReason = "等待开始休息",
                lastUpdatedEpochMillis = nowEpochMillis,
                leavePausedAtEpochMillis = 0L
            )
            FocusSessionAdvanceResult(
                waitingSession,
                FocusStageEvent("该休息了", "${session.planName} 本轮专注已完成，请开始休息")
            )
        }

        FocusSessionStage.Rest -> {
            val isLastCycle = session.currentCycle >= session.cycleCount
            val waitingSession = session.copy(
                stage = if (isLastCycle) FocusSessionStage.WaitingComplete else FocusSessionStage.WaitingNext,
                remainingSeconds = 0,
                isPaused = true,
                pauseReason = if (isLastCycle) "等待完成计划" else "等待开始下一轮",
                lastUpdatedEpochMillis = nowEpochMillis,
                leavePausedAtEpochMillis = 0L
            )
            FocusSessionAdvanceResult(
                waitingSession,
                if (isLastCycle) {
                    FocusStageEvent("专注计划完成", "${session.planName} 已全部完成")
                } else {
                    FocusStageEvent("下一轮专注开始", "${session.planName} 第 ${session.currentCycle + 1} 轮可以开始")
                }
            )
        }

        else -> FocusSessionAdvanceResult(session.copy(lastUpdatedEpochMillis = nowEpochMillis), null)
    }
}

