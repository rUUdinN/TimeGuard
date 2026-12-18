package com.example.timeguard

import android.accessibilityservice.AccessibilityServiceInfo
import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.view.accessibility.AccessibilityManager
import android.widget.*
import android.graphics.Color

class MainActivity : Activity() {
    private lateinit var list: LinearLayout
    private val bg = Color.rgb(16,17,26)
    private val card = Color.rgb(30,32,46)
    private val purple = Color.rgb(139,124,255)

    override fun onCreate(savedInstanceState: Bundle?) { super.onCreate(savedInstanceState); render() }
    override fun onResume() { super.onResume(); if (::list.isInitialized) render() }

    private fun text(s: String, size: Float, color: Int = Color.WHITE): TextView = TextView(this).apply {
        text = s; textSize = size; setTextColor(color); setPadding(0, 4, 0, 4)
    }
    private fun button(s: String, action: () -> Unit) = Button(this).apply { text = s; setOnClickListener { action() } }

    private fun render() {
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(22, 30, 22, 18); setBackgroundColor(bg) }
        root.addView(text("TimeGuard", 30f, purple))
        root.addView(text("Контролируй время в приложениях", 15f, Color.LTGRAY))
        root.addView(Space(this), LinearLayout.LayoutParams(1, 16))
        val enabled = isServiceEnabled()
        root.addView(text(if (enabled) "● Защита включена" else "● Нужно включить службу", 15f, if (enabled) 0xFF75D6A0.toInt() else 0xFFFFC56B.toInt()))
        root.addView(button("Открыть настройки доступности") { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) })
        root.addView(text("Лимиты на сегодня", 20f).apply { setPadding(0, 18, 0, 8) })
        val scroll = ScrollView(this)
        list = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        scroll.addView(list)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        root.addView(button("＋ Добавить приложение") { chooseApp() })
        setContentView(root)

        val pm = packageManager
        Store.packages(this).forEach { pkg ->
            val label = try { pm.getApplicationLabel(pm.getApplicationInfo(pkg, 0)).toString() } catch (_: Exception) { pkg }
            val remaining = Store.remaining(this, pkg)
            val row = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(14, 12, 14, 12); setBackgroundColor(card) }
            row.addView(text(label, 18f))
            row.addView(text("Осталось ${format(remaining)} из ${Store.limit(this, pkg)} мин", 14f, Color.LTGRAY))
            val actions = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
            actions.addView(button("Изменить") { editLimit(pkg, label) }, LinearLayout.LayoutParams(0, -2, 1f))
            actions.addView(button("Убрать") { Store.setLimit(this@MainActivity, pkg, 0); render() }, LinearLayout.LayoutParams(0, -2, 1f))
            row.addView(actions)
            val lp = LinearLayout.LayoutParams(-1, -2); lp.bottomMargin = 10; list.addView(row, lp)
        }
        if (Store.packages(this).isEmpty()) list.addView(text("Пока нет ограничений. Нажми «Добавить приложение».", 15f, Color.LTGRAY))
    }

    private fun isServiceEnabled(): Boolean {
        val am = getSystemService(ACCESSIBILITY_SERVICE) as AccessibilityManager
        return am.getEnabledAccessibilityServiceList(AccessibilityServiceInfo.FEEDBACK_ALL_MASK).any { it.resolveInfo.serviceInfo.packageName == packageName }
    }
    private fun chooseApp() {
        val apps = packageManager.getInstalledApplications(0).filter { it.packageName != packageName && packageManager.getLaunchIntentForPackage(it.packageName) != null }.sortedBy { packageManager.getApplicationLabel(it).toString().lowercase() }
        val labels = apps.map { packageManager.getApplicationLabel(it).toString() }.toTypedArray()
        AlertDialogBuilder.show(this, "Выбери приложение", labels) { which -> editLimit(apps[which].packageName, labels[which]) }
    }
    private fun editLimit(pkg: String, label: String) {
        val input = EditText(this).apply { inputType = 2; hint = "Например, 30"; setText(if (Store.limit(this@MainActivity, pkg) > 0) Store.limit(this@MainActivity, pkg).toString() else "30") }
        android.app.AlertDialog.Builder(this).setTitle("Лимит: $label")
            .setMessage("Сколько минут в день можно использовать приложение?")
            .setView(input).setPositiveButton("Сохранить") { _, _ ->
                val n = input.text.toString().toIntOrNull() ?: 0
                if (n in 1..1440) Store.setLimit(this, pkg, n) else Toast.makeText(this, "Введи число от 1 до 1440", Toast.LENGTH_SHORT).show()
                render()
            }.setNegativeButton("Отмена", null).show()
    }
    private fun format(ms: Long): String = "%d мин".format((ms / 60000L))
}

private object AlertDialogBuilder {
    fun show(a: Activity, title: String, items: Array<String>, choose: (Int) -> Unit) {
        android.app.AlertDialog.Builder(a).setTitle(title).setItems(items) { _, which -> choose(which) }.setNegativeButton("Отмена", null).show()
    }
}
