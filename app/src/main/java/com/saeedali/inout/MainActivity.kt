package com.saeedali.inout

import android.app.Activity
import android.app.AlertDialog
import android.content.SharedPreferences
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class MainActivity : Activity() {
    companion object {
        private val BG = Color.rgb(246, 248, 245)
        private val INK = Color.rgb(31, 43, 38)
        private val MUTED = Color.rgb(112, 125, 117)
        private val GREEN = Color.rgb(48, 105, 83)
        private val PALE = Color.rgb(229, 239, 231)
    }

    private lateinit var prefs: SharedPreferences
    private var selected: Calendar = Calendar.getInstance()
    private var officeDaysPerWeek = 5
    private lateinit var page: LinearLayout

    override fun onCreate(state: Bundle?) {
        super.onCreate(state)
        window.statusBarColor = BG
        window.navigationBarColor = BG
        window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
        prefs = getSharedPreferences("inout_attendance", MODE_PRIVATE)
        officeDaysPerWeek = prefs.getInt("office_days", 5)
        render()
    }

    private fun dp(n: Float): Int =
        (n * resources.displayMetrics.density + 0.5f).toInt()

    private fun key(c: Calendar): String =
        String.format(Locale.US, "%04d-%02d-%02d", c.get(Calendar.YEAR),
            c.get(Calendar.MONTH) + 1, c.get(Calendar.DAY_OF_MONTH))

    private fun status(c: Calendar): String = prefs.getString(key(c), "") ?: ""

    private fun text(value: String, size: Int, color: Int, bold: Boolean): TextView {
        return TextView(this).apply {
            text = value
            textSize = size.toFloat()
            setTextColor(color)
            if (bold) setTypeface(Typeface.DEFAULT, Typeface.BOLD)
            gravity = Gravity.CENTER_VERTICAL
        }
    }

    private fun shape(color: Int, radius: Int): GradientDrawable =
        GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radius.toFloat()).toFloat()
        }

    private fun vertical() = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
    }

    private fun horizontal() = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
    }

    private fun pad(v: View, l: Int, t: Int, r: Int, b: Int) {
        v.setPadding(dp(l.toFloat()), dp(t.toFloat()), dp(r.toFloat()), dp(b.toFloat()))
    }

    private fun add(parent: LinearLayout, child: View, bottom: Int) {
        parent.addView(child, LinearLayout.LayoutParams(-1, -2).apply {
            bottomMargin = dp(bottom.toFloat())
        })
    }

    private fun card() = vertical().apply {
        background = shape(Color.WHITE, 24)
        pad(this, 18, 17, 18, 17)
        elevation = dp(1f).toFloat()
    }

    private fun button(label: String, bg: Int, fg: Int) = Button(this).apply {
        text = label
        textSize = 12f
        isAllCaps = false
        setTextColor(fg)
        background = shape(bg, 18)
        minHeight = dp(42f)
        minimumHeight = dp(42f)
        setPadding(dp(10f), 0, dp(10f), 0)
    }

    private fun render() {
        val scroll = ScrollView(this).apply {
            isFillViewport = true
            setBackgroundColor(BG)
        }
        page = vertical()
        pad(page, 20, 18, 20, 26)
        scroll.addView(page)
        setContentView(scroll)

        val now = Calendar.getInstance()
        val today = SimpleDateFormat("EEEE, MMMM d", Locale.getDefault()).format(now.time)
        add(page, text("TODAY", 12, GREEN, true), 5)
        add(page, text(today, 15, MUTED, false), 18)
        add(page, text("SOAT", 32, INK, true), 18)

        val progress = card()
        add(progress, text("OFFICE ATTENDANCE", 11, MUTED, true), 8)
        val officeCount = countStatus("OFFICE", now.get(Calendar.YEAR), now.get(Calendar.MONTH))
        val target = scheduledDays(now.get(Calendar.YEAR), now.get(Calendar.MONTH))
        add(progress, text(officeCount.toString(), 38, INK, true), 0)
        add(progress, text("of $target office days", 15, MUTED, false), 10)
        progress.addView(View(this).apply { background = shape(PALE, 10) },
            LinearLayout.LayoutParams(-1, dp(7f)).apply { bottomMargin = dp(10f) })
        add(progress, text("${(target - officeCount).coerceAtLeast(0)} to go, ${remainingWorkdays(now)} workdays left.", 13, MUTED, false), 0)
        add(page, progress, 14)

        val metrics = horizontal()
        addMetric(metrics, countStatus("HOME", now.get(Calendar.YEAR), now.get(Calendar.MONTH)).toString(), "Home days")
        addMetric(metrics, countStatus("LEAVE", now.get(Calendar.YEAR), now.get(Calendar.MONTH)).toString(), "Leave days")
        addMetric(metrics, countStatus("HOLIDAY", now.get(Calendar.YEAR), now.get(Calendar.MONTH)).toString(), "Holidays")
        add(page, metrics, 14)

        val hours = card()
        val officeHours = officeCount * 6
        add(hours, text("OFFICE HOURS", 11, MUTED, true), 7)
        add(hours, text("${officeHours}h", 28, INK, true), 0)
        add(page, hours, 22)

        val monthCard = card()
        val month = selected.clone() as Calendar
        month.set(Calendar.DAY_OF_MONTH, 1)
        val monthHead = horizontal()
        val monthTitle = text(SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(month.time), 19, INK, true)
        monthHead.addView(monthTitle, LinearLayout.LayoutParams(0, -2, 1f))
        val prev = button("‹", PALE, GREEN)
        val next = button("›", PALE, GREEN)
        val arrow = LinearLayout.LayoutParams(dp(42f), dp(40f)).apply { leftMargin = dp(5f) }
        monthHead.addView(prev, arrow)
        monthHead.addView(next, arrow)
        prev.setOnClickListener { selected.add(Calendar.MONTH, -1); render() }
        next.setOnClickListener { selected.add(Calendar.MONTH, 1); render() }
        add(monthCard, monthHead, 16)

        val weekdays = horizontal()
        listOf("M", "T", "W", "T", "F", "S", "S").forEach { name ->
            val weekday = text(name, 12, MUTED, true).apply { gravity = Gravity.CENTER }
            weekdays.addView(weekday, LinearLayout.LayoutParams(0, dp(30f), 1f))
        }
        add(monthCard, weekdays, 5)

        val first = month.clone() as Calendar
        val offset = (first.get(Calendar.DAY_OF_WEEK) + 5) % 7
        val maxDay = month.getActualMaximum(Calendar.DAY_OF_MONTH)
        var week: LinearLayout? = null
        for (cell in 0 until offset + maxDay) {
            if (cell % 7 == 0) {
                week = horizontal()
                add(monthCard, week!!, 3)
            }
            val day = cell - offset + 1
            val dateView: TextView
            if (day < 1 || day > maxDay) {
                dateView = text("", 12, MUTED, false)
            } else {
                val date = month.clone() as Calendar
                date.set(Calendar.DAY_OF_MONTH, day)
                val dayStatus = status(date)
                val label = day.toString() + if (dayStatus.isEmpty()) "" else " ·"
                dateView = text(label, 13, if (dayStatus == "OFFICE") Color.WHITE else INK, true).apply {
                    gravity = Gravity.CENTER
                    val isToday = day == now.get(Calendar.DAY_OF_MONTH) &&
                        month.get(Calendar.MONTH) == now.get(Calendar.MONTH) &&
                        month.get(Calendar.YEAR) == now.get(Calendar.YEAR)
                    background = shape(if (dayStatus == "OFFICE") GREEN else if (isToday) PALE else Color.TRANSPARENT, 16)
                    setOnClickListener {
                        selected.set(Calendar.DAY_OF_MONTH, day)
                        chooseStatus(selected.clone() as Calendar)
                    }
                }
            }
            week!!.addView(dateView, LinearLayout.LayoutParams(0, dp(42f), 1f))
        }
        add(page, monthCard, 14)

        val setting = card()
        add(setting, text("Office days a week", 16, INK, true), 4)
        add(setting, text("$officeDaysPerWeek days · Tap to change", 13, MUTED, false), 0)
        setting.setOnClickListener { chooseOfficeDays() }
        add(page, setting, 14)

        val save = horizontal().apply { gravity = Gravity.CENTER }
        save.addView(text("✓  Saved on this device", 13, GREEN, true))
        add(page, save, 18)

        val nav = horizontal().apply { gravity = Gravity.CENTER }
        listOf("Today", "Calendar", "Summary", "Settings").forEachIndexed { index, tab ->
            val selectedTab = index == 0
            val navButton = button(tab, if (selectedTab) PALE else Color.WHITE, if (selectedTab) GREEN else MUTED)
            nav.addView(navButton, LinearLayout.LayoutParams(0, dp(44f), 1f).apply {
                leftMargin = dp(3f)
                rightMargin = dp(3f)
            })
            navButton.setOnClickListener {
                when (index) {
                    1 -> { selected = Calendar.getInstance(); render() }
                    2 -> showSummary()
                    3 -> chooseOfficeDays()
                    else -> { selected = Calendar.getInstance(); render() }
                }
            }
        }
        add(page, nav, 0)
    }

    private fun addMetric(row: LinearLayout, value: String, label: String) {
        val container = vertical().apply {
            background = shape(Color.WHITE, 20)
            pad(this, 12, 14, 8, 14)
        }
        add(container, text(value, 25, INK, true), 3)
        add(container, text(label, 12, MUTED, false), 0)
        row.addView(container, LinearLayout.LayoutParams(0, -2, 1f).apply {
            leftMargin = dp(3f)
            rightMargin = dp(3f)
        })
    }

    private fun countStatus(wanted: String, year: Int, month: Int): Int {
        val calendar = Calendar.getInstance().apply { set(year, month, 1) }
        var total = 0
        val max = calendar.getActualMaximum(Calendar.DAY_OF_MONTH)
        for (day in 1..max) {
            calendar.set(Calendar.DAY_OF_MONTH, day)
            if (wanted == status(calendar)) total++
        }
        return total
    }

    private fun scheduledDays(year: Int, month: Int): Int {
        val calendar = Calendar.getInstance().apply { set(year, month, 1) }
        var total = 0
        val max = calendar.getActualMaximum(Calendar.DAY_OF_MONTH)
        for (day in 1..max) {
            calendar.set(Calendar.DAY_OF_MONTH, day)
            val weekday = (calendar.get(Calendar.DAY_OF_WEEK) + 5) % 7
            if (weekday < officeDaysPerWeek) total++
        }
        return total
    }

    private fun remainingWorkdays(now: Calendar): Int {
        val calendar = now.clone() as Calendar
        var total = 0
        val todayWeekday = (calendar.get(Calendar.DAY_OF_WEEK) + 5) % 7
        if (todayWeekday < officeDaysPerWeek) total++
        while (calendar.get(Calendar.DAY_OF_MONTH) < calendar.getActualMaximum(Calendar.DAY_OF_MONTH)) {
            calendar.add(Calendar.DAY_OF_MONTH, 1)
            val weekday = (calendar.get(Calendar.DAY_OF_WEEK) + 5) % 7
            if (weekday < officeDaysPerWeek) total++
        }
        return total
    }

    private fun chooseStatus(date: Calendar) {
        val options = arrayOf("Office", "Home", "Leave", "Holiday", "Clear")
        AlertDialog.Builder(this)
            .setTitle(SimpleDateFormat("EEE, MMM d", Locale.getDefault()).format(date.time))
            .setItems(options) { _, which ->
                val values = arrayOf("OFFICE", "HOME", "LEAVE", "HOLIDAY", "")
                if (values[which].isEmpty()) prefs.edit().remove(key(date)).apply()
                else prefs.edit().putString(key(date), values[which]).apply()
                Toast.makeText(this, "Saved.", Toast.LENGTH_SHORT).show()
                render()
            }.show()
    }

    private fun chooseOfficeDays() {
        val options = arrayOf("5 days (Mon–Fri)", "6 days (Mon–Sat)", "7 days")
        AlertDialog.Builder(this)
            .setTitle("Office days a week")
            .setSingleChoiceItems(options, officeDaysPerWeek - 5) { dialog, which ->
                officeDaysPerWeek = which + 5
                prefs.edit().putInt("office_days", officeDaysPerWeek).apply()
                dialog.dismiss()
                Toast.makeText(this, "Saved.", Toast.LENGTH_SHORT).show()
                render()
            }.setNegativeButton("Cancel", null).show()
    }

    private fun showSummary() {
        val now = Calendar.getInstance()
        val year = now.get(Calendar.YEAR)
        val month = now.get(Calendar.MONTH)
        val summary = "Office: ${countStatus("OFFICE", year, month)} days\n" +
            "Home: ${countStatus("HOME", year, month)} days\n" +
            "Leave: ${countStatus("LEAVE", year, month)} days\n" +
            "Holidays: ${countStatus("HOLIDAY", year, month)}\n" +
            "Office hours: ${countStatus("OFFICE", year, month) * 6}h"
        AlertDialog.Builder(this).setTitle("Monthly summary").setMessage(summary)
            .setPositiveButton("Done", null).show()
    }
}
