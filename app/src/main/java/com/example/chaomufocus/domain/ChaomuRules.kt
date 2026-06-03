package com.example.chaomufocus

fun focusLevelTitle(totalFocusMinutes: Int, completedCount: Int): String {
    return when {
        totalFocusMinutes >= 300 -> "晨昏大师"
        totalFocusMinutes >= 120 -> "深度自律者"
        totalFocusMinutes >= 60 -> "稳定专注者"
        totalFocusMinutes >= 10 -> "专注新芽"
        completedCount > 0 -> "初次启航"
        else -> "刚刚开始"
    }
}

fun buildAchievements(
    totalFocusMinutes: Int,
    completedCount: Int,
    coinBalance: Int,
    planCount: Int,
    whitelistCount: Int,
    ownedGoodCount: Int,
    bestStreakDays: Int
): List<Achievement> {
    return listOf(
        Achievement(
            title = "迈出第一步",
            description = "完成 1 次专注计划",
            unlocked = completedCount >= 1,
            progressText = "${minOf(completedCount, 1)} / 1 次"
        ),
        Achievement(
            title = "十分钟挑战",
            description = "累计专注 10 分钟",
            unlocked = totalFocusMinutes >= 10,
            progressText = "${minOf(totalFocusMinutes, 10)} / 10 分钟"
        ),
        Achievement(
            title = "一小时坚持",
            description = "累计专注 60 分钟",
            unlocked = totalFocusMinutes >= 60,
            progressText = "${minOf(totalFocusMinutes, 60)} / 60 分钟"
        ),
        Achievement(
            title = "五小时沉浸",
            description = "累计专注 300 分钟",
            unlocked = totalFocusMinutes >= 300,
            progressText = "${minOf(totalFocusMinutes, 300)} / 300 分钟"
        ),
        Achievement(
            title = "十小时修炼",
            description = "累计专注 600 分钟",
            unlocked = totalFocusMinutes >= 600,
            progressText = "${minOf(totalFocusMinutes, 600)} / 600 分钟"
        ),
        Achievement(
            title = "稳定输出",
            description = "完成 5 次专注计划",
            unlocked = completedCount >= 5,
            progressText = "${minOf(completedCount, 5)} / 5 次"
        ),
        Achievement(
            title = "节奏成型",
            description = "完成 10 次专注计划",
            unlocked = completedCount >= 10,
            progressText = "${minOf(completedCount, 10)} / 10 次"
        ),
        Achievement(
            title = "计划管理者",
            description = "创建 3 个专注计划",
            unlocked = planCount >= 3,
            progressText = "${minOf(planCount, 3)} / 3 个"
        ),
        Achievement(
            title = "计划库",
            description = "创建 5 个专注计划",
            unlocked = planCount >= 5,
            progressText = "${minOf(planCount, 5)} / 5 个"
        ),
        Achievement(
            title = "安全守护",
            description = "设置 3 个以上白名单应用",
            unlocked = whitelistCount >= 3,
            progressText = "${minOf(whitelistCount, 3)} / 3 个"
        ),
        Achievement(
            title = "白名单熟手",
            description = "设置 5 个以上白名单应用",
            unlocked = whitelistCount >= 5,
            progressText = "${minOf(whitelistCount, 5)} / 5 个"
        ),
        Achievement(
            title = "奖励收藏家",
            description = "兑换 1 个奖励",
            unlocked = ownedGoodCount >= 1,
            progressText = "${minOf(ownedGoodCount, 1)} / 1 个"
        ),
        Achievement(
            title = "奖励陈列柜",
            description = "兑换 3 个奖励",
            unlocked = ownedGoodCount >= 3,
            progressText = "${minOf(ownedGoodCount, 3)} / 3 个"
        ),
        Achievement(
            title = "金币储蓄者",
            description = "金币余额达到 50",
            unlocked = coinBalance >= 50,
            progressText = "${minOf(coinBalance, 50)} / 50 金币"
        ),
        Achievement(
            title = "金币规划师",
            description = "金币余额达到 100",
            unlocked = coinBalance >= 100,
            progressText = "${minOf(coinBalance, 100)} / 100 金币"
        ),
        Achievement(
            title = "连续打卡",
            description = "连续 3 天完成每日目标",
            unlocked = bestStreakDays >= 3,
            progressText = "${minOf(bestStreakDays, 3)} / 3 天"
        ),
        Achievement(
            title = "一周连胜",
            description = "连续 7 天完成每日目标",
            unlocked = bestStreakDays >= 7,
            progressText = "${minOf(bestStreakDays, 7)} / 7 天"
        )
    )
}

