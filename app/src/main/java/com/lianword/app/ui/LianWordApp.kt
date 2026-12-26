@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.lianword.app.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.lianword.app.data.DashboardSnapshot
import com.lianword.app.data.WordEntity
import com.lianword.app.domain.SelfRating
import com.lianword.app.domain.ExamCatalog
import com.lianword.app.ui.design.LianBrandMark
import com.lianword.app.ui.design.LianEyebrow
import com.lianword.app.ui.theme.Coral
import com.lianword.app.ui.theme.Cream
import com.lianword.app.ui.theme.Forest
import com.lianword.app.ui.theme.Lime
import com.lianword.app.ui.theme.Line
import com.lianword.app.ui.theme.Mint
import com.lianword.app.ui.theme.Paper
import com.lianword.app.ui.theme.SoftBlue
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import kotlin.math.roundToInt

private data class NavItem(val route: String, val label: String, val icon: ImageVector)

private val navItems = listOf(
    NavItem("home", "首页", Icons.Default.Home),
    NavItem("practice", "专项", Icons.Default.School),
    NavItem("analytics", "数据", Icons.Default.Analytics),
    NavItem("profile", "我的", Icons.Default.Person)
)

@Composable
fun LianWordApp(
    viewModel: AppViewModel,
    onSpeak: (String, Boolean) -> Unit
) {
    val state by viewModel.uiState.collectAsState()

    when {
        state.loading -> SplashScreen()
        state.error != null -> ErrorScreen(state.error.orEmpty(), viewModel::clearError)
        !state.hasPlan -> OnboardingScreen(viewModel::createPlan)
        state.session != null -> {
            val useBritishPronunciation = state.dashboard?.plan?.accent == "英式"
            BackHandler { viewModel.closeSession() }
            LearningScreen(
                session = requireNotNull(state.session),
                onBack = viewModel::closeSession,
                onSpeak = { word, _ -> onSpeak(word, useBritishPronunciation) },
                onRate = viewModel::rateCurrentWord,
                onFlip = viewModel::flipMnemonic,
                onContinueMnemonic = viewModel::continueFromMnemonic,
                onAnswer = viewModel::answer,
                onNext = viewModel::nextQuestion,
                onFinish = viewModel::closeSession
            )
        }
        else -> MainShell(
            dashboard = requireNotNull(state.dashboard),
            onStart = viewModel::startDailySession,
            onPractice = viewModel::startPractice
        )
    }
}

@Composable
private fun SplashScreen() {
    Box(Modifier.fillMaxSize().background(Forest), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.size(80.dp).clip(RoundedCornerShape(24.dp)).background(Lime), contentAlignment = Alignment.Center) {
                Text("联", color = Forest, fontSize = 42.sp, fontWeight = FontWeight.Black)
            }
            Spacer(Modifier.height(20.dp))
            Text("联词", color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Bold)
            Text("先联想，再记牢", color = Color.White.copy(alpha = .72f), modifier = Modifier.padding(top = 6.dp))
            CircularProgressIndicator(color = Lime, modifier = Modifier.padding(top = 32.dp).size(26.dp), strokeWidth = 3.dp)
        }
    }
}

@Composable
private fun ErrorScreen(message: String, onDismiss: () -> Unit) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(Modifier.padding(32.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Default.Warning, null, tint = Coral, modifier = Modifier.size(44.dp))
            Text("启动遇到问题", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.padding(top = 12.dp))
            Text(message, textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(vertical = 12.dp))
            Button(onClick = onDismiss) { Text("知道了") }
        }
    }
}

