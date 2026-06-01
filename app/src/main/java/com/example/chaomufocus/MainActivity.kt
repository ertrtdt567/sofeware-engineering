package com.example.chaomufocus

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.chaomufocus.ui.theme.ChaomuFocusTheme
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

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

data class Achievement(
    val title: String,
    val description: String,
    val unlocked: Boolean,
    val progressText: String
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            ChaomuFocusTheme {
                ChaomuApp()
            }
        }
    }
}

fun currentDateText(): String {
    return SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
}

fun daysBetweenDateText(startDateText: String, endDateText: String): Long? {
    if (startDateText.isBlank() || endDateText.isBlank()) return null

    return try {
        val format = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val startDate = format.parse(startDateText) ?: return null
        val endDate = format.parse(endDateText) ?: return null
        TimeUnit.MILLISECONDS.toDays(endDate.time - startDate.time)
    } catch (exception: Exception) {
        null
    }
}

fun saveAppData(
    context: Context,
    plans: List<Plan>,
    records: List<FocusRecord>,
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
    emergencyPassword: String
) {
    val planText = plans.joinToString("|") { plan ->
        "${plan.id},${plan.name},${plan.focusMinutes},${plan.restMinutes},${plan.cycleCount}"
    }

    val recordText = records.joinToString("|") { record ->
        "${record.id},${record.dateText},${record.planName},${record.focusMinutes},${record.rewardCoins}"
    }

    val ownedGoodText = ownedGoodIds.joinToString(",")
    val whitelistText = whitelistApps.joinToString(",")

    context.getSharedPreferences("chaomu_data", Context.MODE_PRIVATE)
        .edit()
        .putString("plans", planText)
        .putString("records", recordText)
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

fun loadWhitelistApps(context: Context): List<String> {
    val whitelistText = context.getSharedPreferences("chaomu_data", Context.MODE_PRIVATE)
        .getString("whitelistApps", "") ?: ""

    if (whitelistText.isBlank()) {
        return listOf("电话", "短信")
    }

    return whitelistText.split(",").filter { it.isNotBlank() }
}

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
            title = "计划管理者",
            description = "创建 3 个专注计划",
            unlocked = planCount >= 3,
            progressText = "${minOf(planCount, 3)} / 3 个"
        ),
        Achievement(
            title = "安全守护",
            description = "设置 3 个以上白名单应用",
            unlocked = whitelistCount >= 3,
            progressText = "${minOf(whitelistCount, 3)} / 3 个"
        ),
        Achievement(
            title = "奖励收藏家",
            description = "兑换 1 个奖励",
            unlocked = ownedGoodCount >= 1,
            progressText = "${minOf(ownedGoodCount, 1)} / 1 个"
        ),
        Achievement(
            title = "金币储蓄者",
            description = "金币余额达到 50",
            unlocked = coinBalance >= 50,
            progressText = "${minOf(coinBalance, 50)} / 50 金币"
        ),
        Achievement(
            title = "连续打卡",
            description = "连续 3 天完成每日目标",
            unlocked = bestStreakDays >= 3,
            progressText = "${minOf(bestStreakDays, 3)} / 3 天"
        )
    )
}

