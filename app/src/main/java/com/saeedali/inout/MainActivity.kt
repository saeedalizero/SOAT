package com.saeedali.inout

import android.os.Bundle
import android.os.Build
import android.content.res.Configuration
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.snapshots.SnapshotStateMap
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale


@OptIn(ExperimentalTextApi::class)
private val SOATFontFamily = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
    FontFamily(
        Font(R.font.robotoflex, FontWeight.W100, variationSettings = FontVariation.Settings(FontWeight.W100, FontStyle.Normal, FontVariation.width(100f), FontVariation.Setting("GRAD", 0f), FontVariation.Setting("opsz", 14f))),
        Font(R.font.robotoflex, FontWeight.W200, variationSettings = FontVariation.Settings(FontWeight.W200, FontStyle.Normal, FontVariation.width(100f), FontVariation.Setting("GRAD", 0f), FontVariation.Setting("opsz", 14f))),
        Font(R.font.robotoflex, FontWeight.W300, variationSettings = FontVariation.Settings(FontWeight.W300, FontStyle.Normal, FontVariation.width(100f), FontVariation.Setting("GRAD", 0f), FontVariation.Setting("opsz", 14f))),
        Font(R.font.robotoflex, FontWeight.W400, variationSettings = FontVariation.Settings(FontWeight.W400, FontStyle.Normal, FontVariation.width(100f), FontVariation.Setting("GRAD", 0f), FontVariation.Setting("opsz", 14f))),
        Font(R.font.robotoflex, FontWeight.W500, variationSettings = FontVariation.Settings(FontWeight.W500, FontStyle.Normal, FontVariation.width(100f), FontVariation.Setting("GRAD", 0f), FontVariation.Setting("opsz", 14f))),
        Font(R.font.robotoflex, FontWeight.W600, variationSettings = FontVariation.Settings(FontWeight.W600, FontStyle.Normal, FontVariation.width(100f), FontVariation.Setting("GRAD", 0f), FontVariation.Setting("opsz", 14f))),
        Font(R.font.robotoflex, FontWeight.W700, variationSettings = FontVariation.Settings(FontWeight.W700, FontStyle.Normal, FontVariation.width(100f), FontVariation.Setting("GRAD", 0f), FontVariation.Setting("opsz", 14f))),
        Font(R.font.robotoflex, FontWeight.W800, variationSettings = FontVariation.Settings(FontWeight.W800, FontStyle.Normal, FontVariation.width(100f), FontVariation.Setting("GRAD", 0f), FontVariation.Setting("opsz", 14f))),
        Font(R.font.robotoflex, FontWeight.W900, variationSettings = FontVariation.Settings(FontWeight.W900, FontStyle.Normal, FontVariation.width(100f), FontVariation.Setting("GRAD", 0f), FontVariation.Setting("opsz", 14f)))
    )
} else {
    FontFamily.SansSerif
}

private val SOATTypography = Typography(fontFamily = SOATFontFamily)

private data class DayRecord(
    val status: String = "",
    val checkIn: String = "",
    val checkOut: String = ""
)

private val Purple = Color(0xFF5B3CC4)
private val Teal = Color(0xFF006A60)
private val Pink = Color(0xFFA8326B)
private val Amber = Color(0xFF7D5700)

class MainActivity : ComponentActivity() {
    private val records = mutableStateMapOf<String, DayRecord>()
    private var officeDays by mutableIntStateOf(3)
    private var darkTheme by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("inout_attendance", MODE_PRIVATE)
        officeDays = prefs.getInt("office_days", 3).coerceIn(1, 5)
        val systemDark = (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES
        darkTheme = prefs.getBoolean("theme_dark", systemDark)
        prefs.all.forEach { (key, value) ->
            if (key.matches(Regex("\\d{4}-\\d{2}-\\d{2}")) && value is String) {
                records[key] = DayRecord(
                    status = value.lowercase(Locale.US),
                    checkIn = prefs.getString("${key}_in", "") ?: "",
                    checkOut = prefs.getString("${key}_out", "") ?: ""
                )
            }
        }
        setContent {
            SOATTheme(darkTheme) {
                SOATHome(
                    records = records,
                    officeDays = officeDays,
                    darkTheme = darkTheme,
                    onThemeChange = {
                        darkTheme = it
                        prefs.edit().putBoolean("theme_dark", it).apply()
                        updateSystemBars(it)
                    },
                    onOfficeDaysChange = {
                        officeDays = it
                        prefs.edit().putInt("office_days", it).apply()
                    },
                    onRecordChange = { date, record ->
                        if (record == null) {
                            records.remove(date)
                            prefs.edit().remove(date).remove("${date}_in").remove("${date}_out").apply()
                        } else {
                            records[date] = record
                            prefs.edit().putString(date, record.status)
                                .putString("${date}_in", record.checkIn)
                                .putString("${date}_out", record.checkOut).apply()
                        }
                    },
                )
            }
        }
        updateSystemBars(darkTheme)
    }