@Composable
private fun OnboardingScreen(onCreate: (String, Int, Int, String) -> Unit) {
    var exam by rememberSaveable { mutableStateOf("考研英语一") }
    var days by rememberSaveable { mutableIntStateOf(160) }
    var minutes by rememberSaveable { mutableIntStateOf(30) }
    var accent by rememberSaveable { mutableStateOf("美式") }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(Paper).statusBarsPadding(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(24.dp, 28.dp, 24.dp, 40.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                LianBrandMark(dark = true, size = 52.dp)
                LianEyebrow("LIANWORD / SETUP", modifier = Modifier.padding(start = 12.dp))
            }
            Text("从今天开始，\n把单词真正记住。", style = MaterialTheme.typography.headlineLarge, modifier = Modifier.padding(top = 24.dp))
            Text("只需一分钟。以后可以在计划管理中调整。", color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 8.dp))
        }
        item { SectionLabel("01", "目标考试") }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("四级", "六级", "考研英语一", "考研英语二").chunked(2).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        row.forEach { item ->
                            ChoicePill(item, exam == item, { exam = item }, Modifier.weight(1f))
                        }
                    }
                }
                AnimatedVisibility(exam == "考研英语一" || exam == "考研英语二") {
                    Surface(color = Mint, shape = RoundedCornerShape(13.dp), modifier = Modifier.fillMaxWidth().padding(top = 4.dp)) {
                        Row(Modifier.padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.AutoStories, null, tint = Forest, modifier = Modifier.size(18.dp))
                            Text("英语一与英语二共用同一套考研词库，学习记录完全共享。", color = Forest, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(start = 9.dp))
                        }
                    }
                }
            }
        }
        item { SectionLabel("02", "备考节奏") }
        item {
            ValueStepper("距离考试", "$days 天", days > 30, days < 730, { days -= 10 }, { days += 10 })
            Spacer(Modifier.height(10.dp))
            ValueStepper("每日可用", "$minutes 分钟", minutes > 10, minutes < 120, { minutes -= 5 }, { minutes += 5 })
        }
        item { SectionLabel("03", "默认发音") }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ChoicePill("美式", accent == "美式", { accent = "美式" }, Modifier.weight(1f))
                ChoicePill("英式", accent == "英式", { accent = "英式" }, Modifier.weight(1f))
            }
        }
        item {
            val estimatedNew = when (minutes) { in 0..15 -> 4; in 16..30 -> 6; else -> 8 }
            Card(colors = CardDefaults.cardColors(containerColor = Mint), shape = RoundedCornerShape(20.dp)) {
                Row(Modifier.fillMaxWidth().padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Lightbulb, null, tint = Forest)
                    Column(Modifier.padding(start = 14.dp)) {
                        Text("计划预览", fontWeight = FontWeight.Bold)
                        Text("每天约 $estimatedNew 个新词 + 动态复习，预计 $minutes 分钟", fontSize = 13.sp, color = Forest.copy(alpha = .78f))
                    }
                }
            }
        }
        item {
            Button(
                onClick = { onCreate(exam, days, minutes, accent) },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Lime, contentColor = Forest)
            ) { Text("创建计划并开始  →", fontWeight = FontWeight.Black) }
        }
    }
}

@Composable
private fun SectionLabel(number: String, title: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(number, color = Forest, fontWeight = FontWeight.Black)
        Spacer(Modifier.width(10.dp))
        Divider(Modifier.width(24.dp), color = Lime, thickness = 3.dp)
        Spacer(Modifier.width(10.dp))
        Text(title, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun ChoicePill(text: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.height(50.dp).border(1.dp, if (selected) Forest else Line, RoundedCornerShape(15.dp)).clickable(onClick = onClick),
        color = if (selected) Forest else MaterialTheme.colorScheme.surface,
        contentColor = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
        shape = RoundedCornerShape(15.dp),
        tonalElevation = 0.dp
    ) {
        Box(contentAlignment = Alignment.Center) { Text(text, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium) }
    }
}

@Composable
private fun ValueStepper(label: String, value: String, canMinus: Boolean, canPlus: Boolean, onMinus: () -> Unit, onPlus: () -> Unit) {
    Surface(shape = RoundedCornerShape(16.dp), color = Paper, modifier = Modifier.border(1.dp, Line, RoundedCornerShape(16.dp))) {
        Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(label, Modifier.weight(1f), fontWeight = FontWeight.Medium)
            TextButton(onClick = onMinus, enabled = canMinus) { Text("−", fontSize = 24.sp) }
            Text(value, Modifier.width(82.dp), textAlign = TextAlign.Center, fontWeight = FontWeight.Bold)
            TextButton(onClick = onPlus, enabled = canPlus) { Text("+", fontSize = 22.sp) }
        }
    }
}

@Composable
private fun MainShell(dashboard: DashboardSnapshot, onStart: () -> Unit, onPractice: () -> Unit) {
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val route = backStack?.destination?.route ?: "home"
    Scaffold(
        containerColor = Paper,
        bottomBar = {
            Surface(
                modifier = Modifier
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .navigationBarsPadding()
                    .fillMaxWidth()
                    .shadow(16.dp, RoundedCornerShape(26.dp)),
                shape = RoundedCornerShape(26.dp),
                color = Forest
            ) {
                Row(Modifier.height(68.dp).padding(horizontal = 7.dp), verticalAlignment = Alignment.CenterVertically) {
                    navItems.forEach { item ->
                        val selected = route == item.route
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(19.dp))
                                .clickable {
                                    if (!selected) navController.navigate(item.route) {
                                        launchSingleTop = true
                                        popUpTo("home") { saveState = true }
                                        restoreState = true
                                    }
                                }
                                .padding(vertical = 9.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(item.icon, item.label, tint = if (selected) Lime else Color.White.copy(alpha = .54f), modifier = Modifier.size(21.dp))
                            Text(item.label, color = if (selected) Lime else Color.White.copy(alpha = .54f), style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(top = 3.dp))
                        }
                    }
                }
            }
        }
    ) { padding ->
        NavHost(navController, startDestination = "home", modifier = Modifier.padding(padding)) {
            composable("home") { HomeScreen(dashboard, onStart, onPractice) }
            composable("practice") { PracticeScreen(dashboard, onPractice) }
            composable("analytics") { AnalyticsScreen(dashboard) }
            composable("profile") { ProfileScreen(dashboard) }
        }
    }
}

