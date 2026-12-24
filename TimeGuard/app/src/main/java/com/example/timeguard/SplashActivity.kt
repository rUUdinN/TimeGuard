package com.example.timeguard

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView

class SplashActivity : Activity() {
    private fun dp(v:Int)=(v*resources.displayMetrics.density).toInt()
    override fun onCreate(savedInstanceState:Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor=Color.rgb(10,8,20)
        window.navigationBarColor=Color.rgb(10,8,20)
        val root=LinearLayout(this).apply {
            orientation=LinearLayout.VERTICAL
            gravity=Gravity.CENTER
            setPadding(dp(28),dp(24),dp(28),dp(24))
            background=GradientDrawable(GradientDrawable.Orientation.TL_BR,
                intArrayOf(Color.rgb(28,12,58),Color.rgb(9,8,20),Color.rgb(18,9,38)))
        }
        val mark=ImageView(this).apply {
            setImageResource(R.drawable.ic_timeguard)
            scaleType=ImageView.ScaleType.FIT_CENTER
        }
        root.addView(mark,LinearLayout.LayoutParams(dp(176),dp(176)))
        val name=TextView(this).apply {
            text="TimeGuard";textSize=36f;gravity=Gravity.CENTER
            setTextColor(Color.WHITE)
            typeface=Typeface.create("sans-serif-rounded",Typeface.BOLD)
            letterSpacing=0.01f
        }
        val version=try { "v"+packageManager.getPackageInfo(packageName,0).versionName } catch(_:Exception) { "v1.0" }
        val ver=TextView(this).apply {
            text=version;textSize=14f;gravity=Gravity.CENTER
            setTextColor(Color.rgb(181,153,232));typeface=Typeface.create("sans-serif-medium",0)
            setPadding(0,dp(8),0,dp(18))
        }
        val slogan=TextView(this).apply {
            text="Контроль времени.\nБольше фокуса."
            textSize=17f
            gravity=Gravity.CENTER
            setLineSpacing(dp(4).toFloat(),1.15f)
            setTextColor(Color.rgb(194,178,224))
            typeface=Typeface.create("sans-serif",Typeface.NORMAL)
        }
        root.addView(name)
        root.addView(ver)
        root.addView(slogan)
        setContentView(root)
        Handler(Looper.getMainLooper()).postDelayed({
            startActivity(Intent(this,MainActivity::class.java))
            finish()
        },1500)
    }
}