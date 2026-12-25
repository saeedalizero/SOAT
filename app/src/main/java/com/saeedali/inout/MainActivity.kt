package com.saeedali.inout

import android.app.TimePickerDialog
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.BeachAccess
import androidx.compose.material.icons.filled.Celebration
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Login
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.snapshots.SnapshotStateMap
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

private data class DayRecord(
    val status: String = "",
    val checkIn: String = "",
    val checkOut: String = ""
)

private val Purple = Color(0xFF6045C5)
private val Teal = Color(0xFF006B61)
private val Pink = Color(0xFFB93870)
private val Amber = Color(0xFF805800)

/**
 * Expressive press feedback: quick compression followed by a springy return.
 * Material buttons keep their own ripple, semantics and accessibility behavior.
 */
@Composable
private fun bouncePressModifier(interactionSource: MutableInteractionSource): Modifier {
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.94f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessHigh
        ),
        label = "expressivePress"
    )
    return Modifier.graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

class MainActivity : ComponentActivity() {
    private val records = mutableStateMapOf<String, DayRecord>()
    private var officeDays by mutableIntStateOf(5)
    private var darkTheme by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("inout_attendance", MODE_PRIVATE)
        officeDays = prefs.getInt("office_days", 3).coerceIn(1, 5)
        darkTheme = prefs.getBoolean("theme_dark", false)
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
                    onPickTime = { initial, onPicked ->
                        val parts = initial.split(":")
                        val hour = parts.getOrNull(0)?.toIntOrNull() ?: Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
                        val minute = parts.getOrNull(1)?.toIntOrNull() ?: Calendar.getInstance().get(Calendar.MINUTE)
                        TimePickerDialog(this, { _, h, m -> onPicked(String.format(Locale.US, "%02d:%02d", h, m)) }, hour, minute, true).show()
                    }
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
    val light = lightColorScheme(
        primary = Purple, onPrimary = Color.White, primaryContainer = Color(0xFFE7DEFF),
        onPrimaryContainer = Color(0xFF24105F), secondary = Teal,
        secondaryContainer = Color(0xFF9EF2E3), onSecondaryContainer = Color(0xFF00201C),
        tertiary = Pink, tertiaryContainer = Color(0xFFFFD9E6), onTertiaryContainer = Color(0xFF3E0022),
        surface = Color(0xFFFDF7FF), onSurface = Color(0xFF1D1B21),
        surfaceVariant = Color(0xFFEAE4EE), onSurfaceVariant = Color(0xFF49454F),
        background = Color(0xFFFDF7FF)
    )
    val night = darkColorScheme(
        primary = Color(0xFFCBBDFF), onPrimary = Color(0xFF30118A),
        primaryContainer = Color(0xFF4320AB), onPrimaryContainer = Color(0xFFE7DEFF),
        secondary = Color(0xFF82D5C8), secondaryContainer = Color(0xFF005048),
        onSecondaryContainer = Color(0xFF9EF2E3), tertiary = Color(0xFFFFB0CD),
        tertiaryContainer = Color(0xFF881252), onTertiaryContainer = Color(0xFFFFD9E6),
        surface = Color(0xFF141218), onSurface = Color(0xFFE6E0E9),
        surfaceVariant = Color(0xFF36343B), onSurfaceVariant = Color(0xFFCAC4D0),
        background = Color(0xFF141218)
    )
    val baseTypography = Typography()
    val expressiveTypography = baseTypography.copy(
        displayLarge = baseTypography.displayLarge.copy(
            fontWeight = FontWeight.Black,
            letterSpacing = (-1.1).sp
        ),
        headlineLarge = baseTypography.headlineLarge.copy(
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = (-0.6).sp
        ),
        titleLarge = baseTypography.titleLarge.copy(fontWeight = FontWeight.Bold),
        titleMedium = baseTypography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
        labelLarge = baseTypography.labelLarge.copy(fontWeight = FontWeight.Bold)
    )
    MaterialExpressiveTheme(
        colorScheme = if (dark) night else light,
        motionScheme = MotionScheme.expressive(),
        typography = expressiveTypography,
        content = content
    )
}