@Composable
private fun HomeScreen(snapshot: DashboardSnapshot, onStart: () -> Unit, onPractice: () -> Unit) {
    val days = ChronoUnit.DAYS.between(LocalDate.now(), LocalDate.ofEpochDay(snapshot.plan.examDateEpochDay)).coerceAtLeast(0)
    val progress = if (snapshot.totalWords == 0) 0f else snapshot.learnedWords.toFloat() / snapshot.totalWords
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(Paper),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(20.dp, 18.dp, 20.dp, 38.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        item {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    LianEyebrow("LIANWORD · 今日计划")
                    Text("先联想，再记牢。", style = MaterialTheme.typography.headlineLarge, modifier = Modifier.padding(top = 4.dp))
                }
                LianBrandMark()
            }
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Forest), shape = RoundedCornerShape(30.dp)) {
                Column(Modifier.padding(24.dp)) {
                    Row(verticalAlignment = Alignment.Top) {
                        Surface(color = Lime, contentColor = Forest, shape = RoundedCornerShape(9.dp)) {
                            Text("正常推进", style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp))
                        }
                        Spacer(Modifier.weight(1f))
                        Column(horizontalAlignment = Alignment.End) {
                            Text(days.toString(), color = Lime, style = MaterialTheme.typography.displayMedium)
                            Text("DAYS TO GO", color = Color.White.copy(alpha = .5f), fontSize = 10.sp, letterSpacing = 1.sp)
                        }
                    }
                    Text(snapshot.plan.examType, color = Color.White, style = MaterialTheme.typography.headlineMedium, modifier = Modifier.padding(top = 24.dp))
                    Text("${ExamCatalog.wordbookName(snapshot.plan.wordbookId)} · ${snapshot.plan.accent}发音", color = Color.White.copy(alpha = .58f), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 5.dp))
                    Row(Modifier.padding(top = 24.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("${(progress * 100).roundToInt()}%", color = Color.White, fontWeight = FontWeight.Black, fontSize = 17.sp)
                        LinearProgressIndicator(progress = progress, modifier = Modifier.weight(1f).padding(horizontal = 13.dp).height(5.dp).clip(CircleShape), color = Lime, trackColor = Color.White.copy(alpha = .13f))
                        Text("${snapshot.learnedWords}/${snapshot.totalWords}", color = Color.White.copy(alpha = .5f), style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
        item {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("TODAY", color = Forest, fontWeight = FontWeight.Black, letterSpacing = 1.4.sp, fontSize = 12.sp)
                    Divider(Modifier.weight(1f).padding(start = 12.dp), color = Line)
                }
                Surface(modifier = Modifier.padding(top = 12.dp).border(1.dp, Line, RoundedCornerShape(26.dp)), shape = RoundedCornerShape(26.dp), color = Paper) {
                    Column(Modifier.padding(20.dp)) {
                        TodayTaskRow("01", "到期复习", "优先清空", snapshot.dueReviews.toString())
                        Divider(color = Line, modifier = Modifier.padding(vertical = 14.dp))
                        TodayTaskRow("02", "新词学习", "联想卡 + 小组测试", if (snapshot.learnedWords < snapshot.totalWords) "6" else "0")
                        Button(onClick = onStart, Modifier.fillMaxWidth().height(56.dp).padding(top = 14.dp), shape = RoundedCornerShape(17.dp), colors = ButtonDefaults.buttonColors(containerColor = Lime, contentColor = Forest)) {
                            Text("开始 · 约 ${snapshot.plan.dailyMinutes} 分钟", fontWeight = FontWeight.Black)
                            Spacer(Modifier.weight(1f))
                            Icon(Icons.Default.PlayArrow, null)
                        }
                    }
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SmallStat("今日正确", if (snapshot.todayEvents == 0) "--" else "${snapshot.todayCorrect * 100 / snapshot.todayEvents}%", Cream, Modifier.weight(1f))
                SmallStat("顽固词", snapshot.stubbornWords.toString(), Cream, Modifier.weight(1f))
                SmallStat("已掌握", snapshot.masteredWords.toString(), Cream, Modifier.weight(1f))
            }
        }
        item {
            Card(onClick = onPractice, shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = Mint)) {
                Row(Modifier.fillMaxWidth().padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(45.dp).clip(CircleShape).background(Forest), contentAlignment = Alignment.Center) { Icon(Icons.Default.Refresh, null, tint = Lime) }
                    Column(Modifier.weight(1f).padding(horizontal = 14.dp)) {
                        Text("临近遗忘强化", style = MaterialTheme.typography.titleMedium)
                        Text("用 5 分钟抢救即将忘记的单词", style = MaterialTheme.typography.bodyMedium, color = Forest.copy(alpha = .65f))
                    }
                    Text("GO ↗", color = Forest, fontWeight = FontWeight.Black, fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
private fun TodayTaskRow(number: String, title: String, subtitle: String, count: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(number, color = Forest.copy(alpha = .38f), fontWeight = FontWeight.Black, fontSize = 13.sp)
        Column(Modifier.weight(1f).padding(start = 14.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(subtitle, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
        }
        Text(count, style = MaterialTheme.typography.headlineMedium)
    }
}

@Composable
private fun Metric(label: String, value: String, unit: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, fontSize = 26.sp, fontWeight = FontWeight.Black)
        Text("$label · $unit", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun SmallStat(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Surface(modifier, color = color, shape = RoundedCornerShape(17.dp)) {
        Column(Modifier.padding(14.dp)) {
            Text(value, fontWeight = FontWeight.Black, fontSize = 21.sp, color = Forest)
            Text(label, fontSize = 11.sp, color = Forest.copy(alpha = .7f))
        }
    }
}

@Composable
private fun PracticeScreen(snapshot: DashboardSnapshot, onStart: () -> Unit) {
    val practices = listOf(
        "今日错词" to "立即重测今天答错和过慢的词",
        "历史薄弱" to "近 30 天反复模糊的词",
        "顽固词" to "连续错误，先看联想再测试",
        "临近遗忘" to "预计 24 小时内进入高风险",
        "拼写练习" to "词义与拼写熟练度分别记录",
        "延期复习" to "按遗忘风险逐步恢复"
    )
    LazyColumn(Modifier.fillMaxSize().background(Paper), contentPadding = androidx.compose.foundation.layout.PaddingValues(20.dp, 20.dp, 20.dp, 36.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            LianEyebrow("PRACTICE LAB")
            Text("哪里薄弱，\n就练哪里。", style = MaterialTheme.typography.headlineLarge, modifier = Modifier.padding(top = 6.dp))
            Card(colors = CardDefaults.cardColors(containerColor = Forest), shape = RoundedCornerShape(24.dp), modifier = Modifier.padding(top = 18.dp, bottom = 8.dp)) {
                Row(Modifier.fillMaxWidth().padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("智能推荐", color = Lime, fontWeight = FontWeight.Black, fontSize = 12.sp)
                        Text("先完成临近遗忘词", color = Color.White, style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(top = 5.dp))
                        Text("约 5 分钟 · 不计入必做任务", color = Color.White.copy(alpha = .52f), style = MaterialTheme.typography.bodyMedium)
                    }
                    Button(onClick = onStart, colors = ButtonDefaults.buttonColors(containerColor = Lime, contentColor = Forest), shape = CircleShape, contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp), modifier = Modifier.size(48.dp)) { Text("→", fontSize = 21.sp) }
                }
            }
        }
        items(practices.size) { index ->
            val item = practices[index]
            Surface(modifier = Modifier.fillMaxWidth().border(1.dp, Line, RoundedCornerShape(20.dp)).clickable(onClick = onStart), shape = RoundedCornerShape(20.dp), color = Paper) {
                Row(Modifier.fillMaxWidth().padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text((index + 1).toString().padStart(2, '0'), color = Forest.copy(alpha = .35f), fontWeight = FontWeight.Black, fontSize = 12.sp)
                    Column(Modifier.weight(1f)) {
                        Text(item.first, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(start = 14.dp))
                        Text(item.second, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(start = 14.dp, top = 2.dp))
                    }
                    Text(if (item.first == "顽固词") snapshot.stubbornWords.toString() else "8", fontSize = 23.sp, fontWeight = FontWeight.Black, color = Forest)
                }
            }
        }
    }
}

@Composable
private fun AnalyticsScreen(snapshot: DashboardSnapshot) {
    val accuracy = if (snapshot.todayEvents == 0) 0f else snapshot.todayCorrect.toFloat() / snapshot.todayEvents
    LazyColumn(Modifier.fillMaxSize().background(Paper), contentPadding = androidx.compose.foundation.layout.PaddingValues(20.dp, 20.dp, 20.dp, 36.dp), verticalArrangement = Arrangement.spacedBy(15.dp)) {
        item {
            LianEyebrow("LEARNING DATA")
            Text("看见进步，\n也看见薄弱。", style = MaterialTheme.typography.headlineLarge, modifier = Modifier.padding(top = 6.dp))
            Surface(color = Mint, shape = RoundedCornerShape(10.dp), modifier = Modifier.padding(top = 12.dp)) {
                Text("🔒 词级数据仅保存在本机", color = Forest, style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp))
            }
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Forest), shape = RoundedCornerShape(24.dp)) {
                Row(Modifier.fillMaxWidth().padding(22.dp), horizontalArrangement = Arrangement.SpaceAround) {
                    DarkMetric("今日练习", snapshot.todayEvents.toString())
                    DarkMetric("今日正确率", if (snapshot.todayEvents == 0) "--" else "${(accuracy * 100).roundToInt()}%")
                    DarkMetric("已覆盖", snapshot.learnedWords.toString())
                }
            }
        }
        item {
            Surface(shape = RoundedCornerShape(22.dp), color = Paper, modifier = Modifier.border(1.dp, Line, RoundedCornerShape(22.dp))) {
                Column(Modifier.padding(20.dp)) {
                    Text("掌握分布", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    DistributionRow("基本掌握", snapshot.masteredWords, snapshot.totalWords, Lime)
                    DistributionRow("模糊", snapshot.fuzzyWords, snapshot.totalWords, Color(0xFFFFD56B))
                    DistributionRow("尚未学习", snapshot.totalWords - snapshot.learnedWords, snapshot.totalWords, SoftBlue)
                }
            }
        }
        item {
            Surface(shape = RoundedCornerShape(22.dp), color = Paper, modifier = Modifier.border(1.dp, Line, RoundedCornerShape(22.dp))) {
                Column(Modifier.padding(20.dp)) {
                    Text("弱项提示", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    InsightRow(Icons.Default.Warning, "复习积压", "${snapshot.dueReviews} 个到期词等待处理")
                    InsightRow(Icons.Default.Refresh, "顽固词", "${snapshot.stubbornWords} 个词需要短时强化")
                    InsightRow(Icons.Default.AutoStories, "学习建议", "先完成到期复习，再开启新词")
                }
            }
        }
    }
}

@Composable
private fun DarkMetric(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, color = Lime, fontSize = 24.sp, fontWeight = FontWeight.Black)
        Text(label, color = Color.White.copy(alpha = .65f), fontSize = 11.sp)
    }
}

@Composable
private fun DistributionRow(label: String, count: Int, total: Int, color: Color) {
    val progress = if (total == 0) 0f else count.toFloat() / total
    Column(Modifier.padding(top = 16.dp)) {
        Row { Text(label, modifier = Modifier.weight(1f), fontSize = 13.sp); Text(count.toString(), fontWeight = FontWeight.Bold) }
        LinearProgressIndicator(progress = progress, modifier = Modifier.fillMaxWidth().padding(top = 7.dp).height(8.dp).clip(CircleShape), color = color, trackColor = MaterialTheme.colorScheme.surfaceVariant)
    }
}

@Composable
private fun InsightRow(icon: ImageVector, title: String, detail: String) {
    Row(Modifier.padding(top = 16.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = Forest)
        Column(Modifier.padding(start = 13.dp)) { Text(title, fontWeight = FontWeight.SemiBold); Text(detail, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant) }
    }
}

@Composable
private fun ProfileScreen(snapshot: DashboardSnapshot) {
    var reminder by rememberSaveable { mutableStateOf(true) }
    var autoPlay by rememberSaveable { mutableStateOf(true) }
    LazyColumn(Modifier.fillMaxSize().background(Paper), contentPadding = androidx.compose.foundation.layout.PaddingValues(20.dp, 20.dp, 20.dp, 36.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            LianEyebrow("PROFILE")
            Text("我的联词", style = MaterialTheme.typography.headlineLarge, modifier = Modifier.padding(top = 6.dp, bottom = 16.dp))
            Card(colors = CardDefaults.cardColors(containerColor = Forest), shape = RoundedCornerShape(25.dp)) {
                Row(Modifier.fillMaxWidth().padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(54.dp).clip(RoundedCornerShape(17.dp)).background(Lime), contentAlignment = Alignment.Center) { Text("联", color = Forest, fontSize = 24.sp, fontWeight = FontWeight.Black) }
                    Column(Modifier.weight(1f).padding(start = 14.dp)) {
                        Text("本地学习者", color = Color.White, style = MaterialTheme.typography.titleLarge)
                        Text("学习数据保存在本机", color = Color.White.copy(alpha = .52f), style = MaterialTheme.typography.bodyMedium)
                    }
                    Surface(color = Color.White.copy(alpha = .1f), shape = RoundedCornerShape(10.dp)) { Text("v0.1", color = Lime, style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp)) }
                }
            }
        }
        item { Text("偏好设置", style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(top = 8.dp, bottom = 2.dp)) }
        item { SettingCard(Icons.Default.Notifications, "学习提醒", "任务未完成和复习积压提醒", reminder) { reminder = it } }
        item { SettingCard(Icons.Default.VolumeUp, "自动发音", "${snapshot.plan.accent}发音 · 点击单词可重播", autoPlay) { autoPlay = it } }
        item { Text("内容与隐私", style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(top = 8.dp, bottom = 2.dp)) }
        item { SimpleSetting(Icons.Default.Lightbulb, "私人联想", "创建只保存在本机的联想句") }
        item { SimpleSetting(Icons.Default.AutoStories, "资源中心", "${ExamCatalog.wordbookName(snapshot.plan.wordbookId)} · 使用手机系统英文语音") }
        item { SimpleSetting(Icons.Default.Lock, "数据与迁移", "加密备份与设备直连迁移（接口已预留）") }
        item { SimpleSetting(Icons.Default.Settings, "隐私说明", "不会上传词级学习数据和私人联想") }
    }
}

