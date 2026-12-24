package com.example.timeguard

import android.accessibilityservice.AccessibilityServiceInfo
import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.widget.ImageView
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.view.accessibility.AccessibilityManager
import android.widget.*

class MainActivity : Activity() {
    private val bg = Color.rgb(10,10,20)
    private val surface = Color.rgb(24,23,43)
    private val purple = Color.rgb(166,119,255)
    private val muted = Color.rgb(169,164,196)
    private val white = Color.rgb(248,246,255)
    private val appFont = Typeface.create("sans-serif-rounded", Typeface.NORMAL)
    private val appFontMedium = Typeface.create("sans-serif-rounded", Typeface.BOLD)
    private var tab = 0
    private var period = 7
    private var language = "ru"
    private lateinit var body: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor=bg
        window.navigationBarColor=bg
        language = Store.language(this)
        render()
    }
    override fun onResume() { super.onResume(); if (::body.isInitialized) render() }
    private fun dp(v:Int)=(v*resources.displayMetrics.density).toInt()
    private fun shape(c:Int,r:Int=20,stroke:Int=0)=GradientDrawable().apply { setColor(c); cornerRadius=dp(r).toFloat(); if(stroke!=0)setStroke(dp(1),stroke) }
    private fun tr(s:String):String {
        if(language!="en") return s
        val words=mapOf(
            "КОНТРОЛЬ ВРЕМЕНИ  ·  БОЛЬШЕ ФОКУСА" to "TIME CONTROL  ·  MORE FOCUS",
            "СЕГОДНЯ" to "TODAY","Время в приложениях с лимитами" to "Time in limited apps",
            "Твои приложения" to "Your apps","＋ Добавить" to "＋ Add","Пока нет ограничений" to "No limits yet",
            "Добавь приложение и установи дневной лимит времени." to "Add an app and set a daily time limit.",
            "Изменить лимит" to "Edit limit","Убрать" to "Remove","Отмена" to "Cancel",
            "Твоя статистика" to "Your statistics","7 дней" to "7 days","30 дней" to "30 days",
            "Всего за период" to "Total for period","Использование по дням" to "Daily usage",
            "Самые используемые приложения" to "Most used apps","Данных пока нет." to "No data yet.",
            "Настройки" to "Settings","Важные параметры работы TimeGuard" to "TimeGuard preferences",
            "Служба защиты" to "Protection service","Активна — ограничения применяются." to "Active — limits are enforced.",
            "Не активна — блокировка не работает." to "Inactive — blocking is disabled.",
            "Открыть настройки доступности" to "Open Accessibility settings",
            "Поведение приложения" to "App behavior","Приостановить все ограничения" to "Pause all limits",
            "Подтверждать удаление таймера" to "Confirm timer removal","О приложении" to "About",
            "TimeGuard для Android" to "TimeGuard for Android","Выбери приложение" to "Choose an app",
            "Поиск приложений..." to "Search apps...","Ничего не найдено" to "No apps found",
            "Сколько минут в день можно использовать приложение?" to "How many minutes per day can this app be used?",
            "Сохранить" to "Save","Например, 30" to "For example, 30","Язык" to "Language",
            "Выбери язык интерфейса" to "Choose interface language","Русский" to "Russian",
            "Главная" to "Home","Статистика" to "Statistics",
            "● Защита включена" to "● Protection enabled",
            "● Нужно включить службу доступности" to "● Enable Accessibility service",
            "Учёт времени для приложений с установленными лимитами." to "Usage tracking for apps with limits.",
            "Временно отключает блокировку, но сохраняет установленные лимиты." to "Temporarily disables blocking while keeping your limits.",
            "Лимиты автоматически обновляются каждый новый календарный день. История статистики сохраняется." to "Limits reset every new calendar day. Usage history is preserved.",
            "Таймеры можно изменить или удалить на главной странице." to "You can edit or remove timers on the Home screen.",
            "Подробная история, сравнение периодов и новые инструменты контроля." to "More insights and control.",
            "Ещё больше возможностей" to "More features",
            "✦  СКОРО" to "✦  COMING SOON",
            "Скоро" to "Coming soon",
            "Использовано" to "Used",
            " из " to " of ",
            " мин" to " min",
            "Среднее за день" to "Daily average",
            "Пн" to "Mon","Вт" to "Tue","Ср" to "Wed","Чт" to "Thu","Пт" to "Fri","Сб" to "Sat","Вс" to "Sun",
            "Удалить ограничение?" to "Remove limit?",
            "Таймер для приложения «" to "The timer for “",
            "» будет удалён." to "” will be removed.",
            "Лимит: " to "Limit: ",
            "Введи число от 1 до 1440" to "Enter a number from 1 to 1440"
        )
        return words[s] ?: s
    }
    private fun txt(s:String,z:Float,c:Int=white,b:Boolean=false)=TextView(this).apply { text=tr(s);textSize=z;setTextColor(c);typeface=if(b)appFontMedium else appFont;setPadding(0,dp(2),0,dp(2)); letterSpacing=0.005f }
    private fun card()=LinearLayout(this).apply { orientation=1;setPadding(dp(16),dp(15),dp(16),dp(15));background=shape(surface,22,Color.rgb(48,42,78)) }
    private fun button(s:String,run:()->Unit)=TextView(this).apply { text=tr(s);textSize=14f;typeface=appFontMedium;gravity=Gravity.CENTER;setTextColor(white);setPadding(dp(12),dp(11),dp(12),dp(11));background=shape(Color.rgb(42,34,72),15,Color.rgb(83,62,132));setOnClickListener{run()} }
    private fun iconButton(s:String,run:()->Unit)=TextView(this).apply { text=s;textSize=25f;typeface=Typeface.create("sans-serif",Typeface.NORMAL);gravity=Gravity.CENTER;setTextColor(white);background=shape(Color.rgb(42,34,72),18,Color.rgb(83,62,132));setOnClickListener{run()} }
    private fun gap(h:Int)=View(this).apply{layoutParams=LinearLayout.LayoutParams(1,dp(h))}
    private fun add(p:LinearLayout,s:String,z:Float,c:Int=white,b:Boolean=false){p.addView(txt(s,z,c,b))}
    private fun render(){
        val root=LinearLayout(this).apply{orientation=1;setPadding(dp(18),dp(22),dp(18),dp(8));setBackgroundColor(bg)}
        val head=LinearLayout(this).apply{gravity=Gravity.CENTER_VERTICAL}
        val title=LinearLayout(this).apply{orientation=1}
        title.setPadding(0,dp(5),0,0);title.addView(txt("TimeGuard",31f,white,true));title.addView(txt("КОНТРОЛЬ ВРЕМЕНИ  ·  БОЛЬШЕ ФОКУСА",10f,muted,true))
        head.addView(title,LinearLayout.LayoutParams(-1,-2));root.addView(head);root.addView(gap(19))
        val scroll=ScrollView(this).apply{clipToPadding=false}
        body=LinearLayout(this).apply{orientation=1;setPadding(0,0,0,dp(12))}
        scroll.addView(body);root.addView(scroll,LinearLayout.LayoutParams(-1,0,1f))
        when(tab){0->home();1->stats();else->settings()}
        val nav=LinearLayout(this).apply{gravity=Gravity.CENTER;setPadding(dp(4),dp(6),dp(4),dp(6));background=shape(Color.rgb(20,19,36),23,Color.rgb(43,38,68))}
        listOf("⌂" to "Главная","▥" to "Статистика","⚙" to "Настройки").forEachIndexed{i,pair->
            val item=LinearLayout(this).apply{orientation=1;gravity=Gravity.CENTER;setPadding(dp(4),dp(5),dp(4),dp(5));if(tab==i)background=shape(Color.rgb(43,34,72),17,Color.rgb(90,62,145));setOnClickListener{tab=i;render()}}
            item.addView(TextView(this).apply{text=pair.first;gravity=Gravity.CENTER;textSize=23f;typeface=Typeface.create("sans-serif",Typeface.NORMAL);setTextColor(if(tab==i)purple else muted)})
            item.addView(TextView(this).apply{text=pair.second;gravity=Gravity.CENTER;textSize=12f;typeface=appFontMedium;setTextColor(if(tab==i)purple else muted);setPadding(0,dp(1),0,0)})
            nav.addView(item,LinearLayout.LayoutParams(0,-2,1f))
        }
        root.addView(nav);setContentView(root)
        root.alpha=0f
        root.translationY=dp(8).toFloat()
        root.animate().alpha(1f).translationY(0f).setDuration(220).start()
    }
    private fun home(){
        val hero=card().apply{background=GradientDrawable(GradientDrawable.Orientation.TL_BR,intArrayOf(Color.rgb(65,42,122),Color.rgb(29,23,58),Color.rgb(37,28,70))).apply{cornerRadius=dp(24).toFloat();setStroke(dp(1),Color.rgb(112,78,177))}}
        add(hero,"СЕГОДНЯ",12f,purple,true);hero.addView(gap(5));add(hero,fmt(Store.totalToday(this)),31f,white,true);add(hero,"Время в приложениях с лимитами",14f,muted);hero.addView(gap(9))
        val enabled=serviceEnabled();add(hero,if(enabled)"● Защита включена" else "● Нужно включить службу доступности",14f,if(enabled)Color.rgb(111,222,164) else Color.rgb(255,190,93),true)
        body.addView(hero);body.addView(gap(17))
        section("Твои приложения","＋ Добавить"){chooseApp()}
        val pkgs=Store.packages(this).toList().sortedBy{appName(it).lowercase()}
        if(pkgs.isEmpty()){val e=card();add(e,"Пока нет ограничений",18f,white,true);add(e,"Добавь приложение и установи дневной лимит времени.",14f,muted);body.addView(e)}
        else pkgs.forEach{appCard(it)}
        body.addView(gap(15))
        val soon=card().apply{setPadding(dp(16),dp(11),dp(16),dp(11));background=shape(Color.rgb(30,25,52),18,Color.rgb(112,78,177))}
        add(soon,"✦  СКОРО",11f,purple,true);add(soon,"Ещё больше возможностей",16f,white,true);add(soon,"Больше статистики и контроля.",12f,muted);body.addView(soon)
    }
    private fun section(t:String,link:String,run:()->Unit){val r=LinearLayout(this).apply{gravity=Gravity.CENTER_VERTICAL};r.addView(txt(t,20f,white,true),LinearLayout.LayoutParams(0,-2,1f));r.addView(button(link,run));body.addView(r);body.addView(gap(8))}
    private fun appName(pkg:String)=try{packageManager.getApplicationLabel(packageManager.getApplicationInfo(pkg,0)).toString()}catch(_:Exception){pkg}
    private fun appCard(pkg:String){
        val name=appName(pkg);val used=Store.used(this,pkg);val limit=Store.limit(this,pkg);val left=Store.remaining(this,pkg)
        val c=card();val row=LinearLayout(this).apply{gravity=Gravity.CENTER_VERTICAL}
        try{val im=ImageView(this).apply{setImageDrawable(packageManager.getApplicationIcon(pkg));scaleType=ImageView.ScaleType.FIT_CENTER};row.addView(im,LinearLayout.LayoutParams(dp(42),dp(42)))}catch(_:Exception){}
        val names=LinearLayout(this).apply{orientation=1;setPadding(dp(12),0,0,0)}
        names.addView(txt(name,17f,white,true));names.addView(txt(if(language=="en") "Used ${fmt(used)} of ${limit} min" else "Использовано ${fmt(used)} из ${limit} мин",12f,muted))
        row.addView(names,LinearLayout.LayoutParams(0,-2,1f));row.addView(txt(fmt(left),13f,purple,true));c.addView(row);c.addView(gap(9))
        val pb=ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal).apply{max=(limit*60000).coerceAtLeast(1);progress=used.coerceAtMost(max.toLong()).toInt();progressTintList=android.content.res.ColorStateList.valueOf(purple);progressBackgroundTintList=android.content.res.ColorStateList.valueOf(Color.rgb(55,48,79))}
        c.addView(pb,LinearLayout.LayoutParams(-1,dp(6)));c.addView(gap(8))
        val actions=LinearLayout(this).apply{gravity=Gravity.CENTER_VERTICAL}
        actions.addView(button("Изменить лимит"){editLimit(pkg,name)},LinearLayout.LayoutParams(0,-2,1f))
        actions.addView(button("Убрать"){removeLimit(pkg,name)},LinearLayout.LayoutParams(0,-2,1f))
        c.addView(actions);val lp=LinearLayout.LayoutParams(-1,-2);lp.bottomMargin=dp(10);body.addView(c,lp)
    }
    private fun removeLimit(pkg:String,name:String){
        if(!Store.confirmRemove(this)){Store.setLimit(this,pkg,0);render();return}
        android.app.AlertDialog.Builder(this).setTitle(tr("Удалить ограничение?")).setMessage(tr("Таймер для приложения «")+name+tr("» будет удалён."))
            .setNegativeButton(tr("Отмена"),null).setPositiveButton(tr("Убрать")){_,_->Store.setLimit(this,pkg,0);render()}.show()
    }
    private fun stats(){
        add(body,"Твоя статистика",24f,white,true);add(body,"Учёт времени для приложений с установленными лимитами.",13f,muted);body.addView(gap(12))
        val tabs=LinearLayout(this).apply{background=shape(surface,18);setPadding(dp(4),dp(4),dp(4),dp(4))}
        listOf(7,30).forEach{d->val v=TextView(this).apply{text=if(d==7)"7 дней" else "30 дней";gravity=Gravity.CENTER;textSize=14f;setTextColor(if(period==d)white else muted);if(period==d)background=shape(Color.rgb(112,72,194),15);setPadding(dp(12),dp(10),dp(12),dp(10));setOnClickListener{period=d;render()}};tabs.addView(v,LinearLayout.LayoutParams(0,-2,1f))}
        body.addView(tabs);body.addView(gap(12))
        val total=Store.totalForLastDays(this,period);val summary=card();add(summary,"Всего за период",13f,muted);add(summary,fmt(total),30f,white,true);add(summary,if(language=="en") "Daily average: ${fmt(total/period)}" else "Среднее за день: ${fmt(total/period)}",13f,purple);body.addView(summary);body.addView(gap(12))
        val chart=card();add(chart,"Использование по дням",17f,white,true);chart.addView(gap(10))
        val values=(period-1 downTo 0).map{Store.totalForDate(this,java.time.LocalDate.now().minusDays(it.toLong()).toString())};val max=(values.maxOrNull()?:0L).coerceAtLeast(60000L)
        val graph=LinearLayout(this).apply{orientation=1}
        val bars=LinearLayout(this).apply{orientation=LinearLayout.HORIZONTAL;gravity=Gravity.BOTTOM}
        values.forEachIndexed{i,value->
            val col=LinearLayout(this).apply{orientation=1;gravity=Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL}
            val bar=View(this).apply{background=shape(if(i==values.lastIndex)purple else Color.rgb(91,67,151),7)}
            val h=dp((122.0*value.toDouble()/max).toInt().coerceAtLeast(if(value>0)7 else 3))
            col.addView(bar,LinearLayout.LayoutParams(dp(if(period==7)20 else 6),h))
            val day=if(period==7) listOf(if(language=="en") "Mon" else "Пн",if(language=="en") "Tue" else "Вт",if(language=="en") "Wed" else "Ср",if(language=="en") "Thu" else "Чт",if(language=="en") "Fri" else "Пт",if(language=="en") "Sat" else "Сб",if(language=="en") "Sun" else "Вс")[java.time.LocalDate.now().minusDays((6-i).toLong()).dayOfWeek.value-1] else ""
            col.addView(txt(day,9f,muted));bars.addView(col,LinearLayout.LayoutParams(0,dp(150),1f))
        }
        graph.addView(bars);chart.addView(graph);body.addView(chart);body.addView(gap(12))
        val top=card();add(top,"Самые используемые приложения",17f,white,true)
        val items=Store.packages(this).map{it to Store.usedForLastDays(this,it,period)}.sortedByDescending{it.second}.take(5)
        if(items.isEmpty())add(top,"Данных пока нет.",13f,muted)
        items.forEach{(pkg,time)->val line=LinearLayout(this).apply{gravity=Gravity.CENTER_VERTICAL;setPadding(0,dp(8),0,dp(8))};line.addView(txt(appName(pkg),14f,white),LinearLayout.LayoutParams(0,-2,1f));line.addView(txt(fmt(time),13f,purple,true));top.addView(line)}
        body.addView(top)
    }
    private fun settings(){
        add(body,"Настройки",24f,white,true);add(body,"Важные параметры работы TimeGuard",13f,muted);body.addView(gap(12))
        val lang=card();add(lang,"Язык",17f,white,true);add(lang,"Выбери язык интерфейса",12f,muted);lang.addView(gap(8))
        val languageRow=LinearLayout(this).apply{gravity=Gravity.CENTER_VERTICAL}
        languageRow.addView(button(if(language=="ru") "Русский  ✓" else "Русский"){setLanguage("ru")},LinearLayout.LayoutParams(0,-2,1f))
        languageRow.addView(button(if(language=="en") "English  ✓" else "English"){setLanguage("en")},LinearLayout.LayoutParams(0,-2,1f))
        lang.addView(languageRow);body.addView(lang);body.addView(gap(10))
        val service=card();add(service,"Служба защиты",17f,white,true);add(service,if(serviceEnabled())"Активна — ограничения применяются." else "Не активна — блокировка не работает.",13f,if(serviceEnabled())Color.rgb(111,222,164) else Color.rgb(255,190,93))
        service.addView(gap(8));service.addView(button("Открыть настройки доступности"){startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))});body.addView(service);body.addView(gap(10))
        val prefs=card();add(prefs,"Поведение приложения",17f,white,true)
        addSwitch(prefs,"Приостановить все ограничения",Store.isPaused(this)){Store.setPaused(this,it)}
        add(prefs,"Временно отключает блокировку, но сохраняет установленные лимиты.",12f,muted)
        prefs.addView(gap(8));addSwitch(prefs,"Подтверждать удаление таймера",Store.confirmRemove(this)){Store.setConfirmRemove(this,it)}
        prefs.addView(gap(8));add(prefs,"Лимиты автоматически обновляются каждый новый календарный день. История статистики сохраняется.",12f,muted)
        body.addView(prefs);body.addView(gap(10))
        val about=card();add(about,"О приложении",17f,white,true);add(about,"TimeGuard для Android",14f,white)
        val ver=try{packageManager.getPackageInfo(packageName,0).versionName?:"1.0"}catch(_:Exception){"1.0"}
        add(about,if(language=="en") "Version $ver" else "Версия $ver",12f,muted);add(about,"Таймеры можно изменить или удалить на главной странице.",12f,muted);body.addView(about)
    }
    private fun setLanguage(value:String){if(language==value)return;language=value;Store.setLanguage(this,value);render()}
    private fun addSwitch(parent:LinearLayout,title:String,checked:Boolean,change:(Boolean)->Unit){
        val row=LinearLayout(this).apply{gravity=Gravity.CENTER_VERTICAL;setPadding(0,dp(6),0,dp(6))}
        row.addView(txt(title,14f,white),LinearLayout.LayoutParams(0,-2,1f))
        row.addView(Switch(this).apply{isChecked=checked;setOnCheckedChangeListener{_,v->change(v)}});parent.addView(row)
    }
    private fun serviceEnabled():Boolean{
        val am=getSystemService(ACCESSIBILITY_SERVICE) as AccessibilityManager
        return am.getEnabledAccessibilityServiceList(AccessibilityServiceInfo.FEEDBACK_ALL_MASK).any{it.resolveInfo.serviceInfo.packageName==packageName}
    }
    private fun chooseApp(){
        val apps=packageManager.getInstalledApplications(0)
            .filter{it.packageName!=packageName && packageManager.getLaunchIntentForPackage(it.packageName)!=null}
            .sortedBy{packageManager.getApplicationLabel(it).toString().lowercase()}

        val dialog=android.app.Dialog(this)
        val panel=LinearLayout(this).apply{
            orientation=LinearLayout.VERTICAL
            setPadding(dp(20),dp(20),dp(20),dp(16))
            background=GradientDrawable().apply{
                setColor(Color.rgb(20,12,39))
                cornerRadius=dp(26).toFloat()
                setStroke(dp(1),Color.rgb(103,65,166))
            }
        }
        panel.addView(TextView(this).apply{
            text=tr("Выбери приложение")
            textSize=23f
            typeface=appFontMedium
            setTextColor(white)
            setPadding(dp(2),dp(2),0,dp(14))
        })
        val search=EditText(this).apply{
            hint=tr("Поиск приложений...")
            textSize=16f
            isSingleLine=true
            setTextColor(white)
            setHintTextColor(muted)
            setPadding(dp(15),dp(12),dp(15),dp(12))
            background=shape(Color.rgb(39,25,69),22,Color.rgb(91,58,143))
        }
        panel.addView(search,LinearLayout.LayoutParams(-1,dp(54)))
        panel.addView(gap(12))
        val list=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL}
        val scroll=ScrollView(this).apply{
            isFillViewport=false
            clipToPadding=false
            addView(list)
        }
        panel.addView(scroll,LinearLayout.LayoutParams(-1,0,1f))
        val cancel=TextView(this).apply{
            text=tr("Отмена")
            textSize=16f
            typeface=appFontMedium
            gravity=Gravity.CENTER
            setTextColor(purple)
            background=shape(Color.rgb(39,25,69),22,Color.rgb(91,58,143))
            setPadding(0,dp(14),0,dp(14))
            setOnClickListener{dialog.dismiss()}
        }
        panel.addView(gap(10))
        panel.addView(cancel,LinearLayout.LayoutParams(-1,-2))

        fun fill(query:String){
            list.removeAllViews()
            val filtered=apps.filter{
                packageManager.getApplicationLabel(it).toString().contains(query,true)
            }
            if(filtered.isEmpty()){
                list.addView(TextView(this).apply{
                    text=tr("Ничего не найдено")
                    textSize=15f
                    gravity=Gravity.CENTER
                    setTextColor(muted)
                    setPadding(0,dp(28),0,dp(28))
                })
            }
            filtered.forEach{app->
                val row=LinearLayout(this).apply{
                    gravity=Gravity.CENTER_VERTICAL
                    setPadding(dp(8),dp(9),dp(8),dp(9))
                    background=shape(Color.TRANSPARENT,16)
                    isClickable=true
                    isFocusable=true
                }
                val icon=ImageView(this).apply{
                    try{setImageDrawable(packageManager.getApplicationIcon(app.packageName))}catch(_:Exception){}
                    scaleType=ImageView.ScaleType.FIT_CENTER
                }
                row.addView(icon,LinearLayout.LayoutParams(dp(42),dp(42)))
                val label=TextView(this).apply{
                    text=packageManager.getApplicationLabel(app).toString()
                    textSize=16f
                    typeface=appFont
                    setTextColor(white)
                    setPadding(dp(14),0,0,0)
                }
                row.addView(label,LinearLayout.LayoutParams(0,-2,1f))
                row.setOnClickListener{
                    dialog.dismiss()
                    editLimit(app.packageName,packageManager.getApplicationLabel(app).toString())
                }
                list.addView(row,LinearLayout.LayoutParams(-1,-2))
            }
        }
        fill("")
        search.addTextChangedListener(object:android.text.TextWatcher{
            override fun beforeTextChanged(s:CharSequence?,start:Int,count:Int,after:Int){}
            override fun onTextChanged(s:CharSequence?,start:Int,before:Int,count:Int){fill(s?.toString().orEmpty())}
            override fun afterTextChanged(s:android.text.Editable?){}
        })
        dialog.setContentView(panel)
        dialog.setCancelable(true)
        dialog.window?.apply{
            setBackgroundDrawableResource(android.R.color.transparent)
            val width=(resources.displayMetrics.widthPixels*0.90f).toInt()
            setLayout(width,(resources.displayMetrics.heightPixels*0.82f).toInt())
            addFlags(android.view.WindowManager.LayoutParams.FLAG_DIM_BEHIND)
            attributes=attributes.apply{dimAmount=0.72f}
        }
        dialog.show()
        dialog.window?.setLayout(
            (resources.displayMetrics.widthPixels*0.90f).toInt(),
            (resources.displayMetrics.heightPixels*0.82f).toInt()
        )
    }
    private fun editLimit(pkg:String,name:String){
        val dialog=android.app.Dialog(this)
        val panel=LinearLayout(this).apply{orientation=1;setPadding(dp(22),dp(22),dp(22),dp(18));background=GradientDrawable().apply{setColor(Color.rgb(20,12,39));cornerRadius=dp(26).toFloat();setStroke(dp(1),Color.rgb(103,65,166))}}
        panel.addView(TextView(this).apply{text=tr("Лимит: ")+name;textSize=22f;typeface=appFontMedium;setTextColor(white)})
        panel.addView(gap(8))
        panel.addView(TextView(this).apply{text=tr("Сколько минут в день можно использовать приложение?");textSize=14f;setTextColor(muted)})
        panel.addView(gap(14))
        val input=EditText(this).apply{inputType=android.text.InputType.TYPE_CLASS_NUMBER;hint=tr("Например, 30");setText(if(Store.limit(this@MainActivity,pkg)>0)Store.limit(this@MainActivity,pkg).toString() else "30");textSize=20f;setTextColor(white);setHintTextColor(muted);setPadding(dp(16),dp(13),dp(16),dp(13));background=shape(Color.rgb(39,25,69),18,Color.rgb(110,76,176))}
        panel.addView(input,LinearLayout.LayoutParams(-1,dp(56)));panel.addView(gap(18))
        val actions=LinearLayout(this).apply{gravity=Gravity.CENTER_VERTICAL}
        actions.addView(button("Отмена"){dialog.dismiss()},LinearLayout.LayoutParams(0,-2,1f))
        actions.addView(button("Сохранить"){val n=input.text.toString().toIntOrNull()?:0;if(n in 1..1440){Store.setLimit(this,pkg,n);dialog.dismiss();render()}else Toast.makeText(this,tr("Введи число от 1 до 1440"),Toast.LENGTH_SHORT).show()},LinearLayout.LayoutParams(0,-2,1f))
        panel.addView(actions);dialog.setContentView(panel);dialog.setCancelable(true);dialog.window?.setBackgroundDrawableResource(android.R.color.transparent);dialog.show()
        dialog.window?.setLayout((resources.displayMetrics.widthPixels*0.90f).toInt(),-2)
        panel.alpha=0f;panel.scaleX=0.96f;panel.scaleY=0.96f;panel.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(180).start()
    }
    private fun fmt(ms:Long):String{val m=(ms/60000L).coerceAtLeast(0);val h=m/60;return if(language=="en"){if(h>0)"${h} hr ${m%60} min" else "${m} min"}else{if(h>0)"${h} ч ${m%60} мин" else "${m} мин"}}
}
