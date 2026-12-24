package com.example.timeguard

import android.content.Context
import java.time.LocalDate

object Store {
    private const val PREF = "timeguard"
    private fun p(c: Context) = c.getSharedPreferences(PREF, Context.MODE_PRIVATE)
    private fun day() = LocalDate.now().toString()
    private fun key(pkg: String) = "limit_$pkg"
    private fun usedKey(date: String, pkg: String) = "used_${date}_$pkg"

    fun packages(c: Context): Set<String> = p(c).getStringSet("packages", emptySet())?.toSet() ?: emptySet()
    fun limit(c: Context, pkg: String): Int = p(c).getInt(key(pkg), 0)
    fun used(c: Context, pkg: String): Long = usedOn(c, pkg, day())
    fun usedOn(c: Context, pkg: String, date: String): Long = p(c).getLong(usedKey(date, pkg), 0L)
    fun remaining(c: Context, pkg: String): Long = (limit(c, pkg) * 60_000L - used(c, pkg)).coerceAtLeast(0L)

    fun setLimit(c: Context, pkg: String, minutes: Int) {
        val prefs = p(c)
        val set = packages(c).toMutableSet()
        if (minutes <= 0) { set.remove(pkg); prefs.edit().remove(key(pkg)).apply() }
        else { set.add(pkg); prefs.edit().putInt(key(pkg), minutes).apply() }
        prefs.edit().putStringSet("packages", set).apply()
    }

    fun addUsed(c: Context, pkg: String, millis: Long) {
        if (millis > 0) {
            val k = usedKey(day(), pkg)
            p(c).edit().putLong(k, p(c).getLong(k, 0L) + millis).apply()
        }
    }

    fun totalToday(c: Context): Long = packages(c).sumOf { used(c, it) }
    fun totalForDate(c: Context, date: String): Long = packages(c).sumOf { usedOn(c, it, date) }
    fun totalForLastDays(c: Context, days: Int): Long =
        (0 until days).sumOf { totalForDate(c, LocalDate.now().minusDays(it.toLong()).toString()) }
    fun usedForLastDays(c: Context, pkg: String, days: Int): Long =
        (0 until days).sumOf { usedOn(c, pkg, LocalDate.now().minusDays(it.toLong()).toString()) }

    fun language(c: Context): String = p(c).getString("language", "ru") ?: "ru"
    fun setLanguage(c: Context, value: String) { p(c).edit().putString("language", value).apply() }

    fun isPaused(c: Context): Boolean = p(c).getBoolean("paused", false)
    fun setPaused(c: Context, value: Boolean) { p(c).edit().putBoolean("paused", value).apply() }
    fun confirmRemove(c: Context): Boolean = p(c).getBoolean("confirm_remove", true)
    fun setConfirmRemove(c: Context, value: Boolean) { p(c).edit().putBoolean("confirm_remove", value).apply() }
}