@Composable
private fun SettingCard(icon: ImageVector, title: String, detail: String, checked: Boolean, onChecked: (Boolean) -> Unit) {
    Surface(shape = RoundedCornerShape(18.dp), color = Paper, modifier = Modifier.border(1.dp, Line, RoundedCornerShape(18.dp))) {
        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = Forest)
            Column(Modifier.weight(1f).padding(horizontal = 13.dp)) { Text(title, fontWeight = FontWeight.Bold); Text(detail, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant) }
            Switch(checked, onChecked)
        }
    }
}

@Composable
private fun SimpleSetting(icon: ImageVector, title: String, detail: String) {
    Surface(shape = RoundedCornerShape(18.dp), color = Paper, modifier = Modifier.border(1.dp, Line, RoundedCornerShape(18.dp))) {
        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = Forest)
            Column(Modifier.padding(start = 13.dp)) { Text(title, fontWeight = FontWeight.Bold); Text(detail, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant) }
        }
    }
}

@Composable
private fun LearningScreen(
    session: SessionUiState,
    onBack: () -> Unit,
    onSpeak: (String, Boolean) -> Unit,
    onRate: (SelfRating) -> Unit,
    onFlip: () -> Unit,
    onContinueMnemonic: () -> Unit,
    onAnswer: (String) -> Unit,
    onNext: () -> Unit,
    onFinish: () -> Unit
) {
    val total = when (session.phase) {
        SessionPhase.REVIEW -> session.reviews.size
        SessionPhase.NEW_SELF, SessionPhase.MNEMONIC, SessionPhase.QUIZ -> session.newWords.size
        SessionPhase.RESULT -> 1
    }.coerceAtLeast(1)
    val progress = if (session.phase == SessionPhase.RESULT) 1f else (session.index + 1).toFloat() / total
    Scaffold(
        containerColor = Paper,
        topBar = {
            Surface(color = Paper) {
                Column(Modifier.statusBarsPadding().padding(horizontal = 16.dp, vertical = 10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onBack, modifier = Modifier.size(42.dp).border(1.dp, Line, CircleShape)) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "保存并退出", modifier = Modifier.size(20.dp)) }
                        Text(session.progressLabel, modifier = Modifier.weight(1f), textAlign = TextAlign.Center, style = MaterialTheme.typography.labelLarge)
                        Text("联词", modifier = Modifier.width(42.dp), textAlign = TextAlign.End, color = Forest.copy(alpha = .46f), fontWeight = FontWeight.Black, fontSize = 12.sp)
                    }
                    LinearProgressIndicator(progress = progress, modifier = Modifier.fillMaxWidth().padding(top = 13.dp).height(4.dp).clip(CircleShape), color = Forest, trackColor = Line)
                }
            }
        }
    ) { padding ->
        AnimatedContent(session.phase, label = "learning-phase", modifier = Modifier.padding(padding)) { phase ->
            when (phase) {
                SessionPhase.REVIEW, SessionPhase.QUIZ -> QuestionScreen(session, onSpeak, onAnswer, onNext)
                SessionPhase.NEW_SELF -> SelfRatingScreen(requireNotNull(session.currentWord), onSpeak, onRate)
                SessionPhase.MNEMONIC -> MnemonicScreen(requireNotNull(session.currentWord), session.showBack, onSpeak, onFlip, onContinueMnemonic)
                SessionPhase.RESULT -> ResultScreen(session, onFinish)
            }
        }
    }
}

