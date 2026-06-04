package com.example.chaomufocus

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
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.example.chaomufocus.ui.theme.ChaomuFocusTheme
import kotlinx.coroutines.delay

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
    exchangeRecordCount: Int,
    emergencyExitCount: Int,
    lastRewardMessage: String,
    hasEmergencyPassword: Boolean,
    rewardCoinsPerCycle: Int,
    onCreatePlan: () -> Unit,
    onStartPlan: (Plan) -> Unit,
    onEditPlan: (Plan) -> Unit,
    onDeletePlan: (Plan) -> Unit,
    onOpenStats: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenTemplates: () -> Unit,
    onOpenShop: () -> Unit,
    onOpenAchievements: () -> Unit,
    onOpenDataManagement: () -> Unit,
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

                    Text("兑换记录：$exchangeRecordCount 条", fontSize = 18.sp, fontWeight = FontWeight.Bold)

                    Spacer(modifier = Modifier.height(8.dp))

                    Text("紧急退出：$emergencyExitCount 次", fontSize = 18.sp, fontWeight = FontWeight.Bold)

                    Spacer(modifier = Modifier.height(8.dp))

                    Text("奖励规则：每轮 $rewardCoinsPerCycle 金币", fontSize = 18.sp, fontWeight = FontWeight.Bold)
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
                HomeActionButton(
                    onClick = onOpenStats,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("查看统计")
                }

                HomeActionButton(
                    onClick = onOpenSettings,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(if (hasEmergencyPassword) "应用设置" else "完善设置")
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            HomeActionButton(
                onClick = onOpenTemplates,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("使用模板")
            }

            Spacer(modifier = Modifier.height(12.dp))

            HomeActionButton(
                onClick = onOpenAchievements,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("成就等级")
            }

            Spacer(modifier = Modifier.height(12.dp))

            HomeActionButton(
                onClick = onOpenShop,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("兑换商城")
            }

            Spacer(modifier = Modifier.height(12.dp))

            HomeActionButton(
                onClick = onOpenDataManagement,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("数据管理")
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text("我的计划", fontSize = 22.sp, fontWeight = FontWeight.Bold)

            Spacer(modifier = Modifier.height(12.dp))
        }

        if (plans.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = softThemeCardColors()
                ) {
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

            HomeActionButton(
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
private fun HomeActionButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = modifier,
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.86f),
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
        ),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = 0.dp,
            pressedElevation = 1.dp
        )
    ) {
        content()
    }
}

@Composable
private fun DangerButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = modifier,
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.error,
            contentColor = MaterialTheme.colorScheme.onError
        )
    ) {
        content()
    }
}

@Composable
private fun DangerOutlinedButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier,
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = MaterialTheme.colorScheme.error
        )
    ) {
        content()
    }
}

@Composable
private fun softThemeCardColors() = CardDefaults.cardColors(
    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f),
    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
)

