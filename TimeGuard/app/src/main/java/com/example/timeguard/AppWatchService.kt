package com.example.timeguard

import android.accessibilityservice.AccessibilityService
import android.graphics.PixelFormat
import android.graphics.Color
import android.view.Gravity
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Button
import android.content.Intent
import android.os.SystemClock
import android.os.Handler
import android.os.Looper

class AppWatchService : AccessibilityService() {
    private var currentPkg: String? = null
    private var lastTick = 0L
    private var blockedPkg: String? = null
    private var overlay: android.view.View? = null
    private lateinit var wm: WindowManager
    private val handler = Handler(Looper.getMainLooper())
    private val ticker = object : Runnable {
        override fun run() {
            val now = SystemClock.elapsedRealtime()
            tick(now)
            if (Store.isPaused(this@AppWatchService)) {
                hideBlock()
            } else {
                currentPkg?.let { pkg ->
                    if (pkg in Store.packages(this@AppWatchService) && Store.remaining(this@AppWatchService, pkg) <= 0L) showBlock(pkg)
                }
            }
            handler.postDelayed(this, 500L)
        }
    }

    override fun onServiceConnected() {
        wm = getSystemService(WINDOW_SERVICE) as WindowManager
        handler.post(ticker)
    }
    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        val pkg = event?.packageName?.toString() ?: return
        if (pkg == packageName) return
        val now = SystemClock.elapsedRealtime()
        tick(now)
        currentPkg = pkg
        lastTick = now
        if (Store.isPaused(this)) {
            hideBlock()
        } else if (pkg in Store.packages(this)) {
            val left = Store.remaining(this, pkg)
            if (left <= 0L) showBlock(pkg) else hideBlock()
        } else hideBlock()
    }
    private fun tick(now: Long) {
        val old = currentPkg ?: return
        val start = lastTick
        if (start > 0 && old in Store.packages(this) && blockedPkg != old) Store.addUsed(this, old, (now - start).coerceAtLeast(0L))
        lastTick = now
        if (old in Store.packages(this) && Store.remaining(this, old) <= 0L) showBlock(old)
    }
    override fun onInterrupt() { tick(SystemClock.elapsedRealtime()) }
    override fun onDestroy() { handler.removeCallbacks(ticker); tick(SystemClock.elapsedRealtime()); hideBlock(); super.onDestroy() }

    private fun showBlock(pkg: String) {
        if (blockedPkg == pkg && overlay != null) return
        hideBlock(); blockedPkg = pkg
        val app = try { packageManager.getApplicationLabel(packageManager.getApplicationInfo(pkg, 0)).toString() } catch (_: Exception) { "Это приложение" }
        val panel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER; setPadding(32, 32, 32, 32); setBackgroundColor(Color.rgb(16,17,26))
            addView(TextView(this@AppWatchService).apply { text = "Время вышло"; textSize = 30f; setTextColor(Color.WHITE); gravity = Gravity.CENTER })
            addView(TextView(this@AppWatchService).apply { text = "Лимит на сегодня для «$app» исчерпан. Завтра время обновится."; textSize = 17f; setTextColor(Color.LTGRAY); gravity = Gravity.CENTER; setPadding(0, 18, 0, 24) })
            addView(Button(this@AppWatchService).apply { text = "На главный экран"; setOnClickListener { performGlobalAction(GLOBAL_ACTION_HOME) } })
        }
        val params = WindowManager.LayoutParams(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY, WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN, PixelFormat.TRANSLUCENT)
        try { wm.addView(panel, params); overlay = panel } catch (_: Exception) { overlay = null }
    }
    private fun hideBlock() {
        val v = overlay ?: run { blockedPkg = null; return }
        try { wm.removeView(v) } catch (_: Exception) {}
        overlay = null; blockedPkg = null
    }
}