@Composable
private fun QuestionScreen(session: SessionUiState, onSpeak: (String, Boolean) -> Unit, onAnswer: (String) -> Unit, onNext: () -> Unit) {
    val word = requireNotNull(session.currentWord)
    Column(Modifier.fillMaxSize().padding(horizontal = 22.dp, vertical = 14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Spacer(Modifier.height(30.dp))
        Text(if (session.phase == SessionPhase.REVIEW) "MEANING CHECK" else "QUICK RECALL", color = Forest.copy(alpha = .5f), fontSize = 11.sp, fontWeight = FontWeight.Black, letterSpacing = 1.6.sp)
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 16.dp)) {
            Text(word.spelling, fontSize = 48.sp, lineHeight = 54.sp, fontWeight = FontWeight.Black, letterSpacing = (-1).sp)
            IconButton(onClick = { onSpeak(word.spelling, false) }, modifier = Modifier.padding(start = 5.dp).size(42.dp).background(Mint, CircleShape)) { Icon(Icons.Default.VolumeUp, "播放发音", tint = Forest, modifier = Modifier.size(19.dp)) }
        }
        Text(word.ipaUs, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyLarge)
        Spacer(Modifier.weight(1f))
        Column(verticalArrangement = Arrangement.spacedBy(11.dp)) {
            session.options.forEachIndexed { index, option ->
                val feedback = session.feedback
                val isCorrectAnswer = feedback != null && option == feedback.correctAnswer
                val isWrongSelected = feedback != null && option == feedback.selected && !feedback.correct
                val container = when { isCorrectAnswer -> Mint; isWrongSelected -> Coral.copy(alpha = .13f); else -> Paper }
                val border = when { isCorrectAnswer -> Forest; isWrongSelected -> Coral; else -> Line }
                Surface(
                    modifier = Modifier.fillMaxWidth().height(62.dp).border(1.dp, border, RoundedCornerShape(18.dp)).clickable(enabled = feedback == null) { onAnswer(option) },
                    shape = RoundedCornerShape(18.dp), color = container
                ) {
                    Row(Modifier.padding(horizontal = 18.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(28.dp).clip(CircleShape).background(if (isCorrectAnswer) Forest else Cream), contentAlignment = Alignment.Center) {
                            Text(('A'.code + index).toChar().toString(), fontWeight = FontWeight.Black, color = if (isCorrectAnswer) Lime else Forest, fontSize = 12.sp)
                        }
                        Text(option.quizLabel(), Modifier.padding(start = 15.dp).weight(1f), fontWeight = FontWeight.Medium, fontSize = 14.sp, maxLines = 2)
                        if (isCorrectAnswer) Icon(Icons.Default.Check, null, tint = Forest)
                    }
                }
            }
        }
        AnimatedVisibility(session.feedback?.correct == false) {
            Column(Modifier.fillMaxWidth().padding(top = 14.dp)) {
                Text("记忆提示：${word.mnemonicText()}", color = Coral, fontSize = 13.sp)
                Button(onClick = onNext, Modifier.fillMaxWidth().padding(top = 10.dp)) { Text("继续") }
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun SelfRatingScreen(word: WordEntity, onSpeak: (String, Boolean) -> Unit, onRate: (SelfRating) -> Unit) {
    Column(Modifier.fillMaxSize().padding(horizontal = 22.dp, vertical = 18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Spacer(Modifier.weight(1f))
        Text("FIRST IMPRESSION", color = Forest.copy(alpha = .5f), fontSize = 11.sp, fontWeight = FontWeight.Black, letterSpacing = 1.6.sp)
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 15.dp)) {
            Text(word.spelling, fontSize = 50.sp, lineHeight = 56.sp, fontWeight = FontWeight.Black, letterSpacing = (-1).sp)
            IconButton(onClick = { onSpeak(word.spelling, false) }, modifier = Modifier.padding(start = 6.dp).background(Mint, CircleShape)) { Icon(Icons.Default.VolumeUp, "播放", tint = Forest) }
        }
        Text("你认识这个词吗？", style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(top = 12.dp))
        Spacer(Modifier.weight(1f))
        Button(onClick = { onRate(SelfRating.KNOW) }, Modifier.fillMaxWidth().height(58.dp), shape = RoundedCornerShape(18.dp), colors = ButtonDefaults.buttonColors(containerColor = Forest)) { Text("认识，直接测试", fontWeight = FontWeight.Bold) }
        OutlinedButton(onClick = { onRate(SelfRating.FUZZY) }, Modifier.fillMaxWidth().height(66.dp).padding(top = 8.dp), shape = RoundedCornerShape(18.dp), border = androidx.compose.foundation.BorderStroke(1.dp, Line)) { Text("有点模糊") }
        OutlinedButton(onClick = { onRate(SelfRating.UNKNOWN) }, Modifier.fillMaxWidth().height(66.dp).padding(top = 8.dp), shape = RoundedCornerShape(18.dp), border = androidx.compose.foundation.BorderStroke(1.dp, Line)) { Text("完全不认识") }
        Spacer(Modifier.height(20.dp))
    }
}

@Composable
private fun MnemonicScreen(word: WordEntity, showBack: Boolean, onSpeak: (String, Boolean) -> Unit, onFlip: () -> Unit, onContinue: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(horizontal = 18.dp, vertical = 12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Row(Modifier.fillMaxWidth().padding(bottom = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(if (showBack) "单词详情" else "联想记忆", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.weight(1f))
            TextButton(onClick = onFlip) { Text(if (showBack) "返回联想" else "查看详情") }
        }
        Card(
            modifier = Modifier.fillMaxWidth().weight(1f),
            shape = RoundedCornerShape(32.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFCF5)),
            border = androidx.compose.foundation.BorderStroke(1.dp, Line)
        ) {
            AnimatedContent(showBack, label = "card-flip") { back ->
                if (!back) MnemonicFront(word, onSpeak) else MnemonicBack(word, onSpeak)
            }
        }
        Button(onClick = onContinue, Modifier.fillMaxWidth().height(72.dp).padding(top = 14.dp), shape = RoundedCornerShape(18.dp), colors = ButtonDefaults.buttonColors(containerColor = Lime, contentColor = Forest)) {
            Text("记住了，继续", fontWeight = FontWeight.Black)
            Spacer(Modifier.weight(1f))
            Text("→", fontSize = 20.sp)
        }
    }
}

@Composable
private fun MnemonicFront(word: WordEntity, onSpeak: (String, Boolean) -> Unit) {
    val mnemonicRed = Color(0xFF8B3E39)
    Column(Modifier.fillMaxSize().padding(horizontal = 28.dp, vertical = 28.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text("中文联想拆词", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelMedium)
        Text(
            text = annotatedMnemonicSplit(word.splitLogic),
            color = mnemonicRed,
            fontSize = 24.sp,
            lineHeight = 35.sp,
            textAlign = TextAlign.Center,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(top = 24.dp)
        )
        Text(
            text = word.mnemonicText(),
            color = mnemonicRed,
            fontSize = 20.sp,
            lineHeight = 31.sp,
            textAlign = TextAlign.Center,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(top = 16.dp)
        )
        Spacer(Modifier.weight(1f))
        Divider(Modifier.width(54.dp), color = mnemonicRed.copy(alpha = .28f))
        Text(
            text = "${word.spelling}（${word.meaning.quizLabel()} ${word.partOfSpeech}）",
            color = mnemonicRed,
            fontSize = 21.sp,
            lineHeight = 30.sp,
            textAlign = TextAlign.Center,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(top = 22.dp)
        )
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 8.dp)) {
            Text(word.ipaUs, color = mnemonicRed, fontSize = 18.sp, fontWeight = FontWeight.Medium)
            IconButton(onClick = { onSpeak(word.spelling, false) }, modifier = Modifier.padding(start = 6.dp).size(38.dp).background(Mint, CircleShape)) {
                Icon(Icons.Default.VolumeUp, "播放发音", tint = Forest, modifier = Modifier.size(18.dp))
            }
        }
        Text("联想帮助记忆，标准发音以音频和音标为准", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp, modifier = Modifier.padding(top = 16.dp, bottom = 4.dp))
    }
}

private fun annotatedMnemonicSplit(value: String) = buildAnnotatedString {
    val pattern = Regex("([^()]+)\\(([^)]+)\\)")
    var cursor = 0
    pattern.findAll(value).forEach { match ->
        if (match.range.first > cursor) append(value.substring(cursor, match.range.first))
        append(match.groupValues[1].trim())
        withStyle(SpanStyle(fontSize = 15.sp, fontWeight = FontWeight.Medium)) {
            append(" (${match.groupValues[2]}) ")
        }
        cursor = match.range.last + 1
    }
    if (cursor < value.length) append(value.substring(cursor))
}

@Composable
private fun MnemonicBack(word: WordEntity, onSpeak: (String, Boolean) -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(26.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) { Text(word.spelling, fontSize = 34.sp, fontWeight = FontWeight.Black); Text("${word.partOfSpeech} ${word.meaning}", fontSize = 18.sp, fontWeight = FontWeight.Bold) }
            IconButton(onClick = { onSpeak(word.spelling, false) }) { Icon(Icons.Default.VolumeUp, "美式发音") }
        }
        Text(word.ipaUs, color = MaterialTheme.colorScheme.onSurfaceVariant)
        if (word.splitLogic.isNotBlank()) DetailBlock("拆词逻辑", word.splitLogic)
        if (word.roots.isNotBlank()) DetailBlock("词根词缀", word.roots)
        if (word.example.isNotBlank()) {
            DetailBlock("例句", word.example)
            Text(word.translation, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 5.dp))
        }
    }
}