private fun themeModeLabel(themeMode: String): String {
    return when (ThemeMode.normalize(themeMode)) {
        ThemeMode.Light -> "浅色"
        ThemeMode.Dark -> "深色"
        else -> "跟随系统"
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
    val progressNumbers = Regex("\\d+").findAll(achievement.progressText).map { it.value.toFloat() }.toList()
    val progressValue = if (achievement.unlocked) {
        1f
    } else if (progressNumbers.size >= 2) {
        val current = progressNumbers[0]
        val target = progressNumbers[1]
        (current / target).coerceIn(0f, 1f)
    } else {
        0f
    }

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

            Spacer(modifier = Modifier.height(8.dp))

            LinearProgressIndicator(
                progress = { progressValue },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun SettingsScreen(
    currentGoalMinutes: Int,
    currentPassword: String,
    rewardCoinsPerCycle: Int,
    dailyGoalBonusCoins: Int,
    streakBonusCoins: Int,
    notificationsEnabled: Boolean,
    alarmReminderEnabled: Boolean,
    pauseOnLeaveEnabled: Boolean,
    alarmSoundEnabled: Boolean,
    alarmVibrationEnabled: Boolean,
    alarmDurationSeconds: Int,
    themeMode: String,
    onThemeModeChange: (String) -> Unit,
    onSaveSettings: (Int, String, Int, Int, Int, Boolean, Boolean, Boolean, Boolean, Boolean, Int, String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val goalText = remember { mutableStateOf(currentGoalMinutes.toString()) }
    val password = remember { mutableStateOf("") }
    val confirmPassword = remember { mutableStateOf("") }
    val rewardText = remember { mutableStateOf(rewardCoinsPerCycle.toString()) }
    val dailyGoalBonusText = remember { mutableStateOf(dailyGoalBonusCoins.toString()) }
    val streakBonusText = remember { mutableStateOf(streakBonusCoins.toString()) }
    val notificationsOn = remember { mutableStateOf(notificationsEnabled) }
    val alarmReminderOn = remember { mutableStateOf(alarmReminderEnabled) }
    val pauseOnLeaveOn = remember { mutableStateOf(pauseOnLeaveEnabled) }
    val alarmSoundOn = remember { mutableStateOf(alarmSoundEnabled) }
    val alarmVibrationOn = remember { mutableStateOf(alarmVibrationEnabled) }
    val alarmDurationText = remember { mutableStateOf(alarmDurationSeconds.coerceIn(15, 60).toString()) }
    val selectedThemeMode = remember { mutableStateOf(ThemeMode.normalize(themeMode)) }
    val errorMessage = remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
    ) {
        Text("应用设置", fontSize = 30.sp, fontWeight = FontWeight.Bold)

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text("当前配置", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                Text("每日目标：$currentGoalMinutes 分钟", fontSize = 16.sp)
                Spacer(modifier = Modifier.height(6.dp))
                Text("紧急退出密码：${if (currentPassword.isBlank()) "未设置" else "已设置"}", fontSize = 16.sp)
                Spacer(modifier = Modifier.height(6.dp))
                Text("奖励规则：每完成 1 轮奖励 $rewardCoinsPerCycle 金币", fontSize = 16.sp)
                Spacer(modifier = Modifier.height(6.dp))
                Text("目标奖励：$dailyGoalBonusCoins 金币；连续奖励：$streakBonusCoins 金币", fontSize = 16.sp)
                Spacer(modifier = Modifier.height(6.dp))
                Text("完成通知：${if (notificationsEnabled) "已开启" else "已关闭"}", fontSize = 16.sp)
                Spacer(modifier = Modifier.height(6.dp))
                Text("闹钟提醒：${if (alarmReminderEnabled) "已开启" else "已关闭"}", fontSize = 16.sp)
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    "闹钟反馈：声音${if (alarmSoundEnabled) "开" else "关"}，震动${if (alarmVibrationEnabled) "开" else "关"}，$alarmDurationSeconds 秒",
                    fontSize = 16.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text("离开应用暂停：${if (pauseOnLeaveEnabled) "已开启" else "已关闭"}", fontSize = 16.sp)
                Spacer(modifier = Modifier.height(6.dp))
                Text("主题模式：${themeModeLabel(themeMode)}", fontSize = 16.sp)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text("外观主题", fontSize = 22.sp, fontWeight = FontWeight.Bold)

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(
                ThemeMode.FollowSystem to "跟随系统",
                ThemeMode.Light to "浅色",
                ThemeMode.Dark to "深色"
            ).forEach { (mode, label) ->
                if (selectedThemeMode.value == mode) {
                    Button(
                        onClick = {
                            selectedThemeMode.value = mode
                            onThemeModeChange(mode)
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    ) {
                        Text(label)
                    }
                } else {
                    OutlinedButton(
                        onClick = {
                            selectedThemeMode.value = mode
                            onThemeModeChange(mode)
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.primary
                        )
                    ) {
                        Text(label)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text("主题切换会立即生效并保存。", fontSize = 14.sp)

        Spacer(modifier = Modifier.height(24.dp))

        Text("每日目标", fontSize = 22.sp, fontWeight = FontWeight.Bold)

        Spacer(modifier = Modifier.height(12.dp))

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
            listOf("30", "60", "90").forEach { option ->
                OutlinedButton(
                    onClick = { goalText.value = option },
                    modifier = Modifier.weight(1f)
                ) {
                    Text(option)
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text("奖励规则", fontSize = 22.sp, fontWeight = FontWeight.Bold)

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = rewardText.value,
            onValueChange = { newValue ->
                rewardText.value = newValue.filter { it.isDigit() }.take(3)
                errorMessage.value = ""
            },
            label = { Text("每轮奖励金币数") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = dailyGoalBonusText.value,
            onValueChange = { newValue ->
                dailyGoalBonusText.value = newValue.filter { it.isDigit() }.take(3)
                errorMessage.value = ""
            },
            label = { Text("每日目标达成奖励金币数") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = streakBonusText.value,
            onValueChange = { newValue ->
                streakBonusText.value = newValue.filter { it.isDigit() }.take(3)
                errorMessage.value = ""
            },
            label = { Text("连续达标奖励金币数") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        if (notificationsOn.value) {
            Button(
                onClick = { notificationsOn.value = false },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("完成通知：已开启")
            }
        } else {
            OutlinedButton(
                onClick = { notificationsOn.value = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("完成通知：已关闭")
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (alarmReminderOn.value) {
            Button(
                onClick = { alarmReminderOn.value = false },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("闹钟提醒：已开启")
            }
        } else {
            OutlinedButton(
                onClick = { alarmReminderOn.value = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("闹钟提醒：已关闭")
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (alarmSoundOn.value) {
                Button(
                    onClick = { alarmSoundOn.value = false },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("声音：开")
                }
            } else {
                OutlinedButton(
                    onClick = { alarmSoundOn.value = true },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("声音：关")
                }
            }

            if (alarmVibrationOn.value) {
                Button(
                    onClick = { alarmVibrationOn.value = false },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("震动：开")
                }
            } else {
                OutlinedButton(
                    onClick = { alarmVibrationOn.value = true },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("震动：关")
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text("闹钟响铃时长", fontSize = 18.sp, fontWeight = FontWeight.Bold)

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("15", "30", "60").forEach { option ->
                if (alarmDurationText.value == option) {
                    Button(
                        onClick = { alarmDurationText.value = option },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("${option}秒")
                    }
                } else {
                    OutlinedButton(
                        onClick = { alarmDurationText.value = option },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("${option}秒")
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (pauseOnLeaveOn.value) {
            Button(
                onClick = { pauseOnLeaveOn.value = false },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("离开应用自动暂停：已开启")
            }
        } else {
            OutlinedButton(
                onClick = { pauseOnLeaveOn.value = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("离开应用自动暂停：已关闭")
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text("紧急退出密码", fontSize = 22.sp, fontWeight = FontWeight.Bold)

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = password.value,
            onValueChange = {
                password.value = it.filter { char -> char.isDigit() }.take(6)
                errorMessage.value = ""
            },
            label = { Text("设置新的 6 位数字密码") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = confirmPassword.value,
            onValueChange = {
                confirmPassword.value = it.filter { char -> char.isDigit() }.take(6)
                errorMessage.value = ""
            },
            label = { Text("再次输入新密码") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text("留空密码输入框会保留当前密码。", fontSize = 14.sp)

        Spacer(modifier = Modifier.height(12.dp))

        if (errorMessage.value.isNotEmpty()) {
            Text(errorMessage.value, color = MaterialTheme.colorScheme.error)
            Spacer(modifier = Modifier.height(12.dp))
        }

        Button(
            onClick = {
                val newGoalMinutes = goalText.value.toIntOrNull() ?: 0
                val newRewardCoins = rewardText.value.toIntOrNull() ?: 0
                val newDailyGoalBonus = dailyGoalBonusText.value.toIntOrNull() ?: 0
                val newStreakBonus = streakBonusText.value.toIntOrNull() ?: 0
                val newAlarmDurationSeconds = alarmDurationText.value.toIntOrNull() ?: 30
                val wantsToChangePassword = password.value.isNotBlank() || confirmPassword.value.isNotBlank()

                when {
                    newGoalMinutes !in 1..600 -> errorMessage.value = "每日目标请输入 1 到 600 之间的分钟数"
                    newRewardCoins !in 1..100 -> errorMessage.value = "每轮奖励请输入 1 到 100 之间的金币数"
                    newDailyGoalBonus !in 0..500 -> errorMessage.value = "每日目标奖励请输入 0 到 500 之间的金币数"
                    newStreakBonus !in 0..200 -> errorMessage.value = "连续奖励请输入 0 到 200 之间的金币数"
                    newAlarmDurationSeconds !in 15..60 -> errorMessage.value = "闹钟响铃时长只能设置为 15 到 60 秒"
                    wantsToChangePassword && password.value.length != 6 -> errorMessage.value = "密码必须是 6 位数字"
                    wantsToChangePassword && password.value != confirmPassword.value -> errorMessage.value = "两次输入的密码不一致"
                    else -> {
                        val passwordToSave = if (wantsToChangePassword) password.value else currentPassword
                        onSaveSettings(
                            newGoalMinutes,
                            passwordToSave,
                            newRewardCoins,
                            newDailyGoalBonus,
                            newStreakBonus,
                            notificationsOn.value,
                            alarmReminderOn.value,
                            pauseOnLeaveOn.value,
                            alarmSoundOn.value,
                            alarmVibrationOn.value,
                            newAlarmDurationSeconds,
                            selectedThemeMode.value
                        )
                    }
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("保存设置")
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
    exchangeRecords: List<ExchangeRecord>,
    emergencyExitRecords: List<EmergencyExitRecord>,
    pauseRecords: List<PauseRecord>,
    totalFocusMinutes: Int,
    coinBalance: Int,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val todayDate = currentDateText()
    val selectedRange = remember { mutableStateOf("今日") }
    val ranges = listOf("今日", "本周", "本月", "全部")

    fun isInSelectedRange(dateText: String): Boolean {
        return when (selectedRange.value) {
            "今日" -> dateText == todayDate
            "本周" -> daysBetweenDateText(dateText, todayDate)?.let { it in 0..6 } == true
            "本月" -> daysBetweenDateText(dateText, todayDate)?.let { it in 0..29 } == true
            else -> true
        }
    }

    val filteredRecords = records.filter { isInSelectedRange(it.dateText) }
    val filteredMinutes = filteredRecords.sumOf { it.focusMinutes }
    val filteredCoins = filteredRecords.sumOf { it.rewardCoins }
    val filteredExits = emergencyExitRecords.filter { isInSelectedRange(it.dateText) }
    val filteredPauses = pauseRecords.filter { isInSelectedRange(it.dateText) }
    val totalEarnedCoins = records.sumOf { it.rewardCoins }
    val totalSpentCoins = exchangeRecords.sumOf { it.costCoins }
    val totalPauseSeconds = filteredPauses.sumOf { it.durationSeconds }
    val leavePauseCount = filteredPauses.count { it.reason == ChaomuViewModel.LeavePauseReason }
    val completionRate = if (records.isEmpty() && emergencyExitRecords.isEmpty()) {
        0f
    } else {
        records.size.toFloat() / (records.size + emergencyExitRecords.size).toFloat()
    }
    val lastSevenDays = (6 downTo 0).map { dateTextDaysBefore(it) }
    val lastSevenDayMinutes = lastSevenDays.map { day ->
        day to records.filter { it.dateText == day }.sumOf { it.focusMinutes }
    }
    val maxDayMinutes = lastSevenDayMinutes.maxOfOrNull { it.second } ?: 0
    val lastSevenAverage = lastSevenDayMinutes.sumOf { it.second } / 7
    val topPlanName = records.groupBy { it.planName }
        .maxByOrNull { (_, planRecords) -> planRecords.sumOf { it.focusMinutes } }
        ?.key ?: "暂无"

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        item {
            Text("数据统计", fontSize = 30.sp, fontWeight = FontWeight.Bold)

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ranges.forEach { range ->
                    if (selectedRange.value == range) {
                        Button(
                            onClick = { selectedRange.value = range },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(range)
                        }
                    } else {
                        OutlinedButton(
                            onClick = { selectedRange.value = range },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(range)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text("${selectedRange.value}概览", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("专注时长：$filteredMinutes 分钟", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("完成次数：${filteredRecords.size} 次", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("获得金币：$filteredCoins 金币", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("完成率：${(completionRate * 100).toInt()}%", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("紧急退出：${filteredExits.size} 次", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("暂停次数：${filteredPauses.size} 次，累计 ${totalPauseSeconds / 60} 分 ${totalPauseSeconds % 60} 秒", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("离开应用暂停：$leavePauseCount 次", fontSize = 16.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("当前余额：$coinBalance 金币", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("累计专注：$totalFocusMinutes 分钟", fontSize = 16.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("近 7 日均值：$lastSevenAverage 分钟 / 日", fontSize = 16.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("常用计划：$topPlanName", fontSize = 16.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("金币收支：收入 $totalEarnedCoins，兑换支出 $totalSpentCoins", fontSize = 16.sp)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text("最近 7 天趋势", fontSize = 22.sp, fontWeight = FontWeight.Bold)

            Spacer(modifier = Modifier.height(12.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = softThemeCardColors()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    lastSevenDayMinutes.forEach { (day, minutes) ->
                        Text(day, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = {
                                if (maxDayMinutes == 0) 0f else minutes.toFloat() / maxDayMinutes.toFloat()
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("$minutes 分钟", fontSize = 13.sp)
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text("专注记录", fontSize = 22.sp, fontWeight = FontWeight.Bold)

            Spacer(modifier = Modifier.height(12.dp))
        }

        if (filteredRecords.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = softThemeCardColors()
                ) {
                    Text(
                        text = "当前范围暂无专注记录",
                        fontSize = 16.sp,
                        modifier = Modifier.padding(20.dp)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
            }
        } else {
            items(filteredRecords.reversed()) { record ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = softThemeCardColors()
                ) {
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

        item {
            if (filteredExits.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                Text("紧急退出记录", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(12.dp))
            }
        }

        items(filteredExits.reversed().take(8)) { exitRecord ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = softThemeCardColors()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(exitRecord.planName, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(exitRecord.dateText, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("已完成 ${exitRecord.completedCycles} 轮后退出：${exitRecord.reason}", fontSize = 14.sp)
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        item {
            if (exchangeRecords.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                Text("兑换概览", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(12.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = softThemeCardColors()
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text("兑换次数：${exchangeRecords.size} 次", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("累计消耗：${exchangeRecords.sumOf { it.costCoins }} 金币", fontSize = 16.sp)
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

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun DataManagementScreen(
    planCount: Int,
    recordCount: Int,
    exchangeRecordCount: Int,
    emergencyExitCount: Int,
    coinBalance: Int,
    message: String,
    onGenerateBackup: () -> String,
    onRestoreBackup: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val backupText = remember { mutableStateOf("") }
    val restoreText = remember { mutableStateOf("") }
    val showRestoreConfirm = remember { mutableStateOf(false) }
    val restoreError = remember { mutableStateOf("") }
    val restorePreview = remember(restoreText.value) { parseBackupJson(restoreText.value) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
    ) {
        Text("数据管理", fontSize = 30.sp, fontWeight = FontWeight.Bold)

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text("当前数据", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                Text("计划 $planCount 个，专注记录 $recordCount 条", fontSize = 16.sp)
                Spacer(modifier = Modifier.height(6.dp))
                Text("兑换记录 $exchangeRecordCount 条，紧急退出 $emergencyExitCount 次", fontSize = 16.sp)
                Spacer(modifier = Modifier.height(6.dp))
                Text("金币余额 $coinBalance", fontSize = 16.sp)
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = { backupText.value = onGenerateBackup() },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("生成备份文本")
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedButton(
            onClick = { backupText.value = "" },
            modifier = Modifier.fillMaxWidth(),
            enabled = backupText.value.isNotBlank()
        ) {
            Text("清空备份文本")
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = backupText.value,
            onValueChange = { backupText.value = it },
            label = { Text("备份文本") },
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text("恢复数据", fontSize = 22.sp, fontWeight = FontWeight.Bold)

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = restoreText.value,
            onValueChange = {
                restoreText.value = it
                showRestoreConfirm.value = false
                restoreError.value = ""
            },
            label = { Text("粘贴备份文本") },
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
        )

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = {
                if (restorePreview == null) {
                    restoreError.value = "备份文本无法识别，请检查内容是否完整。"
                    showRestoreConfirm.value = false
                } else {
                    restoreError.value = ""
                    showRestoreConfirm.value = true
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = restoreText.value.isNotBlank()
        ) {
            Text("检查并恢复备份")
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedButton(
            onClick = {
                restoreText.value = ""
                showRestoreConfirm.value = false
                restoreError.value = ""
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = restoreText.value.isNotBlank()
        ) {
            Text("清空恢复文本")
        }

        if (restoreError.value.isNotEmpty()) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(restoreError.value, color = MaterialTheme.colorScheme.error)
        }

        if (showRestoreConfirm.value && restorePreview != null) {
            Spacer(modifier = Modifier.height(12.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("确认恢复备份？", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "将恢复 ${restorePreview.plans.size} 个计划、${restorePreview.records.size} 条专注记录、${restorePreview.exchangeRecords.size} 条兑换记录。",
                        fontSize = 14.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = { showRestoreConfirm.value = false },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("取消")
                        }

                        DangerButton(
                            onClick = {
                                onRestoreBackup(restoreText.value)
                                showRestoreConfirm.value = false
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("确认恢复")
                        }
                    }
                }
            }
        }

        if (message.isNotEmpty()) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(message, fontSize = 15.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(20.dp))

        OutlinedButton(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("返回首页")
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
    exchangeRecords: List<ExchangeRecord>,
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

            item {
                Spacer(modifier = Modifier.height(12.dp))
                Text("兑换历史", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(12.dp))
            }

            if (exchangeRecords.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = softThemeCardColors()
                    ) {
                        Text(
                            text = "暂无兑换记录",
                            fontSize = 16.sp,
                            modifier = Modifier.padding(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }
            } else {
                items(exchangeRecords.reversed()) { record ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = softThemeCardColors()
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Text(record.goodName, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(record.dateText, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("消耗 ${record.costCoins} 金币", fontSize = 14.sp)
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

@Composable
fun ExchangeGoodCard(
    good: ExchangeGood,
    isOwned: Boolean,
    canAfford: Boolean,
    onExchange: () -> Unit
) {
    val muted = isOwned || !canAfford
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (muted) {
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f)
            } else {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f)
            },
            contentColor = if (muted) {
                MaterialTheme.colorScheme.onSurfaceVariant
            } else {
                MaterialTheme.colorScheme.onPrimaryContainer
            }
        )
    ) {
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
                enabled = !isOwned && canAfford,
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
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f),
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
        )
    ) {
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

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f),
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
        )
    ) {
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

            DangerOutlinedButton(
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

                            DangerButton(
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
    session: FocusSessionState,
    emergencyPassword: String,
    alarmReminderEnabled: Boolean,
    pauseOnLeaveEnabled: Boolean,
    alarmSoundEnabled: Boolean,
    alarmVibrationEnabled: Boolean,
    alarmDurationSeconds: Int,
    onTick: () -> FocusStageEvent?,
    onAlarmReminder: (String, String) -> Unit,
    onStopAlarm: () -> Unit,
    onLeavePaused: () -> Unit,
    onManualPause: () -> Unit,
    onResumeSession: () -> Unit,
    onBeginRest: () -> Unit,
    onBeginNextCycle: () -> Unit,
    onFinish: (Int) -> Unit,
    onEmergencyExit: (Int, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    val showPasswordInput = remember { mutableStateOf(false) }
    val inputPassword = remember { mutableStateOf("") }
    val errorMessage = remember { mutableStateOf("") }
    val activeAlarmMessage = remember { mutableStateOf("") }
    val leaveDurationTick = remember { mutableStateOf(System.currentTimeMillis()) }

    fun triggerAlarmReminder(title: String, content: String) {
        activeAlarmMessage.value = content
        onAlarmReminder(title, content)
    }

    fun stopAlarmReminder() {
        activeAlarmMessage.value = ""
        onStopAlarm()
    }

    DisposableEffect(lifecycleOwner, pauseOnLeaveEnabled, session.stage, session.isPaused) {
        val observer = LifecycleEventObserver { _, event ->
            if (
                event == Lifecycle.Event.ON_STOP &&
                pauseOnLeaveEnabled &&
                session.stage == FocusSessionStage.Focus &&
                !session.isPaused
            ) {
                onLeavePaused()
            }
        }

        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    LaunchedEffect(session.planId) {
        while (true) {
            delay(1000)
            val event = onTick()
            if (event != null && alarmReminderEnabled) {
                triggerAlarmReminder(event.title, event.content)
            }
        }
    }

    LaunchedEffect(session.leavePausedAtEpochMillis, session.isPaused) {
        while (session.isPaused && session.leavePausedAtEpochMillis > 0L) {
            leaveDurationTick.value = System.currentTimeMillis()
            delay(1000)
        }
    }

    val minutes = session.remainingSeconds / 60
    val seconds = session.remainingSeconds % 60
    val timeText = "%02d:%02d".format(minutes, seconds)
    fun emergencyExit() {
        val completedCycles = when {
            session.stage == FocusSessionStage.Focus -> session.currentCycle - 1
            session.stage == FocusSessionStage.WaitingComplete -> session.cycleCount
            else -> session.currentCycle
        }.coerceIn(0, session.cycleCount)
        onEmergencyExit(completedCycles, "用户主动触发紧急退出")
    }
    val leaveDurationSeconds = if (session.leavePausedAtEpochMillis > 0L) {
        ((leaveDurationTick.value - session.leavePausedAtEpochMillis) / 1000L).coerceAtLeast(0L).toInt()
    } else {
        0
    }
    val isRunningStage = session.stage == FocusSessionStage.Focus || session.stage == FocusSessionStage.Rest
    val stageTitle = when (session.stage) {
        FocusSessionStage.Focus -> "正在专注"
        FocusSessionStage.Rest -> "正在休息"
        FocusSessionStage.WaitingRest -> "本轮专注完成"
        FocusSessionStage.WaitingNext -> "休息结束"
        FocusSessionStage.WaitingComplete -> "计划完成"
        else -> "专注中"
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
            text = stageTitle,
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(32.dp))

        Text(timeText, fontSize = 64.sp, fontWeight = FontWeight.Bold)

        Spacer(modifier = Modifier.height(16.dp))

        Text("第 ${session.currentCycle} / ${session.cycleCount} 轮", fontSize = 20.sp)

        Spacer(modifier = Modifier.height(24.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = when (session.stage) {
                    FocusSessionStage.Focus -> MaterialTheme.colorScheme.primaryContainer
                    FocusSessionStage.Rest -> MaterialTheme.colorScheme.secondaryContainer
                    FocusSessionStage.WaitingRest,
                    FocusSessionStage.WaitingNext -> MaterialTheme.colorScheme.secondaryContainer
                    FocusSessionStage.WaitingComplete -> MaterialTheme.colorScheme.primaryContainer
                    else -> MaterialTheme.colorScheme.surfaceVariant
                }
            )
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = when (session.stage) {
                        FocusSessionStage.Focus -> "专注计时中"
                        FocusSessionStage.Rest -> "休息时间"
                        FocusSessionStage.WaitingRest -> "请确认开始休息"
                        FocusSessionStage.WaitingNext -> "请确认开始下一轮"
                        FocusSessionStage.WaitingComplete -> "请确认完成计划"
                        else -> "专注计时中"
                    },
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = when (session.stage) {
                        FocusSessionStage.Focus -> "离开应用会自动暂停计时，返回后点击继续恢复。"
                        FocusSessionStage.Rest -> "休息时间不会触发离开暂停，可以短暂放松。"
                        FocusSessionStage.WaitingRest -> "闹钟提醒后流程已暂停，点击开始休息后再进入休息倒计时。"
                        FocusSessionStage.WaitingNext -> "闹钟提醒后流程已暂停，点击开始下一轮后再继续专注。"
                        FocusSessionStage.WaitingComplete -> "所有轮次已完成，确认后结算本次专注奖励。"
                        else -> ""
                    },
                    fontSize = 16.sp
                )

                if (session.stage == FocusSessionStage.Focus) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("当前方案用于替代锁机，重点防止离开应用后继续累计专注时间。", fontSize = 14.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        if (session.isPaused && session.pauseReason.isNotBlank() && isRunningStage) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("已暂停：${session.pauseReason}", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    if (session.leavePausedAtEpochMillis > 0L) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("离开应用约 $leaveDurationSeconds 秒，点击继续后恢复计时。", fontSize = 14.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }

        if (activeAlarmMessage.value.isNotEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("闹钟提醒中", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(activeAlarmMessage.value, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = { stopAlarmReminder() },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("关闭闹钟")
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }

        when (session.stage) {
            FocusSessionStage.WaitingRest -> {
                Button(
                    onClick = {
                        stopAlarmReminder()
                        onBeginRest()
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("开始休息")
                }
            }

            FocusSessionStage.WaitingNext -> {
                Button(
                    onClick = {
                        stopAlarmReminder()
                        onBeginNextCycle()
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("开始下一轮")
                }
            }

            FocusSessionStage.WaitingComplete -> {
                Button(
                    onClick = {
                        stopAlarmReminder()
                        onFinish(session.focusMinutes * session.cycleCount)
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("完成计划")
                }
            }

            else -> {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = {
                            if (session.isPaused) {
                                onResumeSession()
                            } else {
                                onManualPause()
                            }
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(if (session.isPaused) "继续" else "暂停")
                    }

                    DangerOutlinedButton(
                        onClick = {
                            showPasswordInput.value = true
                            errorMessage.value = ""
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("紧急退出")
                    }
                }
            }
        }

        if (showPasswordInput.value) {
            Spacer(modifier = Modifier.height(24.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = softThemeCardColors()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text("紧急退出验证", fontSize = 20.sp, fontWeight = FontWeight.Bold)

                    Spacer(modifier = Modifier.height(12.dp))

                    if (emergencyPassword.isBlank()) {
                        Text("尚未设置密码，本次可直接退出。", fontSize = 14.sp)

                        Spacer(modifier = Modifier.height(12.dp))

                        DangerButton(
                            onClick = {
                                stopAlarmReminder()
                                emergencyExit()
                            },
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

                        DangerButton(
                            onClick = {
                                if (inputPassword.value == emergencyPassword) {
                                    stopAlarmReminder()
                                    emergencyExit()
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

