package com.example.timeguard

import android.content.Context
import java.time.LocalDate

object Store {
    private const val PREF = "timeguard"
    private fun p(c: Context) = c.getSharedPreferences(PREF, Context.MODE_PRIVATE)
    private fun day() = LocalDate.now().toString()
    private fun key(pkg: String) = "limit_$pkg"
    private fun usedKey(pkg: String) = "used_${day()}_$pkg"

    fun packages(c: Context): Set<String> = p(c).getStringSet("packages", emptySet())?.toSet() ?: emptySet()
    fun limit(c: Context, pkg: String): Int = p(c).getInt(key(pkg), 0)
    fun used(c: Context, pkg: String): Long = p(c).getLong(usedKey(pkg), 0L)
    fun remaining(c: Context, pkg: String): Long = (limit(c, pkg) * 60_000L - used(c, pkg)).coerceAtLeast(0L)

    fun setLimit(c: Context, pkg: String, minutes: Int) {
        val prefs = p(c)
        val set = packages(c).toMutableSet()
        if (minutes <= 0) {
            set.remove(pkg); prefs.edit().remove(key(pkg)).apply()
        } else {
            set.add(pkg); prefs.edit().putInt(key(pkg), minutes).apply()
        }
        prefs.edit().putStringSet("packages", set).apply()
    }
    fun addUsed(c: Context, pkg: String, millis: Long) {
        if (millis > 0) p(c).edit().putLong(usedKey(pkg), used(c, pkg) + millis).apply()
    }
}