@Composable
private fun DetailBlock(title: String, content: String) {
    Text(title, color = Forest, fontWeight = FontWeight.Bold, fontSize = 13.sp, modifier = Modifier.padding(top = 24.dp))
    Text(content, fontSize = 16.sp, lineHeight = 24.sp, modifier = Modifier.padding(top = 6.dp))
}

private fun WordEntity.mnemonicText(): String = officialMnemonic.ifBlank {
    "跟读 ${ipaUs}，把 ${spelling} 和「${meaning.quizLabel()}」连接起来。"
}

private fun String.quizLabel(): String {
    val compact = replace(Regex("^[A-Za-z.&/]+\\s*"), "").trim()
    val parts = compact.split('；', ';').filter { it.isNotBlank() }.take(2)
    return parts.joinToString("；").ifBlank { compact }.take(44)
}

@Composable
private fun ResultScreen(session: SessionUiState, onFinish: () -> Unit) {
    val rate = if (session.answerCount == 0) 100 else session.correctCount * 100 / session.answerCount
    val minutes = ((System.currentTimeMillis() - session.startedAt) / 60_000L).coerceAtLeast(1)
    Column(Modifier.fillMaxSize().padding(28.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Spacer(Modifier.weight(1f))
        Box(Modifier.size(88.dp).clip(CircleShape).background(Lime), contentAlignment = Alignment.Center) { Icon(Icons.Default.Check, null, tint = Forest, modifier = Modifier.size(46.dp)) }
        Text("今日学习完成", fontSize = 29.sp, fontWeight = FontWeight.Black, modifier = Modifier.padding(top = 22.dp))
        Text("有错误也没关系，调度器会安排它们再次出现", color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 7.dp))
        Row(Modifier.fillMaxWidth().padding(top = 34.dp), horizontalArrangement = Arrangement.SpaceAround) {
            Metric("正确率", "$rate", "%")
            Metric("答题", session.answerCount.toString(), "次")
            Metric("有效学习", minutes.toString(), "分钟")
        }
        Spacer(Modifier.weight(1f))
        Button(onClick = onFinish, Modifier.fillMaxWidth().height(56.dp), shape = RoundedCornerShape(18.dp), colors = ButtonDefaults.buttonColors(containerColor = Forest)) { Text("回到首页", fontWeight = FontWeight.Bold) }
        Spacer(Modifier.height(20.dp))
    }
}
