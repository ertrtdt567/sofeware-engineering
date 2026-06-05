# 朝暮专注

朝暮专注是一款面向学习与自律场景的 Android 专注计时应用。项目围绕“计划创建、专注执行、休息提醒、统计复盘、奖励兑换、数据备份”构建完整闭环，适合作为课程设计项目进行演示和交付。

## 核心功能

- 专注计划：支持新建、编辑、删除计划，并可通过模板快速创建计划。
- 专注流程：支持多轮专注/休息倒计时，阶段结束后需要用户确认再进入下一阶段。
- 闹钟提醒：专注或休息阶段结束后可通过通知、声音、震动提醒用户，并支持手动关闭闹钟。
- 离开应用暂停：专注阶段离开应用会自动暂停计时，返回后可继续。
- 统计复盘：展示今日、本周、本月、全部范围内的专注时长、完成次数、金币收入、暂停记录和趋势。
- 奖励系统：完成专注后获得金币，可在兑换商城兑换奖励，并记录兑换历史。
- 成就等级：根据累计专注、连续打卡、计划数量、兑换数量等解锁成就。
- 设置管理：支持主题模式、每日目标、金币奖励、通知、闹钟声音/震动/时长、紧急退出密码等配置。
- 数据管理：支持生成备份文本、粘贴备份文本恢复数据，并在恢复前进行确认。

## 运行环境

- Android Gradle Plugin：见 `gradle/libs.versions.toml`
- Kotlin + Jetpack Compose + Material 3
- minSdk：29
- targetSdk：36
- Windows 本地验证 JDK：`C:\Program Files\Java\jdk-23`

## 构建与测试

在项目根目录执行：

```powershell
$env:JAVA_HOME='C:\Program Files\Java\jdk-23'
.\gradlew.bat --no-daemon "-Dorg.gradle.java.installations.auto-download=false" testDebugUnitTest
.\gradlew.bat --no-daemon "-Dorg.gradle.java.installations.auto-download=false" assembleDebug
```

如果本地 `gradle/gradle-daemon-jvm.properties` 指定的 JDK 与当前机器不匹配，可在验证前临时改名为 `gradle-daemon-jvm.properties.verify-disabled`，验证结束后恢复原名。

## 基本使用流程

1. 进入首页查看今日进度和关键数据。
2. 点击“新建计划”或“使用模板”创建专注计划。
3. 在“我的计划”中点击“开始专注”。
4. 专注过程中可暂停/继续，也可通过紧急退出中止计划。
5. 阶段结束后根据页面按钮确认开始休息、开始下一轮或完成计划。
6. 完成计划后获得金币奖励，并可在统计页查看记录。
7. 进入兑换商城兑换奖励，或在数据管理页生成备份文本。

## 当前限制

- 本项目未实现真正的系统级锁机或强制应用管控。
- 当前采用“离开应用自动暂停专注计时”作为可落地替代方案，避免用户离开应用后继续累计专注时间。
- 通知、声音、震动效果需要在真实设备或模拟器上结合系统权限进一步确认。
- 当前最终验收不包含真机/模拟器专项稳定性测试。