@Composable
fun ChaomuApp() {
    val context = LocalContext.current

    val plans = remember { mutableStateListOf<Plan>() }
    val records = remember { mutableStateListOf<FocusRecord>() }
    val ownedGoodIds = remember { mutableStateListOf<Int>() }
    val whitelistApps = remember { mutableStateListOf<String>() }
    val currentPage = remember { mutableStateOf("home") }
    val runningPlan = remember { mutableStateOf<Plan?>(null) }
    val editingPlan = remember { mutableStateOf<Plan?>(null) }
    val todayFocusMinutes = remember { mutableStateOf(0) }
    val totalFocusMinutes = remember { mutableStateOf(0) }
    val coinBalance = remember { mutableStateOf(0) }
    val dailyGoalMinutes = remember { mutableStateOf(60) }
    val currentFocusDate = remember { mutableStateOf(currentDateText()) }
    val currentStreakDays = remember { mutableStateOf(0) }
    val bestStreakDays = remember { mutableStateOf(0) }
    val lastGoalCompletedDate = remember { mutableStateOf("") }
    val lastRewardMessage = remember { mutableStateOf("") }
    val shopMessage = remember { mutableStateOf("") }
    val emergencyPassword = remember { mutableStateOf("") }

    fun saveAllData() {
        saveAppData(
            context = context,
            plans = plans,
            records = records,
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
            emergencyPassword = emergencyPassword.value
        )
    }

    LaunchedEffect(Unit) {
        val preferences = context.getSharedPreferences("chaomu_data", Context.MODE_PRIVATE)

        plans.clear()
        plans.addAll(loadPlans(context))

        records.clear()
        records.addAll(loadRecords(context))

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
            saveAllData()
        }
    }

    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        when (currentPage.value) {
            "home" -> {
                HomeScreen(
                    plans = plans,
                    todayFocusMinutes = todayFocusMinutes.value,
                    totalFocusMinutes = totalFocusMinutes.value,
                    dailyGoalMinutes = dailyGoalMinutes.value,
                    currentStreakDays = currentStreakDays.value,
                    bestStreakDays = bestStreakDays.value,
                    completedFocusCount = records.size,
                    coinBalance = coinBalance.value,
                    ownedGoodCount = ownedGoodIds.size,
                    whitelistCount = whitelistApps.size,
                    lastRewardMessage = lastRewardMessage.value,
                    hasEmergencyPassword = emergencyPassword.value.isNotBlank(),
                    onCreatePlan = {
                        editingPlan.value = null
                        currentPage.value = "edit"
                    },
                    onStartPlan = { plan ->
                        lastRewardMessage.value = ""
                        runningPlan.value = plan
                        currentPage.value = "focus"
                    },
                    onEditPlan = { plan ->
                        editingPlan.value = plan
                        currentPage.value = "edit"
                    },
                    onDeletePlan = { plan ->
                        plans.remove(plan)
                        saveAllData()
                    },
                    onOpenStats = { currentPage.value = "stats" },
                    onOpenSecurity = { currentPage.value = "security" },
                    onOpenTemplates = { currentPage.value = "templates" },
                    onOpenGoalSetting = { currentPage.value = "goal" },
                    onOpenShop = {
                        shopMessage.value = ""
                        currentPage.value = "shop"
                    },
                    onOpenWhitelist = { currentPage.value = "whitelist" },
                    onOpenAchievements = { currentPage.value = "achievements" },
                    modifier = Modifier.padding(innerPadding)
                )
            }

            "edit" -> {
                PlanEditScreen(
                    existingPlan = editingPlan.value,
                    onSave = { planName, focusMinutes, restMinutes, cycleCount ->
                        val planBeingEdited = editingPlan.value

                        if (planBeingEdited == null) {
                            val newPlan = Plan(
                                id = (plans.maxOfOrNull { it.id } ?: 0) + 1,
                                name = planName,
                                focusMinutes = focusMinutes,
                                restMinutes = restMinutes,
                                cycleCount = cycleCount
                            )

                            plans.add(newPlan)
                        } else {
                            val index = plans.indexOfFirst { it.id == planBeingEdited.id }
                            if (index >= 0) {
                                plans[index] = Plan(
                                    id = planBeingEdited.id,
                                    name = planName,
                                    focusMinutes = focusMinutes,
                                    restMinutes = restMinutes,
                                    cycleCount = cycleCount
                                )
                            }
                        }

                        editingPlan.value = null
                        saveAllData()
                        currentPage.value = "home"
                    },
                    onCancel = {
                        editingPlan.value = null
                        currentPage.value = "home"
                    },
                    modifier = Modifier.padding(innerPadding)
                )
            }

            "focus" -> {
                val plan = runningPlan.value
                if (plan != null) {
                    FocusScreen(
                        plan = plan,
                        whitelistApps = whitelistApps,
                        emergencyPassword = emergencyPassword.value,
                        onFinish = { completedMinutes ->
                            val rewardCoins = plan.cycleCount * 10
                            val wasGoalCompletedToday = todayFocusMinutes.value >= dailyGoalMinutes.value

                            todayFocusMinutes.value += completedMinutes
                            totalFocusMinutes.value += completedMinutes
                            coinBalance.value += rewardCoins

                            records.add(
                                FocusRecord(
                                    id = (records.maxOfOrNull { it.id } ?: 0) + 1,
                                    dateText = currentDateText(),
                                    planName = plan.name,
                                    focusMinutes = completedMinutes,
                                    rewardCoins = rewardCoins
                                )
                            )

                            if (!wasGoalCompletedToday && todayFocusMinutes.value >= dailyGoalMinutes.value) {
                                val todayDate = currentDateText()
                                val dayGap = daysBetweenDateText(lastGoalCompletedDate.value, todayDate)

                                currentStreakDays.value = when {
                                    lastGoalCompletedDate.value.isBlank() -> 1
                                    dayGap == 1L -> currentStreakDays.value + 1
                                    dayGap == 0L -> currentStreakDays.value
                                    else -> 1
                                }
                                bestStreakDays.value = maxOf(bestStreakDays.value, currentStreakDays.value)
                                lastGoalCompletedDate.value = todayDate
                                lastRewardMessage.value = "刚刚完成 ${plan.name}，获得 $rewardCoins 金币，今日目标已完成"
                            } else {
                                lastRewardMessage.value = "刚刚完成 ${plan.name}，获得 $rewardCoins 金币"
                            }

                            saveAllData()

                            currentPage.value = "home"
                            runningPlan.value = null
                        },
                        onEmergencyExit = {
                            currentPage.value = "home"
                            runningPlan.value = null
                            lastRewardMessage.value = "本次专注已紧急退出，未发放奖励"
                        },
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }

            "stats" -> {
                StatsScreen(
                    records = records,
                    totalFocusMinutes = totalFocusMinutes.value,
                    coinBalance = coinBalance.value,
                    onBack = { currentPage.value = "home" },
                    modifier = Modifier.padding(innerPadding)
                )
            }

            "security" -> {
                SecurityScreen(
                    currentPassword = emergencyPassword.value,
                    onSavePassword = { newPassword ->
                        emergencyPassword.value = newPassword
                        saveAllData()
                        currentPage.value = "home"
                    },
                    onBack = { currentPage.value = "home" },
                    modifier = Modifier.padding(innerPadding)
                )
            }

            "goal" -> {
                GoalSettingScreen(
                    currentGoalMinutes = dailyGoalMinutes.value,
                    onSaveGoal = { newGoalMinutes ->
                        dailyGoalMinutes.value = newGoalMinutes
                        saveAllData()
                        currentPage.value = "home"
                    },
                    onBack = { currentPage.value = "home" },
                    modifier = Modifier.padding(innerPadding)
                )
            }

            "templates" -> {
                TemplateScreen(
                    onUseTemplate = { template ->
                        val newPlan = Plan(
                            id = (plans.maxOfOrNull { it.id } ?: 0) + 1,
                            name = template.name,
                            focusMinutes = template.focusMinutes,
                            restMinutes = template.restMinutes,
                            cycleCount = template.cycleCount
                        )

                        plans.add(newPlan)
                        lastRewardMessage.value = "已根据模板创建：${template.name}"
                        saveAllData()
                        currentPage.value = "home"
                    },
                    onBack = { currentPage.value = "home" },
                    modifier = Modifier.padding(innerPadding)
                )
            }

            "shop" -> {
                ExchangeShopScreen(
                    coinBalance = coinBalance.value,
                    ownedGoodIds = ownedGoodIds,
                    message = shopMessage.value,
                    onExchange = { good ->
                        when {
                            ownedGoodIds.contains(good.id) -> {
                                shopMessage.value = "你已经兑换过「${good.name}」"
                            }

                            coinBalance.value < good.price -> {
                                shopMessage.value = "金币不足，还需要 ${good.price - coinBalance.value} 金币"
                            }

                            else -> {
                                coinBalance.value -= good.price
                                ownedGoodIds.add(good.id)
                                lastRewardMessage.value = "兑换成功：${good.name}"
                                shopMessage.value = ""
                                saveAllData()
                                currentPage.value = "home"
                            }
                        }
                    },
                    onBack = { currentPage.value = "home" },
                    modifier = Modifier.padding(innerPadding)
                )
            }

            "whitelist" -> {
                WhitelistScreen(
                    selectedApps = whitelistApps,
                    onToggleApp = { appName ->
                        if (appName != "电话" && appName != "短信") {
                            if (whitelistApps.contains(appName)) {
                                whitelistApps.remove(appName)
                            } else {
                                whitelistApps.add(appName)
                            }

                            saveAllData()
                        }
                    },
                    onBack = { currentPage.value = "home" },
                    modifier = Modifier.padding(innerPadding)
                )
            }

            "achievements" -> {
                AchievementScreen(
                    totalFocusMinutes = totalFocusMinutes.value,
                    currentStreakDays = currentStreakDays.value,
                    bestStreakDays = bestStreakDays.value,
                    completedCount = records.size,
                    coinBalance = coinBalance.value,
                    planCount = plans.size,
                    whitelistCount = whitelistApps.size,
                    ownedGoodCount = ownedGoodIds.size,
                    onBack = { currentPage.value = "home" },
                    modifier = Modifier.padding(innerPadding)
                )
            }
        }
    }
}

