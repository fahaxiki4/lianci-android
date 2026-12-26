# 联词 Android

面向四级、六级和考研英语的中文联想记忆 App。考研英语一与英语二使用同一套共享词库，但可分别建立考试目标。首次启动即可设置学习目标，应用使用本地数据库，无需配置后端。

## 已实现

- Android 10+、Kotlin、Jetpack Compose、Material 3、单 Activity。
- Hilt 依赖注入，Room 本地数据库，Coroutines。
- 首次使用：考试类型、考试日期、每日时间、英美发音偏好和计划预览。
- 首页：考试倒计时、综合进度、今日复习/新词/预计时间和学习提示。
- 学习会话：到期复习、新词自评、联想卡片、小组测试、结果页。
- 联想卡采用“中文谐音字 + 英文片段 → 中文联想句 → 单词释义 → 音标发音”同屏结构；详细词义为次级入口。
- 本地动态调度：结合自评、正确性、响应时间、连续正确/错误和遗忘风险。
- 专项练习、学习数据、掌握分布、弱项提示、设置与隐私说明。
- 三套内置词库，跨书 6,073 个唯一词；英一、英二共享考研词库。
- 英/美发音直接调用设备系统 TTS；离线播放取决于手机是否已安装对应的英文语音包。
- 每次自评和答题事务化写入；不上传任何 word_id 级别数据。

## 运行

1. 使用 Android Studio 打开仓库根目录。
2. 使用 JDK 17 和 Android SDK 34。
3. 运行 `app`，或执行：

```powershell
./gradlew.bat :app:assembleDebug
```

调试 APK 位于 `app/build/outputs/apk/debug/app-debug.apk`。

单元测试单独运行 `./gradlew.bat :app:testDebugUnitTest`。Windows 下如出现测试类加载失败，建议将工程放在纯英文路径下重试。

## 工程结构

```text
app/src/main/java/com/lianword/app/
├── data/       Room 实体、DAO、数据库、仓库和内置词库加载器
├── domain/     可解释的本地复习调度算法
├── di/         Hilt 依赖提供
└── ui/         状态管理、设计系统和 Compose 页面
```

## 数据与使用范围

构建直接使用 app/src/main/assets/wordbooks.json。四级 4,424 条，六级 5,518 条，考研 5,490 条。发音由设备的系统 TTS 服务提供，建议安装离线英文语音包。应用本身不申请联网权限，系统语音服务的联网行为由设备设置决定。

设置页的学习提醒、自动发音开关仅维护界面状态，备份与迁移尚未实现。

## 词库维护与分发

正常构建无需 Python 或 PDF。如需重新生成词库，请安装 pdfplumber，按 tools/import_wordbooks.py 中 BOOKS 的文件名在根目录准备有权使用的 PDF，再运行 python tools/import_wordbooks.py。该命令会覆盖内置词库。

此副本未附源 PDF。发布前请确认词库释义、音标及其他素材的再分发授权，并为自有代码选择许可证。