@Composable
private fun SOATHome(
    records: SnapshotStateMap<String, DayRecord>,
    officeDays: Int,
    darkTheme: Boolean,
    onThemeChange: (Boolean) -> Unit,
    onOfficeDaysChange: (Int) -> Unit,
    onRecordChange: (String, DayRecord?) -> Unit,
    onPickTime: (String, (String) -> Unit) -> Unit
) {
    val today = remember { Calendar.getInstance() }
    var selectedKey by remember { mutableStateOf(dateKey(today)) }
    var month by remember { mutableStateOf(Calendar.getInstance().apply { set(Calendar.DAY_OF_MONTH, 1) }) }
    val selected = records[selectedKey] ?: DayRecord()
    val monthRecords = records.filterKeys { it.startsWith(monthKey(month)) }
    val officeCount = monthRecords.count { (key, record) -> key <= dateKey(today) && record.status == "office" }
    val homeCount = monthRecords.count { (key, record) -> key <= dateKey(today) && record.status == "home" }
    val leaveCount = monthRecords.count { it.value.status == "leave" }
    val holidayCount = monthRecords.count { it.value.status == "holiday" }
    val scheduled = countWeekdays(month)
    val goal = kotlin.math.ceil(scheduled * officeDays / 5.0).toInt()
    val remaining = (goal - officeCount).coerceAtLeast(0)
    val remainingWorkdays = countRemainingWeekdays(month, today, records)
    val progress by animateFloatAsState(if (goal == 0) 0f else (officeCount.toFloat() / goal).coerceIn(0f, 1f), label = "attendanceProgress")
    val isToday = selectedKey == dateKey(today)
    val isOffice = selected.status == "office"
    val totalMinutes = monthRecords.filter { it.key <= dateKey(today) && it.value.status == "office" }
        .entries.sumOf { (_, record) -> durationMinutes(record.checkIn, record.checkOut) }
    val mainActionInteractions = remember { MutableInteractionSource() }
    val themeInteractions = remember { MutableInteractionSource() }
    val previousMonthInteractions = remember { MutableInteractionSource() }
    val nextMonthInteractions = remember { MutableInteractionSource() }
    val hoursText = buildString {
        append(totalMinutes / 60).append("h")
        if (totalMinutes % 60 != 0) append(" ").append(totalMinutes % 60).append("m")
    }

    Column(
        Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState()).padding(horizontal = 18.dp)
            .padding(top = 18.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(verticalAlignment = Alignment.Top, modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.weight(1f)) {
                Text(if (isToday) "Today" else dayName(selectedKey), style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
                Text(displayDate(selectedKey), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            FilledTonalIconButton(
                onClick = { onThemeChange(!darkTheme) },
                interactionSource = themeInteractions,
                modifier = bouncePressModifier(themeInteractions).size(52.dp)
            ) {
                Icon(if (darkTheme) Icons.Default.LightMode else Icons.Default.DarkMode, contentDescription = "Switch theme")
            }
        }

        if (isToday) {
            Button(
                onClick = {
                    val now = Calendar.getInstance()
                    val time = String.format(Locale.US, "%02d:%02d", now.get(Calendar.HOUR_OF_DAY), now.get(Calendar.MINUTE))
                    val updated = if (isOffice && selected.checkIn.isNotBlank() && selected.checkOut.isBlank()) {
                        selected.copy(checkOut = time)
                    } else {
                        selected.copy(status = "office", checkIn = time, checkOut = "")
                    }
                    onRecordChange(selectedKey, updated)
                },
                shapes = ButtonDefaults.shapes(),
                interactionSource = mainActionInteractions,
                modifier = bouncePressModifier(mainActionInteractions).fillMaxWidth().height(112.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isOffice && selected.checkIn.isNotBlank()) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary,
                    contentColor = if (isOffice && selected.checkIn.isNotBlank()) Color.White else MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Icon(
                    when {
                        isOffice && selected.checkIn.isNotBlank() && selected.checkOut.isNotBlank() -> Icons.Default.TaskAlt
                        isOffice && selected.checkIn.isNotBlank() -> Icons.Default.Logout
                        else -> Icons.Default.Login
                    }, contentDescription = null, modifier = Modifier.size(34.dp)
                )
                Spacer(Modifier.width(12.dp))
                Text(
                    when {
                        isOffice && selected.checkIn.isNotBlank() && selected.checkOut.isNotBlank() -> "Checked out"
                        isOffice && selected.checkIn.isNotBlank() -> "Check Out"
                        else -> "Check In"
                    }, fontSize = 25.sp, fontWeight = FontWeight.ExtraBold
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp), modifier = Modifier.fillMaxWidth()) {
                StatusButton("Office", Icons.Default.Apartment, "office", selected.status, Purple, Modifier.weight(1f)) {
                    onRecordChange(selectedKey, selected.copy(status = "office"))
                }
                StatusButton("Home", Icons.Default.Home, "home", selected.status, Teal, Modifier.weight(1f)) {
                    onRecordChange(selectedKey, selected.copy(status = "home", checkIn = "", checkOut = ""))
                }
                StatusButton("Leave", Icons.Default.BeachAccess, "leave", selected.status, Pink, Modifier.weight(1f)) {
                    onRecordChange(selectedKey, selected.copy(status = "leave", checkIn = "", checkOut = ""))
                }
                StatusButton("Holiday", Icons.Default.Celebration, "holiday", selected.status, Amber, Modifier.weight(1f)) {
                    onRecordChange(selectedKey, selected.copy(status = "holiday", checkIn = "", checkOut = ""))
                }
            }
        } else {
            Text("Attendance for selected day", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp), modifier = Modifier.fillMaxWidth()) {
                StatusButton("Office", Icons.Default.Apartment, "office", selected.status, Purple, Modifier.weight(1f)) { onRecordChange(selectedKey, selected.copy(status = "office")) }
                StatusButton("Home", Icons.Default.Home, "home", selected.status, Teal, Modifier.weight(1f)) { onRecordChange(selectedKey, selected.copy(status = "home")) }
                StatusButton("Leave", Icons.Default.BeachAccess, "leave", selected.status, Pink, Modifier.weight(1f)) { onRecordChange(selectedKey, selected.copy(status = "leave")) }
                StatusButton("Holiday", Icons.Default.Celebration, "holiday", selected.status, Amber, Modifier.weight(1f)) { onRecordChange(selectedKey, selected.copy(status = "holiday")) }
            }
        }

        if (isOffice) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TimeTile("Check in", selected.checkIn, Modifier.weight(1f)) {
                    onPickTime(selected.checkIn) { onRecordChange(selectedKey, selected.copy(checkIn = it)) }
                }
                TimeTile("Check out", selected.checkOut, Modifier.weight(1f)) {
                    onPickTime(selected.checkOut) { onRecordChange(selectedKey, selected.copy(checkOut = it)) }
                }
            }
        }
        if (selected.status.isNotEmpty()) {
            TextButton(onClick = { onRecordChange(selectedKey, null) }, modifier = Modifier.align(Alignment.End)) {
                Icon(Icons.Default.DeleteOutline, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Clear this day")
            }
        }

        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
            shape = RoundedCornerShape(34.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(Modifier.padding(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier.size(112.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(officeCount.toString(), fontSize = 48.sp, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.onPrimary)
                    }
                    Spacer(Modifier.width(18.dp))
                    Column(Modifier.weight(1f)) {
                        Text("of $goal office days", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onPrimaryContainer)
                        Spacer(Modifier.height(5.dp))
                        Text(
                            when {
                                remaining == 0 -> "Target met this month."
                                monthKey(month) < dateKey(today).take(7) -> "$remaining short of the target."
                                else -> "$remaining to go, $remainingWorkdays workdays left."
                            },
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
                Spacer(Modifier.height(18.dp))
                LinearWavyProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxWidth().height(22.dp),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surface
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                MetricTile(homeCount.toString(), "Home days", Color(0xFF9EF2E3), Color(0xFF00201C), Modifier.weight(1f))
                MetricTile(leaveCount.toString(), "Leave days", Color(0xFFFFD9E6), Color(0xFF3E0022), Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                MetricTile(holidayCount.toString(), "Holidays", Color(0xFFFFDEA8), Color(0xFF271900), Modifier.weight(1f))
                MetricTile(hoursText, "Office hours", MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.onSurface, Modifier.weight(1f))
            }
        }

        Card(
            shape = RoundedCornerShape(34.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(Modifier.padding(18.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(month.formatMonth(), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, modifier = Modifier.weight(1f))
                    FilledTonalIconButton(
                        onClick = {
                            month = (month.clone() as Calendar).apply { add(Calendar.MONTH, -1) }
                            selectedKey = dateKey(month)
                        },
                        interactionSource = previousMonthInteractions,
                        modifier = bouncePressModifier(previousMonthInteractions)
                    ) { Icon(Icons.Default.ChevronLeft, contentDescription = "Previous month") }
                    Spacer(Modifier.width(5.dp))
                    FilledTonalIconButton(
                        onClick = {
                            month = (month.clone() as Calendar).apply { add(Calendar.MONTH, 1) }
                            selectedKey = dateKey(month)
                        },
                        interactionSource = nextMonthInteractions,
                        modifier = bouncePressModifier(nextMonthInteractions)
                    ) { Icon(Icons.Default.ChevronRight, contentDescription = "Next month") }
                }
                Spacer(Modifier.height(10.dp))
                Row {
                    listOf("M", "T", "W", "T", "F", "S", "S").forEach {
                        Text(it, modifier = Modifier.weight(1f), textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold)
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
                                    modifier = Modifier.weight(1f)
                                ) { selectedKey = key }
                            } else {
                                Spacer(Modifier.weight(1f).height(44.dp))
                            }
                        }
                    }
                    Spacer(Modifier.height(3.dp))
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Office days a week", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                (1..5).forEach { count ->
                    val chosen = count == officeDays
                    val dayInteractions = remember(count) { MutableInteractionSource() }
                    val bounce = bouncePressModifier(dayInteractions)
                    if (chosen) {
                        Button(
                            onClick = { onOfficeDaysChange(count) },
                            shapes = ButtonDefaults.shapes(),
                            interactionSource = dayInteractions,
                            modifier = Modifier.weight(1f).then(bounce),
                            contentPadding = PaddingValues(0.dp)
                        ) { Text(count.toString(), fontWeight = FontWeight.Bold) }
                    } else {
                        FilledTonalButton(
                            onClick = { onOfficeDaysChange(count) },
                            interactionSource = dayInteractions,
                            modifier = Modifier.weight(1f).then(bounce),
                            contentPadding = PaddingValues(0.dp)
                        ) { Text(count.toString()) }
                    }
                }
            }
        }
        Text("SOAT · SAZ Office Attendance Tracker", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
    }
}

@Composable
private fun StatusButton(
    label: String,
    icon: ImageVector,
    value: String,
    current: String,
    accent: Color,
    modifier: Modifier,
    onClick: () -> Unit
) {
    val chosen = current == value
    val interactionSource = remember { MutableInteractionSource() }
    ToggleButton(
        checked = chosen,
        onCheckedChange = { checked -> if (checked) onClick() },
        modifier = modifier.then(bouncePressModifier(interactionSource)).height(76.dp),
        interactionSource = interactionSource,
        icon = {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
        },
        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp)
    ) {
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
    }
}

@Composable
private fun TimeTile(label: String, time: String, modifier: Modifier, onClick: () -> Unit) {
    val interactionSource = remember { MutableInteractionSource() }
    Surface(
        modifier = modifier
            .then(bouncePressModifier(interactionSource))
            .clip(RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp, bottomStart = 8.dp, bottomEnd = 8.dp))
            .clickable(interactionSource = interactionSource, onClick = onClick),
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Column(Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(time.ifBlank { "Set time" }, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun MetricTile(value: String, label: String, background: Color, foreground: Color, modifier: Modifier) {
    Column(
        modifier.height(112.dp).clip(RoundedCornerShape(26.dp)).background(background).padding(16.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text(value, fontSize = 30.sp, fontWeight = FontWeight.Black, color = foreground)
        Text(label, style = MaterialTheme.typography.labelLarge, color = foreground)
    }
}

@Composable
private fun CalendarDay(
    day: Int,
    status: String,
    selected: Boolean,
    today: Boolean,
    modifier: Modifier,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val animatedCorner by androidx.compose.animation.core.animateDpAsState(
        targetValue = if (selected) 14.dp else 24.dp,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "calendarDayShape"
    )
    val tint = when (status) {
        "office" -> Purple
        "home" -> Teal
        "leave" -> Pink
        "holiday" -> Amber
        else -> Color.Transparent
    }
    val textColor = if (status.isNotEmpty()) Color.White else MaterialTheme.colorScheme.onSurface
    Box(
        modifier.height(44.dp)
            .then(bouncePressModifier(interactionSource))
            .clip(RoundedCornerShape(animatedCorner))
            .background(if (status.isNotEmpty()) tint else if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent)
            .clickable(interactionSource = interactionSource, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(day.toString(), color = if (status.isNotEmpty()) textColor else MaterialTheme.colorScheme.onSurface, fontWeight = if (today || selected) FontWeight.ExtraBold else FontWeight.Medium)
        if (today && !selected) {
            Box(Modifier.align(Alignment.BottomCenter).padding(bottom = 4.dp).size(4.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary))
        }
    }
}

private fun dateKey(calendar: Calendar): String = String.format(
    Locale.US, "%04d-%02d-%02d", calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH) + 1, calendar.get(Calendar.DAY_OF_MONTH)
)

private fun monthKey(calendar: Calendar): String = String.format(Locale.US, "%04d-%02d", calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH) + 1)

private fun Calendar.formatMonth(): String = SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(time)

private fun displayDate(key: String): String = runCatching {
    val date = SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(key)
    SimpleDateFormat("EEEE, d MMMM yyyy", Locale.getDefault()).format(date!!)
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

private fun countRemainingWeekdays(month: Calendar, today: Calendar, records: Map<String, DayRecord>): Int {
    if (month.get(Calendar.YEAR) != today.get(Calendar.YEAR) || month.get(Calendar.MONTH) != today.get(Calendar.MONTH)) return 0
    val c = today.clone() as Calendar
    var total = 0
    while (c.get(Calendar.MONTH) == month.get(Calendar.MONTH)) {
        val key = dateKey(c)
        val status = records[key]?.status
        if (c.get(Calendar.DAY_OF_WEEK) !in listOf(Calendar.SATURDAY, Calendar.SUNDAY) && status != "leave" && status != "holiday") total++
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