@Composable
fun HomeScreen(
    plans: List<Plan>,
    todayFocusMinutes: Int,
    totalFocusMinutes: Int,
    dailyGoalMinutes: Int,
    currentStreakDays: Int,
    bestStreakDays: Int,
    completedFocusCount: Int,
    coinBalance: Int,
    ownedGoodCount: Int,
    whitelistCount: Int,
    lastRewardMessage: String,
    hasEmergencyPassword: Boolean,
    onCreatePlan: () -> Unit,
    onStartPlan: (Plan) -> Unit,
    onEditPlan: (Plan) -> Unit,
    onDeletePlan: (Plan) -> Unit,
    onOpenStats: () -> Unit,
    onOpenSecurity: () -> Unit,
    onOpenTemplates: () -> Unit,
    onOpenGoalSetting: () -> Unit,
    onOpenShop: () -> Unit,
    onOpenWhitelist: () -> Unit,
    onOpenAchievements: () -> Unit,
    modifier: Modifier = Modifier
) {
    val goalProgress = if (dailyGoalMinutes <= 0) {
        0f
    } else {
        (todayFocusMinutes.toFloat() / dailyGoalMinutes.toFloat()).coerceIn(0f, 1f)
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        item {
            Text("朝暮专注", fontSize = 30.sp, fontWeight = FontWeight.Bold)

            Spacer(modifier = Modifier.height(24.dp))
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        "当前等级：${focusLevelTitle(totalFocusMinutes, completedFocusCount)}",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text("累计专注", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("$totalFocusMinutes 分钟", fontSize = 28.sp, fontWeight = FontWeight.Bold)

                    Spacer(modifier = Modifier.height(16.dp))

                    Text("今日专注", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("$todayFocusMinutes 分钟", fontSize = 28.sp, fontWeight = FontWeight.Bold)

                    Spacer(modifier = Modifier.height(12.dp))

                    Text("每日目标：$todayFocusMinutes / $dailyGoalMinutes 分钟", fontSize = 16.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { goalProgress },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text("连续打卡：$currentStreakDays 天", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("历史最长：$bestStreakDays 天", fontSize = 18.sp, fontWeight = FontWeight.Bold)

                    Spacer(modifier = Modifier.height(16.dp))

                    Text("金币余额", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("$coinBalance 金币", fontSize = 28.sp, fontWeight = FontWeight.Bold)

                    Spacer(modifier = Modifier.height(16.dp))

                    Text("已兑换奖励：$ownedGoodCount 个", fontSize = 18.sp, fontWeight = FontWeight.Bold)

                    Spacer(modifier = Modifier.height(8.dp))

                    Text("白名单应用：$whitelistCount 个", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }

        if (lastRewardMessage.isNotEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                ) {
                    Text(
                        text = lastRewardMessage,
                        fontSize = 16.sp,
                        modifier = Modifier.padding(16.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onOpenStats,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("查看统计")
                }

                OutlinedButton(
                    onClick = onOpenSecurity,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(if (hasEmergencyPassword) "安全设置" else "设置密码")
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedButton(
                onClick = onOpenTemplates,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("使用模板")
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedButton(
                onClick = onOpenGoalSetting,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("每日目标")
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedButton(
                onClick = onOpenAchievements,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("成就等级")
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedButton(
                onClick = onOpenShop,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("兑换商城")
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedButton(
                onClick = onOpenWhitelist,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("白名单管理")
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text("我的计划", fontSize = 22.sp, fontWeight = FontWeight.Bold)

            Spacer(modifier = Modifier.height(12.dp))
        }

        if (plans.isEmpty()) {
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text("暂无计划", fontSize = 16.sp)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("点击下方按钮创建你的第一个专注计划", fontSize = 14.sp)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
            }
        } else {
            items(plans) { plan ->
                PlanCard(
                    plan = plan,
                    onStartPlan = onStartPlan,
                    onEditPlan = {
                        onEditPlan(plan)
                    },
                    onDeletePlan = {
                        onDeletePlan(plan)
                    }
                )
                Spacer(modifier = Modifier.height(12.dp))
            }
        }

        item {
            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = onCreatePlan,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("+ 新建计划", fontSize = 18.sp)
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun AchievementScreen(
    totalFocusMinutes: Int,
    currentStreakDays: Int,
    bestStreakDays: Int,
    completedCount: Int,
    coinBalance: Int,
    planCount: Int,
    whitelistCount: Int,
    ownedGoodCount: Int,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val levelTitle = focusLevelTitle(totalFocusMinutes, completedCount)
    val achievements = buildAchievements(
        totalFocusMinutes = totalFocusMinutes,
        completedCount = completedCount,
        coinBalance = coinBalance,
        planCount = planCount,
        whitelistCount = whitelistCount,
        ownedGoodCount = ownedGoodCount,
        bestStreakDays = bestStreakDays
    )
    val unlockedCount = achievements.count { it.unlocked }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        item {
            Text("成就等级", fontSize = 30.sp, fontWeight = FontWeight.Bold)

            Spacer(modifier = Modifier.height(16.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text("当前等级", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(levelTitle, fontSize = 30.sp, fontWeight = FontWeight.Bold)

                    Spacer(modifier = Modifier.height(16.dp))

                    Text("累计专注：$totalFocusMinutes 分钟", fontSize = 16.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("连续打卡：$currentStreakDays 天", fontSize = 16.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("历史最长：$bestStreakDays 天", fontSize = 16.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("完成次数：$completedCount 次", fontSize = 16.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("已解锁成就：$unlockedCount / ${achievements.size}", fontSize = 16.sp)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text("成就列表", fontSize = 22.sp, fontWeight = FontWeight.Bold)

            Spacer(modifier = Modifier.height(12.dp))
        }

        items(achievements) { achievement ->
            AchievementCard(achievement = achievement)
            Spacer(modifier = Modifier.height(12.dp))
        }

        item {
            Spacer(modifier = Modifier.height(12.dp))

            OutlinedButton(
                onClick = onBack,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("返回首页")
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun AchievementCard(achievement: Achievement) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (achievement.unlocked) {
                MaterialTheme.colorScheme.secondaryContainer
            } else {
                MaterialTheme.colorScheme.surfaceVariant
            }
        )
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                text = achievement.title,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(achievement.description, fontSize = 15.sp)

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = if (achievement.unlocked) {
                    "状态：已解锁"
                } else {
                    "状态：未解锁"
                },
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text("进度：${achievement.progressText}", fontSize = 14.sp)
        }
    }
}

@Composable
fun GoalSettingScreen(
    currentGoalMinutes: Int,
    onSaveGoal: (Int) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val goalText = remember { mutableStateOf(currentGoalMinutes.toString()) }
    val errorMessage = remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
    ) {
        Text("每日目标", fontSize = 30.sp, fontWeight = FontWeight.Bold)

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text("当前目标", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                Text("$currentGoalMinutes 分钟", fontSize = 28.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(
            value = goalText.value,
            onValueChange = { newValue ->
                goalText.value = newValue.filter { it.isDigit() }.take(3)
                errorMessage.value = ""
            },
            label = { Text("目标分钟数") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = { goalText.value = "30" },
                modifier = Modifier.weight(1f)
            ) {
                Text("30")
            }

            OutlinedButton(
                onClick = { goalText.value = "60" },
                modifier = Modifier.weight(1f)
            ) {
                Text("60")
            }

            OutlinedButton(
                onClick = { goalText.value = "90" },
                modifier = Modifier.weight(1f)
            ) {
                Text("90")
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (errorMessage.value.isNotEmpty()) {
            Text(errorMessage.value, color = MaterialTheme.colorScheme.error)
            Spacer(modifier = Modifier.height(12.dp))
        }

        Button(
            onClick = {
                val newGoalMinutes = goalText.value.toIntOrNull() ?: 0
                if (newGoalMinutes in 1..600) {
                    onSaveGoal(newGoalMinutes)
                } else {
                    errorMessage.value = "请输入 1 到 600 之间的分钟数"
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("保存目标")
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedButton(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("返回首页")
        }
    }
}

@Composable
fun SecurityScreen(
    currentPassword: String,
    onSavePassword: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val password = remember { mutableStateOf("") }
    val confirmPassword = remember { mutableStateOf("") }
    val errorMessage = remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        Text("安全设置", fontSize = 30.sp, fontWeight = FontWeight.Bold)

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = if (currentPassword.isBlank()) {
                "当前未设置紧急退出密码"
            } else {
                "当前已设置紧急退出密码"
            },
            fontSize = 16.sp
        )

        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(
            value = password.value,
            onValueChange = { password.value = it },
            label = { Text("设置 6 位数字密码") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = confirmPassword.value,
            onValueChange = { confirmPassword.value = it },
            label = { Text("再次输入密码") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        if (errorMessage.value.isNotEmpty()) {
            Text(errorMessage.value, color = MaterialTheme.colorScheme.error)
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                when {
                    password.value.length != 6 -> errorMessage.value = "密码必须是 6 位数字"
                    !password.value.all { it.isDigit() } -> errorMessage.value = "密码只能包含数字"
                    password.value != confirmPassword.value -> errorMessage.value = "两次输入的密码不一致"
                    else -> onSavePassword(password.value)
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("保存密码")
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedButton(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("返回首页")
        }
    }
}

@Composable
fun StatsScreen(
    records: List<FocusRecord>,
    totalFocusMinutes: Int,
    coinBalance: Int,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val todayDate = currentDateText()
    val todayRecords = records.filter { it.dateText == todayDate }
    val todayRecordMinutes = todayRecords.sumOf { it.focusMinutes }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        Text("数据统计", fontSize = 30.sp, fontWeight = FontWeight.Bold)

        Spacer(modifier = Modifier.height(24.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text("累计专注：$totalFocusMinutes 分钟", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                Text("完成次数：${records.size} 次", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                Text("今日完成：${todayRecords.size} 次", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                Text("今日记录：$todayRecordMinutes 分钟", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                Text("金币余额：$coinBalance 金币", fontSize = 20.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text("专注记录", fontSize = 22.sp, fontWeight = FontWeight.Bold)

        Spacer(modifier = Modifier.height(12.dp))

        if (records.isEmpty()) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "暂无专注记录",
                    fontSize = 16.sp,
                    modifier = Modifier.padding(20.dp)
                )
            }
        } else {
            LazyColumn(modifier = Modifier.weight(1f)) {
                items(records.reversed()) { record ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Text(record.planName, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(record.dateText, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "专注 ${record.focusMinutes} 分钟，获得 ${record.rewardCoins} 金币",
                                fontSize = 14.sp
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedButton(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("返回首页")
        }
    }
}

fun defaultWhitelistCandidates(): List<String> {
    return listOf(
        "电话",
        "短信",
        "词典",
        "学习通",
        "WPS",
        "计算器",
        "浏览器",
        "备忘录",
        "相机",
        "文件管理"
    )
}

@Composable
fun WhitelistScreen(
    selectedApps: List<String>,
    onToggleApp: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val candidates = defaultWhitelistCandidates()

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        Text("白名单管理", fontSize = 30.sp, fontWeight = FontWeight.Bold)

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "专注时段内，白名单应用可被允许使用。电话和短信默认保留。",
            fontSize = 16.sp
        )

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text("当前白名单", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = if (selectedApps.isEmpty()) "暂无应用" else selectedApps.joinToString("、"),
                    fontSize = 16.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        LazyColumn(modifier = Modifier.weight(1f)) {
            items(candidates) { appName ->
                WhitelistAppCard(
                    appName = appName,
                    isSelected = selectedApps.contains(appName),
                    isRequired = appName == "电话" || appName == "短信",
                    onToggleApp = {
                        onToggleApp(appName)
                    }
                )
                Spacer(modifier = Modifier.height(12.dp))
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedButton(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("返回首页")
        }
    }
}

@Composable
fun WhitelistAppCard(
    appName: String,
    isSelected: Boolean,
    isRequired: Boolean,
    onToggleApp: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = appName,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = when {
                    isRequired -> "系统必要应用，默认保留"
                    isSelected -> "已加入白名单"
                    else -> "未加入白名单"
                },
                fontSize = 14.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = onToggleApp,
                enabled = !isRequired,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    when {
                        isRequired -> "默认保留"
                        isSelected -> "移出白名单"
                        else -> "加入白名单"
                    }
                )
            }
        }
    }
}

fun defaultExchangeGoods(): List<ExchangeGood> {
    return listOf(
        ExchangeGood(
            id = 1,
            name = "专注达人徽章",
            description = "用于展示连续完成计划后的荣誉感",
            price = 30
        ),
        ExchangeGood(
            id = 2,
            name = "深色主题权益",
            description = "用于表示已解锁夜间专注主题",
            price = 50
        ),
        ExchangeGood(
            id = 3,
            name = "鼓励音效包",
            description = "用于表示完成计划后的鼓励反馈",
            price = 20
        ),
        ExchangeGood(
            id = 4,
            name = "高级模板包",
            description = "用于表示已解锁更多计划模板",
            price = 80
        )
    )
}

@Composable
fun ExchangeShopScreen(
    coinBalance: Int,
    ownedGoodIds: List<Int>,
    message: String,
    onExchange: (ExchangeGood) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val goods = defaultExchangeGoods()

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        Text("兑换商城", fontSize = 30.sp, fontWeight = FontWeight.Bold)

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text("当前金币", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                Text("$coinBalance 金币", fontSize = 28.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                Text("已兑换 ${ownedGoodIds.size} 个奖励", fontSize = 16.sp)
            }
        }

        if (message.isNotEmpty()) {
            Spacer(modifier = Modifier.height(16.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
            ) {
                Text(
                    text = message,
                    fontSize = 16.sp,
                    modifier = Modifier.padding(16.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text("可兑换奖励", fontSize = 22.sp, fontWeight = FontWeight.Bold)

        Spacer(modifier = Modifier.height(12.dp))

        LazyColumn(modifier = Modifier.weight(1f)) {
            items(goods) { good ->
                ExchangeGoodCard(
                    good = good,
                    isOwned = ownedGoodIds.contains(good.id),
                    canAfford = coinBalance >= good.price,
                    onExchange = {
                        onExchange(good)
                    }
                )
                Spacer(modifier = Modifier.height(12.dp))
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedButton(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("返回首页")
        }
    }
}

@Composable
fun ExchangeGoodCard(
    good: ExchangeGood,
    isOwned: Boolean,
    canAfford: Boolean,
    onExchange: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = good.name,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(good.description, fontSize = 14.sp)

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "需要 ${good.price} 金币",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = onExchange,
                enabled = !isOwned,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    when {
                        isOwned -> "已兑换"
                        canAfford -> "立即兑换"
                        else -> "金币不足"
                    }
                )
            }
        }
    }
}

@Composable
fun TemplateScreen(
    onUseTemplate: (PlanTemplate) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val templates = listOf(
        PlanTemplate(
            name = "番茄工作法",
            description = "适合日常学习和作业推进",
            focusMinutes = 25,
            restMinutes = 5,
            cycleCount = 4
        ),
        PlanTemplate(
            name = "深度学习",
            description = "适合长时间刷题、论文阅读",
            focusMinutes = 50,
            restMinutes = 10,
            cycleCount = 2
        ),
        PlanTemplate(
            name = "考研背书",
            description = "适合背单词、背政治、背专业课",
            focusMinutes = 40,
            restMinutes = 10,
            cycleCount = 3
        ),
        PlanTemplate(
            name = "快速专注",
            description = "适合碎片时间快速进入状态",
            focusMinutes = 10,
            restMinutes = 2,
            cycleCount = 1
        ),
        PlanTemplate(
            name = "晚间复盘",
            description = "适合睡前整理错题和计划明天",
            focusMinutes = 20,
            restMinutes = 5,
            cycleCount = 1
        ),
        PlanTemplate(
            name = "课堂自习",
            description = "适合一节课内的自习安排",
            focusMinutes = 45,
            restMinutes = 10,
            cycleCount = 1
        )
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        Text("计划模板", fontSize = 30.sp, fontWeight = FontWeight.Bold)

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "选择一个模板，系统会自动创建对应计划。",
            fontSize = 16.sp
        )

        Spacer(modifier = Modifier.height(24.dp))

        LazyColumn(modifier = Modifier.weight(1f)) {
            items(templates) { template ->
                TemplateCard(
                    template = template,
                    onUseTemplate = {
                        onUseTemplate(template)
                    }
                )
                Spacer(modifier = Modifier.height(12.dp))
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedButton(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("返回首页")
        }
    }
}

@Composable
fun TemplateCard(
    template: PlanTemplate,
    onUseTemplate: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = template.name,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = template.description,
                fontSize = 14.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "专注 ${template.focusMinutes} 分钟 / 休息 ${template.restMinutes} 分钟 / ${template.cycleCount} 轮",
                fontSize = 14.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = onUseTemplate,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("使用这个模板")
            }
        }
    }
}

@Composable
fun PlanCard(
    plan: Plan,
    onStartPlan: (Plan) -> Unit,
    onEditPlan: () -> Unit,
    onDeletePlan: () -> Unit
) {
    val showDeleteConfirm = remember { mutableStateOf(false) }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(plan.name, fontSize = 20.sp, fontWeight = FontWeight.Bold)

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "专注 ${plan.focusMinutes} 分钟 / 休息 ${plan.restMinutes} 分钟 / ${plan.cycleCount} 轮",
                fontSize = 14.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = { onStartPlan(plan) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("开始专注")
            }

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedButton(
                onClick = onEditPlan,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("编辑计划")
            }

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedButton(
                onClick = {
                    showDeleteConfirm.value = true
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("删除计划")
            }

            if (showDeleteConfirm.value) {
                Spacer(modifier = Modifier.height(12.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "确定删除这个计划吗？",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "删除后这个计划会从列表中移除。",
                            fontSize = 14.sp
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    showDeleteConfirm.value = false
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("取消")
                            }

                            Button(
                                onClick = onDeletePlan,
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("确认删除")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PlanEditScreen(
    existingPlan: Plan?,
    onSave: (String, Int, Int, Int) -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    val planName = remember(existingPlan?.id) { mutableStateOf(existingPlan?.name ?: "") }
    val focusMinutes = remember(existingPlan?.id) { mutableStateOf((existingPlan?.focusMinutes ?: 1).toString()) }
    val restMinutes = remember(existingPlan?.id) { mutableStateOf((existingPlan?.restMinutes ?: 1).toString()) }
    val cycleCount = remember(existingPlan?.id) { mutableStateOf((existingPlan?.cycleCount ?: 1).toString()) }
    val errorMessage = remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        Text(
            text = if (existingPlan == null) "新建计划" else "编辑计划",
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(
            value = planName.value,
            onValueChange = { planName.value = it },
            label = { Text("计划名称") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = focusMinutes.value,
            onValueChange = { focusMinutes.value = it },
            label = { Text("专注时长（分钟）") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = restMinutes.value,
            onValueChange = { restMinutes.value = it },
            label = { Text("休息时长（分钟）") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = cycleCount.value,
            onValueChange = { cycleCount.value = it },
            label = { Text("循环次数") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        if (errorMessage.value.isNotEmpty()) {
            Text(errorMessage.value, color = MaterialTheme.colorScheme.error)
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                val name = planName.value.trim()
                val focus = focusMinutes.value.toIntOrNull()
                val rest = restMinutes.value.toIntOrNull()
                val cycles = cycleCount.value.toIntOrNull()

                when {
                    name.isEmpty() -> errorMessage.value = "计划名称不能为空"
                    name.length > 20 -> errorMessage.value = "计划名称不能超过 20 个字"
                    focus == null || focus < 1 || focus > 120 -> errorMessage.value = "专注时长必须是 1-120 分钟"
                    rest == null || rest < 1 || rest > 30 -> errorMessage.value = "休息时长必须是 1-30 分钟"
                    cycles == null || cycles < 1 || cycles > 10 -> errorMessage.value = "循环次数必须是 1-10 次"
                    else -> onSave(name, focus, rest, cycles)
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (existingPlan == null) "保存计划" else "保存修改")
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedButton(
            onClick = onCancel,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("取消")
        }
    }
}

@Composable
fun FocusScreen(
    plan: Plan,
    whitelistApps: List<String>,
    emergencyPassword: String,
    onFinish: (Int) -> Unit,
    onEmergencyExit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isFocusStage = remember { mutableStateOf(true) }
    val currentCycle = remember { mutableStateOf(1) }
    val remainingSeconds = remember { mutableStateOf(plan.focusMinutes * 60) }
    val isPaused = remember { mutableStateOf(false) }

    val showPasswordInput = remember { mutableStateOf(false) }
    val inputPassword = remember { mutableStateOf("") }
    val errorMessage = remember { mutableStateOf("") }

    LaunchedEffect(plan.id) {
        while (true) {
            delay(1000)

            if (!isPaused.value) {
                remainingSeconds.value -= 1

                if (remainingSeconds.value <= 0) {
                    if (isFocusStage.value) {
                        isFocusStage.value = false
                        remainingSeconds.value = plan.restMinutes * 60
                    } else {
                        if (currentCycle.value < plan.cycleCount) {
                            currentCycle.value += 1
                            isFocusStage.value = true
                            remainingSeconds.value = plan.focusMinutes * 60
                        } else {
                            onFinish(plan.focusMinutes * plan.cycleCount)
                            break
                        }
                    }
                }
            }
        }
    }

    val minutes = remainingSeconds.value / 60
    val seconds = remainingSeconds.value % 60
    val timeText = "%02d:%02d".format(minutes, seconds)
    val visibleWhitelistApps = if (whitelistApps.isEmpty()) {
        listOf("电话", "短信")
    } else {
        whitelistApps
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.Top
    ) {
        Spacer(modifier = Modifier.height(32.dp))

        Text(
            text = if (isFocusStage.value) "正在专注" else "正在休息",
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(32.dp))

        Text(timeText, fontSize = 64.sp, fontWeight = FontWeight.Bold)

        Spacer(modifier = Modifier.height(16.dp))

        Text("第 ${currentCycle.value} / ${plan.cycleCount} 轮", fontSize = 20.sp)

        Spacer(modifier = Modifier.height(24.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = if (isFocusStage.value) {
                    MaterialTheme.colorScheme.primaryContainer
                } else {
                    MaterialTheme.colorScheme.surfaceVariant
                }
            )
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = if (isFocusStage.value) "锁机模式已开启" else "休息时间",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = if (isFocusStage.value) {
                        "当前允许使用：${visibleWhitelistApps.joinToString("、")}"
                    } else {
                        "锁机已解除，可以短暂放松"
                    },
                    fontSize = 16.sp
                )

                if (isFocusStage.value) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("其他应用请等本轮专注结束后再使用", fontSize = 14.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = { isPaused.value = !isPaused.value },
                modifier = Modifier.weight(1f)
            ) {
                Text(if (isPaused.value) "继续" else "暂停")
            }

            OutlinedButton(
                onClick = {
                    isPaused.value = true
                    showPasswordInput.value = true
                    errorMessage.value = ""
                },
                modifier = Modifier.weight(1f)
            ) {
                Text("紧急退出")
            }
        }

        if (showPasswordInput.value) {
            Spacer(modifier = Modifier.height(24.dp))

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text("紧急退出验证", fontSize = 20.sp, fontWeight = FontWeight.Bold)

                    Spacer(modifier = Modifier.height(12.dp))

                    if (emergencyPassword.isBlank()) {
                        Text("尚未设置密码，本次可直接退出。", fontSize = 14.sp)

                        Spacer(modifier = Modifier.height(12.dp))

                        Button(
                            onClick = onEmergencyExit,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("确认退出")
                        }
                    } else {
                        OutlinedTextField(
                            value = inputPassword.value,
                            onValueChange = { inputPassword.value = it },
                            label = { Text("请输入 6 位密码") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                            visualTransformation = PasswordVisualTransformation(),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        if (errorMessage.value.isNotEmpty()) {
                            Text(errorMessage.value, color = MaterialTheme.colorScheme.error)
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Button(
                            onClick = {
                                if (inputPassword.value == emergencyPassword) {
                                    onEmergencyExit()
                                } else {
                                    errorMessage.value = "密码错误，不能退出"
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("确认退出")
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedButton(
                        onClick = {
                            showPasswordInput.value = false
                            inputPassword.value = ""
                            errorMessage.value = ""
                            isPaused.value = false
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("取消")
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    ChaomuFocusTheme {
        ChaomuApp()
    }
}