    private fun updateSystemBars(dark: Boolean) {
        window.statusBarColor = if (dark) android.graphics.Color.rgb(20, 18, 24) else android.graphics.Color.rgb(253, 247, 255)
        window.navigationBarColor = if (dark) android.graphics.Color.rgb(20, 18, 24) else android.graphics.Color.rgb(253, 247, 255)
        window.decorView.systemUiVisibility = if (dark) 0 else android.view.View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or android.view.View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
    }
}

@Composable
private fun SOATTheme(dark: Boolean, content: @Composable () -> Unit) {
    // Palette follows the uploaded HTML reference in both themes.
    val light = lightColorScheme(
        primary = Purple, onPrimary = Color.White,
        primaryContainer = Color(0xFFE7DEFF), onPrimaryContainer = Color(0xFF1C0062),
        secondary = Teal, onSecondary = Color.White,
        secondaryContainer = Color(0xFF9EF2E3), onSecondaryContainer = Color(0xFF00201C),
        tertiary = Pink, onTertiary = Color.White,
        tertiaryContainer = Color(0xFFFFD9E6), onTertiaryContainer = Color(0xFF3E0022),
        errorContainer = Color(0xFFF9DEDC), onErrorContainer = Color(0xFF8C1D18),
        surface = Color(0xFFFDF7FF), onSurface = Color(0xFF1D1B21),
        surfaceVariant = Color(0xFFE8E1EE), onSurfaceVariant = Color(0xFF49454F),
        background = Color(0xFFFDF7FF)
    )
    val night = darkColorScheme(
        primary = Color(0xFFCBBeFF), onPrimary = Color(0xFF2D0C8F),
        primaryContainer = Color(0xFF4320AB), onPrimaryContainer = Color(0xFFE7DEFF),
        secondary = Color(0xFF82D5C8), onSecondary = Color(0xFF00201C),
        secondaryContainer = Color(0xFF005048), onSecondaryContainer = Color(0xFF9EF2E3),
        tertiary = Color(0xFFFFB0CD), onTertiary = Color(0xFF3E0022),
        tertiaryContainer = Color(0xFF881252), onTertiaryContainer = Color(0xFFFFD9E6),
        surface = Color(0xFF141218), onSurface = Color(0xFFE6E0E9),
        surfaceVariant = Color(0xFF36343B), onSurfaceVariant = Color(0xFFCAC4D0),
        background = Color(0xFF141218)
    )
    MaterialExpressiveTheme(
        colorScheme = if (dark) night else light,
        typography = SOATTypography,
        motionScheme = MotionScheme.expressive(),
        content = {
            CompositionLocalProvider(LocalContentColor provides (if (dark) night.onSurface else light.onSurface)) {
                content()
            }
        }
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SOATHome(
    records: SnapshotStateMap<String, DayRecord>,
    officeDays: Int,
    darkTheme: Boolean,
    onThemeChange: (Boolean) -> Unit,
    onOfficeDaysChange: (Int) -> Unit,
    onRecordChange: (String, DayRecord?) -> Unit
) {
    val today = remember { Calendar.getInstance() }
    var selectedKey by remember { mutableStateOf(dateKey(today)) }
    var month by remember { mutableStateOf(Calendar.getInstance().apply { set(Calendar.DAY_OF_MONTH, 1) }) }
    val selected = records[selectedKey] ?: DayRecord()
    var timePickerTarget by remember { mutableStateOf<String?>(null) }
    val monthRecords = records.filterKeys { it.startsWith(monthKey(month)) }
    val officeCount = monthRecords.count { (key, record) -> key <= dateKey(today) && record.status == "office" }
    val homeCount = monthRecords.count { (key, record) -> key <= dateKey(today) && record.status == "home" }
    val leaveCount = monthRecords.count { it.value.status == "leave" }
    val holidayCount = monthRecords.count { it.value.status == "holiday" }
    val scheduled = countWorkdays(month, monthRecords)
    val goal = kotlin.math.ceil(scheduled * officeDays / 5.0).toInt()
    val remaining = (goal - officeCount).coerceAtLeast(0)
    val remainingWorkdays = countRemainingWeekdays(month, today, records)
    val progress by animateFloatAsState(if (goal == 0) 0f else (officeCount.toFloat() / goal).coerceIn(0f, 1f), label = "attendanceProgress")
    val isToday = selectedKey == dateKey(today)
    val isOffice = selected.status == "office"
    val punchIsOut = isOffice && selected.checkIn.isNotBlank() && selected.checkOut.isBlank()
    val punchIsDone = isOffice && selected.checkIn.isNotBlank() && selected.checkOut.isNotBlank()
    val punchInteractionSource = remember { MutableInteractionSource() }
    val punchPressed by punchInteractionSource.collectIsPressedAsState()
    val punchBaseRadius = if (punchIsOut || punchIsDone) 36.dp else 60.dp
    // Match the uploaded HTML CSS transition exactly:
    // transition: 350ms cubic-bezier(.34,1.56,.64,1)
    val punchEasing = remember { CubicBezierEasing(0.34f, 1.56f, 0.64f, 1f) }
    // In the HTML, #punch[data-state=out] is declared after #punch:active,
    // so Check out keeps its 36dp corners; only Check in tucks to 24dp.
    val punchPressedRadius = if (punchPressed && !punchIsOut && !punchIsDone) 24.dp else punchBaseRadius
    val punchRadius by animateDpAsState(
        targetValue = punchPressedRadius,
        animationSpec = tween(durationMillis = 350, easing = punchEasing),
        label = "punchCorner"
    )
    val punchScale by animateFloatAsState(
        targetValue = if (punchPressed) 0.95f else 1f,
        animationSpec = tween(durationMillis = 350, easing = punchEasing),
        label = "punchScale"
    )
    val punchContainerColor by animateColorAsState(
        targetValue = when {
            punchIsOut -> MaterialTheme.colorScheme.tertiary
            punchIsDone -> MaterialTheme.colorScheme.surfaceVariant
            else -> MaterialTheme.colorScheme.primary
        },
        animationSpec = tween(durationMillis = 200),
        label = "punchContainerColor"
    )
    val punchContentColor by animateColorAsState(
        targetValue = when {
            punchIsOut -> if (darkTheme) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.onTertiary
            punchIsDone -> MaterialTheme.colorScheme.onSurfaceVariant
            else -> MaterialTheme.colorScheme.onPrimary
        },
        animationSpec = tween(durationMillis = 200),
        label = "punchContentColor"
    )
    val totalMinutes = monthRecords.filter { it.key <= dateKey(today) && it.value.status == "office" }
        .entries.sumOf { (_, record) -> durationMinutes(record.checkIn, record.checkOut) }
    val hoursText = buildString {
        append(totalMinutes / 60).append("h")
        if (totalMinutes % 60 != 0) append(" ").append(totalMinutes % 60).append("m")
    }

    BoxWithConstraints(Modifier.fillMaxSize()) {
        // Scale the same composition from available width and height.
        // The clamp keeps compact phones readable and avoids oversized tablet UI.
        val baseDensity = LocalDensity.current
        val responsiveScale = minOf(maxWidth.value / 400f, maxHeight.value / 820f)
            .coerceIn(0.88f, 1.12f)

        CompositionLocalProvider(
            LocalDensity provides Density(
                density = baseDensity.density * responsiveScale,
                fontScale = baseDensity.fontScale
            )
        ) {
            Box(
                Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
                contentAlignment = Alignment.TopCenter
            ) {
                Column(
                    Modifier.fillMaxWidth()
                        .widthIn(max = (440f / responsiveScale).dp)
                        .background(MaterialTheme.colorScheme.background)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 18.dp)
                        .padding(top = 18.dp, bottom = 28.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
        Row(verticalAlignment = Alignment.Top, modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.weight(1f)) {
                Text(if (isToday) "Today" else dayName(selectedKey), style = MaterialTheme.typography.headlineLargeEmphasized, color = MaterialTheme.colorScheme.primary)
                Text(displayDate(selectedKey, isToday), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            FilledTonalIconButton(
                onClick = { onThemeChange(!darkTheme) },
                modifier = Modifier.size(52.dp)
            ) {
                Icon(painter = painterResource(if (darkTheme) R.drawable.ic_light_mode else R.drawable.ic_dark_mode), contentDescription = "Switch theme")
            }
        }


        if (isToday) {
            Box(
                modifier = Modifier.fillMaxWidth()
                    .height(120.dp)
                    .graphicsLayer {
                        scaleX = punchScale
                        scaleY = punchScale
                    }
                    .clip(RoundedCornerShape(punchRadius))
                    .background(punchContainerColor)
                    .clickable(
                        interactionSource = punchInteractionSource,
                        indication = null,
                        enabled = !punchIsDone,
                        role = Role.Button
                    ) {
                        val now = Calendar.getInstance()
                        val time = String.format(Locale.US, "%02d:%02d", now.get(Calendar.HOUR_OF_DAY), now.get(Calendar.MINUTE))
                        val updated = if (isOffice && selected.checkIn.isNotBlank() && selected.checkOut.isBlank()) {
                            selected.copy(checkOut = time)
                        } else {
                            selected.copy(status = "office", checkIn = time, checkOut = "")
                        }
                        onRecordChange(selectedKey, updated)
                    },
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        painter = painterResource(
                            when {
                                punchIsDone -> R.drawable.ic_task_alt
                                punchIsOut -> R.drawable.ic_logout
                                else -> R.drawable.ic_login
                            }
                        ),
                        contentDescription = null,
                        tint = punchContentColor,
                        modifier = Modifier.size(34.dp)
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(
                        when {
                            punchIsDone -> "Checked out"
                            punchIsOut -> "Check out"
                            else -> "Check in"
                        },
                        color = punchContentColor,
                        style = MaterialTheme.typography.titleLargeEmphasized
                    )
                }
            }
        }

        StatusButtonGroup(current = selected.status, darkTheme = darkTheme) { status ->
            val updated = if (status == "office") {
                selected.copy(status = status)
            } else {
                selected.copy(status = status, checkIn = "", checkOut = "")
            }
            onRecordChange(selectedKey, updated)
        }

        if (isOffice) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TimeTile("In", selected.checkIn, Modifier.weight(1f)) { timePickerTarget = "in" }
                TimeTile("Out", selected.checkOut, Modifier.weight(1f)) { timePickerTarget = "out" }
            }
        }
        if (selected.status.isNotEmpty()) {
            TextButton(onClick = { onRecordChange(selectedKey, null) }, modifier = Modifier.align(Alignment.End)) {
                Icon(painter = painterResource(R.drawable.ic_delete), contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Clear this day")
            }
        }

        Surface(
            color = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            shape = RoundedCornerShape(36.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(Modifier.padding(horizontal = 20.dp, vertical = 22.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    ProgressBadge(officeCount.toString())
                    Spacer(Modifier.width(18.dp))
                    Column(Modifier.weight(1f)) {
                        Text("of $goal office days", style = MaterialTheme.typography.titleLargeEmphasized)
                        Spacer(Modifier.height(5.dp))
                        Text(
                            when {
                                remaining == 0 -> "Target met this month."
                                monthKey(month) < dateKey(today).take(7) -> "$remaining short of the target."
                                else -> "$remaining to go, $remainingWorkdays workdays left."
                            },
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
                Spacer(Modifier.height(18.dp))
                AttendanceWave(progress = progress)
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                MetricTile(homeCount.toString(), "Home days", Modifier.weight(1f), MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.colorScheme.onSecondaryContainer,
                    RoundedCornerShape(topStart = 36.dp, topEnd = 12.dp, bottomStart = 12.dp, bottomEnd = 12.dp))
                MetricTile(leaveCount.toString(), "Leave days", Modifier.weight(1f), MaterialTheme.colorScheme.tertiaryContainer, MaterialTheme.colorScheme.onTertiaryContainer,
                    RoundedCornerShape(topStart = 12.dp, topEnd = 36.dp, bottomStart = 12.dp, bottomEnd = 12.dp))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                MetricTile(holidayCount.toString(), "Holidays", Modifier.weight(1f), if (darkTheme) Color(0xFF5E4100) else Color(0xFFFFDEA8), if (darkTheme) Color(0xFFFFDEA8) else Color(0xFF271900),
                    RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp, bottomStart = 36.dp, bottomEnd = 12.dp))
                MetricTile(hoursText, "Office hours", Modifier.weight(1f), MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.onSurfaceVariant,
                    RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp, bottomStart = 12.dp, bottomEnd = 36.dp))
            }
        }

        Card(
            shape = RoundedCornerShape(32.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(Modifier.padding(18.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(month.formatMonth(), style = MaterialTheme.typography.titleLargeEmphasized, modifier = Modifier.weight(1f))
                    FilledTonalIconButton(
                        onClick = {
                            month = (month.clone() as Calendar).apply { add(Calendar.MONTH, -1) }
                            selectedKey = dateKey(month)
                        },
                        modifier = Modifier
                    ) { Icon(painter = painterResource(R.drawable.ic_chevron_left), contentDescription = "Previous month") }
                    Spacer(Modifier.width(5.dp))
                    FilledTonalIconButton(
                        onClick = {
                            month = (month.clone() as Calendar).apply { add(Calendar.MONTH, 1) }
                            selectedKey = dateKey(month)
                        },
                        modifier = Modifier
                    ) { Icon(painter = painterResource(R.drawable.ic_chevron_right), contentDescription = "Next month") }
                }
                Spacer(Modifier.height(10.dp))
                Row {
                    listOf("M", "T", "W", "T", "F", "S", "S").forEach {
                        Text(it, modifier = Modifier.weight(1f), textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelLargeEmphasized)
                    }
                }
                Spacer(Modifier.height(8.dp))
                val firstDay = month.clone() as Calendar
                firstDay.set(Calendar.DAY_OF_MONTH, 1)
                val offset = (firstDay.get(Calendar.DAY_OF_WEEK) + 5) % 7
                val days = month.getActualMaximum(Calendar.DAY_OF_MONTH)
                val rows = (offset + days + 6) / 7
                repeat(rows) { week ->
                    Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        repeat(7) { col ->
                            val day = week * 7 + col - offset + 1
                            if (day in 1..days) {
                                val date = (month.clone() as Calendar).apply { set(Calendar.DAY_OF_MONTH, day) }
                                val key = dateKey(date)
                                val record = records[key]
                                CalendarDay(
                                    day = day,
                                    status = record?.status.orEmpty(),
                                    selected = key == selectedKey,
                                    today = key == dateKey(today),
                                    future = key > dateKey(today),
                                    darkTheme = darkTheme,
                                    modifier = Modifier.weight(1f)
                                ) { selectedKey = key }
                            } else {
                                Spacer(Modifier.weight(1f).height(48.dp))
                            }
                        }
                    }
                    Spacer(Modifier.height(3.dp))
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Office days a week", style = MaterialTheme.typography.titleLargeEmphasized)



            val officeDayInteractions = remember { List(5) { MutableInteractionSource() } }
            // Reference: only the two outside ends of the connected selector are
            // strongly rounded; inner joins stay compact. The selected option morphs
            // into a full capsule.
            val officeDayPillShapes = (0 until 5).map { index ->
                val itemShape = when (index) {
                    0 -> RoundedCornerShape(
                        topStart = 26.dp, bottomStart = 26.dp,
                        topEnd = 8.dp, bottomEnd = 8.dp
                    )
                    4 -> RoundedCornerShape(
                        topStart = 8.dp, bottomStart = 8.dp,
                        topEnd = 26.dp, bottomEnd = 26.dp
                    )
                    else -> RoundedCornerShape(8.dp)
                }
                ToggleButtonShapes(
                    shape = itemShape,
                    pressedShape = CircleShape,
                    checkedShape = CircleShape
                )
            }
            ButtonGroup(
                overflowIndicator = { menuState ->
                    ButtonGroupDefaults.OverflowIndicator(menuState = menuState)
                },
                modifier = Modifier.fillMaxWidth().selectableGroup(),
                expandedRatio = 0.18f,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                (1..5).forEachIndexed { index, count ->
                    customItem(
                        buttonGroupContent = {
                            ToggleButton(
                                checked = officeDays == count,
                                onCheckedChange = { checked -> if (checked) onOfficeDaysChange(count) },
                                buttonSize = ToggleButtonSize.Medium,
                                shapes = officeDayPillShapes[index],
                                interactionSource = officeDayInteractions[index],
                                modifier = Modifier.weight(1f)
                                    .animateWidth(officeDayInteractions[index])
                                    .semantics { role = Role.RadioButton },
                                contentPadding = PaddingValues(horizontal = 0.dp)
                            ) {
                                Text(count.toString(), style = MaterialTheme.typography.titleMediumEmphasized)
                            }
                        },
                        menuContent = { _ ->
                            DropdownMenuItem(
                                text = { Text("$count office days per week") },
                                onClick = { onOfficeDaysChange(count) },
                                interactionSource = officeDayInteractions[index]
                            )
                        }
                    )
                }
            }
        }
        Text("SOAT · SAZ Office Attendance Tracker", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
                }
            }
        }
    }

    if (timePickerTarget != null) {
        val initial = if (timePickerTarget == "in") selected.checkIn else selected.checkOut
        val parts = initial.split(":")
        val initialHour = parts.getOrNull(0)?.toIntOrNull()
            ?: Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        val initialMinute = parts.getOrNull(1)?.toIntOrNull()
            ?: Calendar.getInstance().get(Calendar.MINUTE)
        val pickerState = rememberTimePickerState(
            initialHour = initialHour,
            initialMinute = initialMinute,
            is24Hour = false
        )
        VibrantTimePickerDialog(
            onDismissRequest = { timePickerTarget = null },
            confirmButton = {
                TextButton(onClick = {
                    val chosen = String.format(Locale.US, "%02d:%02d", pickerState.hour, pickerState.minute)
                    val updated = if (timePickerTarget == "in") selected.copy(checkIn = chosen)
                    else selected.copy(checkOut = chosen)
                    onRecordChange(selectedKey, updated)
                    timePickerTarget = null
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { timePickerTarget = null }) { Text("Cancel") } }
        ) {
            TimePicker(state = pickerState, shapes = TimePickerDefaults.shapes())
        }
    }

}




@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun StatusButtonGroup(
    current: String,
    darkTheme: Boolean,
    onStatusSelected: (String) -> Unit
) {
    val options = listOf(
        Triple("Office", "office", R.drawable.ic_apartment),
        Triple("Home", "home", R.drawable.ic_home),
        Triple("Leave", "leave", R.drawable.ic_beach_access),
        Triple("Holiday", "holiday", R.drawable.ic_celebration)
    )
    val interactions = remember { List(options.size) { MutableInteractionSource() } }
    // Round the outside ends like the reference segmented control, while
    // keeping the inner joins noticeably tighter.
    val statusPillShapes = options.indices.map { index ->
        val itemShape = when (index) {
            0 -> RoundedCornerShape(
                topStart = 24.dp, bottomStart = 24.dp,
                topEnd = 7.dp, bottomEnd = 7.dp
            )
            options.lastIndex -> RoundedCornerShape(
                topStart = 7.dp, bottomStart = 7.dp,
                topEnd = 24.dp, bottomEnd = 24.dp
            )
            else -> RoundedCornerShape(7.dp)
        }
        ToggleButtonShapes(
            shape = itemShape,
            pressedShape = CircleShape,
            checkedShape = CircleShape
        )
    }
    ButtonGroup(
        overflowIndicator = { menuState ->
            ButtonGroupDefaults.OverflowIndicator(menuState = menuState)
        },
        modifier = Modifier.fillMaxWidth().selectableGroup(),
        expandedRatio = 0.24f,
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        options.forEachIndexed { index, (label, value, iconRes) ->
            customItem(
                buttonGroupContent = {
                    ToggleButton(
                        checked = current == value,
                        onCheckedChange = { checked -> if (checked) onStatusSelected(value) },
                        buttonSize = ToggleButtonSize.Medium,
                        shapes = statusPillShapes[index],
                        interactionSource = interactions[index],
                        colors = ToggleButtonDefaults.colors(
                            checkedContainerColor = when (value) {
                                "office" -> MaterialTheme.colorScheme.primaryContainer
                                "home" -> MaterialTheme.colorScheme.secondaryContainer
                                "leave" -> MaterialTheme.colorScheme.tertiaryContainer
                                else -> if (darkTheme) Color(0xFF5E4100) else Color(0xFFFFDEA8)
                            },
                            checkedContentColor = when (value) {
                                "office" -> MaterialTheme.colorScheme.onPrimaryContainer
                                "home" -> MaterialTheme.colorScheme.onSecondaryContainer
                                "leave" -> MaterialTheme.colorScheme.onTertiaryContainer
                                else -> if (darkTheme) Color(0xFFFFDEA8) else Color(0xFF271900)
                            }
                        ),
                        modifier = Modifier.weight(1f)
                            .animateWidth(interactions[index])
                            .height(68.dp)
                            .semantics { role = Role.RadioButton },
                        icon = {
                            Icon(
                                painter = painterResource(iconRes),
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        contentPadding = PaddingValues(horizontal = 3.dp, vertical = 8.dp)
                    ) {
                        Text(label, style = MaterialTheme.typography.labelMediumEmphasized, maxLines = 1)
                    }
                },
                menuContent = { _ ->
                    DropdownMenuItem(
                        text = { Text(label) },
                        leadingIcon = { Icon(painter = painterResource(iconRes), contentDescription = null) },
                        onClick = { onStatusSelected(value) },
                        interactionSource = interactions[index]
                    )
                }
            )
        }
    }
}

@Composable
private fun TimeTile(label: String, time: String, modifier: Modifier, onClick: () -> Unit) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(18.dp)
    ) {
        Column {
            Column(Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
                Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(time.toDisplayTime(), style = MaterialTheme.typography.titleLargeEmphasized, modifier = Modifier.weight(1f))
                    Icon(painter = painterResource(R.drawable.ic_expand_more), contentDescription = "Choose $label time", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Box(Modifier.fillMaxWidth().height(3.dp).background(MaterialTheme.colorScheme.primary))
        }
    }
}

@Composable
private fun MetricTile(
    value: String,
    label: String,
    modifier: Modifier,
    containerColor: Color,
    contentColor: Color,
    shape: Shape = RoundedCornerShape(24.dp)
) {
    Surface(
        modifier = modifier.height(104.dp),
        shape = shape,
        color = containerColor
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.Center) {
            Text(value, style = MaterialTheme.typography.headlineMediumEmphasized, color = contentColor)
            Text(label, style = MaterialTheme.typography.labelLarge, color = contentColor.copy(alpha = 0.92f))
        }
    }
}

@Composable
private fun CalendarDay(
    day: Int,
    status: String,
    selected: Boolean,
    today: Boolean,
    future: Boolean,
    darkTheme: Boolean,
    modifier: Modifier,
    onClick: () -> Unit
) {
    val animatedCorner by animateDpAsState(
        targetValue = if (selected) 14.dp else 24.dp,
        animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec(),
        label = "calendarDayShape"
    )
    val tint = when (status) {
        "office" -> if (darkTheme) Color(0xFFCBBeFF) else Purple
        "home" -> if (darkTheme) Color(0xFF82D5C8) else Teal
        "leave" -> if (darkTheme) Color(0xFFFFB0CD) else Pink
        "holiday" -> if (darkTheme) Color(0xFFF6BD49) else Amber
        else -> Color.Transparent
    }
    val textColor = if (darkTheme) Color(0xFF141218) else Color.White
    val dayShape = RoundedCornerShape(animatedCorner)
    Box(
        modifier.height(48.dp)
            .alpha(if (future && status.isNotEmpty()) 0.55f else 1f)
            .clip(dayShape)
            .background(if (status.isNotEmpty()) tint else if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent)
            .then(if (selected) Modifier.border(2.dp, MaterialTheme.colorScheme.primary, dayShape) else Modifier)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(day.toString(), color = if (status.isNotEmpty()) textColor else MaterialTheme.colorScheme.onSurface, style = if (today || selected) MaterialTheme.typography.titleSmallEmphasized else MaterialTheme.typography.labelLarge)
        if (today && !selected) {
            Box(Modifier.align(Alignment.BottomCenter).padding(bottom = 4.dp).size(4.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary))
        }
    }
}

@Composable
private fun AttendanceWave(progress: Float) {
    val activeColor = MaterialTheme.colorScheme.primary
    val trackColor = MaterialTheme.colorScheme.surface
    Canvas(Modifier.fillMaxWidth().height(16.dp)) {
        val unit = 1.dp.toPx()
        val start = 3f * unit
        val right = size.width - start
        val end = start + right * progress.coerceIn(0f, 1f)
        val centerY = size.height / 2f
        val amplitude = 4f * unit
        val stroke = Stroke(width = 6f * unit, cap = StrokeCap.Round, join = StrokeJoin.Round)

        val trackStart = if (progress > 0f) minOf(end + 12f * unit, right) else start
        if (trackStart < size.width - start) {
            val track = Path().apply {
                moveTo(trackStart, centerY)
                lineTo(size.width - start, centerY)
            }
            drawPath(track, trackColor, style = stroke)
        }

        if (progress > 0f) {
            val active = Path().apply {
                moveTo(start, centerY)
                var x = start
                while (x < end) {
                    val phase = ((x - start) / (36f * unit)) * (2f * Math.PI.toFloat())
                    lineTo(x, centerY + amplitude * kotlin.math.sin(phase))
                    x += 2f * unit
                }
                val phase = ((end - start) / (36f * unit)) * (2f * Math.PI.toFloat())
                lineTo(end, centerY + amplitude * kotlin.math.sin(phase))
            }
            drawPath(active, activeColor, style = stroke)
        }
    }
}

@Composable
private fun ProgressBadge(value: String) {
    val badgeColor = MaterialTheme.colorScheme.primary
    val badgeTextColor = MaterialTheme.colorScheme.onPrimary
    Box(Modifier.size(112.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val badgePath = Path()
            // Twelve broad scallops match the soft rosette in the reference.
            // Quadratic segments round each crest and valley instead of joining
            // sharp alternating points with straight lines.
            val points = 24
            val centerX = size.width / 2f
            val centerY = size.height / 2f
            val outer = size.minDimension * 0.49f
            val inner = size.minDimension * 0.385f
            val vertices = List(points) { index ->
                val angle = (Math.PI * 2.0 * index / points - Math.PI / 2.0).toFloat()
                val radius = if (index % 2 == 0) outer else inner
                androidx.compose.ui.geometry.Offset(
                    centerX + kotlin.math.cos(angle) * radius,
                    centerY + kotlin.math.sin(angle) * radius
                )
            }
            fun midpoint(a: androidx.compose.ui.geometry.Offset, b: androidx.compose.ui.geometry.Offset) =
                androidx.compose.ui.geometry.Offset((a.x + b.x) / 2f, (a.y + b.y) / 2f)

            val start = midpoint(vertices.last(), vertices.first())
            badgePath.moveTo(start.x, start.y)
            vertices.indices.forEach { index ->
                val current = vertices[index]
                val nextMidpoint = midpoint(current, vertices[(index + 1) % points])
                badgePath.quadraticTo(current.x, current.y, nextMidpoint.x, nextMidpoint.y)
            }
            badgePath.close()
            drawPath(badgePath, badgeColor)
        }
        Text(
            value,
            style = MaterialTheme.typography.displayMediumEmphasized,
            color = badgeTextColor
        )
    }
}

private fun String.toDisplayTime(): String {
    if (isBlank()) return ""
    return runCatching {
        val parts = split(":")
        val hour = parts[0].toInt()
        val minute = parts[1].toInt()
        val amPm = if (hour < 12) "AM" else "PM"
        val displayHour = when (val value = hour % 12) { 0 -> 12; else -> value }
        String.format(Locale.US, "%d:%02d %s", displayHour, minute, amPm)
    }.getOrDefault(this)
}

private fun dateKey(calendar: Calendar): String = String.format(
    Locale.US, "%04d-%02d-%02d", calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH) + 1, calendar.get(Calendar.DAY_OF_MONTH)
)

private fun monthKey(calendar: Calendar): String = String.format(Locale.US, "%04d-%02d", calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH) + 1)

private fun Calendar.formatMonth(): String = SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(time)

private fun displayDate(key: String, today: Boolean): String = runCatching {
    val date = SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(key)
    val pattern = if (today) "EEEE, MMMM d" else "MMMM d, yyyy"
    SimpleDateFormat(pattern, Locale.getDefault()).format(date!!)
}.getOrDefault(key)

private fun dayName(key: String): String = runCatching {
    val date = SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(key)
    SimpleDateFormat("EEEE", Locale.getDefault()).format(date!!)
}.getOrDefault("Selected day")

private fun countWeekdays(month: Calendar): Int {
    val c = month.clone() as Calendar
    c.set(Calendar.DAY_OF_MONTH, 1)
    var total = 0
    for (day in 1..c.getActualMaximum(Calendar.DAY_OF_MONTH)) {
        c.set(Calendar.DAY_OF_MONTH, day)
        if (c.get(Calendar.DAY_OF_WEEK) !in listOf(Calendar.SATURDAY, Calendar.SUNDAY)) total++
    }
    return total
}

private fun countWorkdays(month: Calendar, records: Map<String, DayRecord>): Int {
    val c = month.clone() as Calendar
    c.set(Calendar.DAY_OF_MONTH, 1)
    var total = 0
    for (day in 1..c.getActualMaximum(Calendar.DAY_OF_MONTH)) {
        c.set(Calendar.DAY_OF_MONTH, day)
        val status = records[dateKey(c)]?.status
        if (c.get(Calendar.DAY_OF_WEEK) !in listOf(Calendar.SATURDAY, Calendar.SUNDAY) && status != "leave" && status != "holiday") total++
    }
    return total
}

private fun countRemainingWeekdays(month: Calendar, today: Calendar, records: Map<String, DayRecord>): Int {
    if (month.get(Calendar.YEAR) != today.get(Calendar.YEAR) || month.get(Calendar.MONTH) != today.get(Calendar.MONTH)) return 0
    val c = today.clone() as Calendar
    var total = 0
    while (c.get(Calendar.MONTH) == month.get(Calendar.MONTH)) {
        val key = dateKey(c)
        val status = records[key]?.status
        val isWorkday = c.get(Calendar.DAY_OF_WEEK) !in listOf(Calendar.SATURDAY, Calendar.SUNDAY) && status != "leave" && status != "holiday"
        val isRemaining = (key > dateKey(today) && status != "home") || (key == dateKey(today) && status.isNullOrBlank())
        if (isWorkday && isRemaining) total++
        c.add(Calendar.DAY_OF_MONTH, 1)
    }
    return total
}

private fun durationMinutes(start: String, end: String): Int {
    if (start.isBlank() || end.isBlank()) return 0
    return runCatching {
        val a = start.split(":").let { it[0].toInt() * 60 + it[1].toInt() }
        val b = end.split(":").let { it[0].toInt() * 60 + it[1].toInt() }
        (b - a).coerceAtLeast(0)
    }.getOrDefault(0)
}
