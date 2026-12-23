package ru.school9a.widget

import android.app.Activity
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

class MainActivity : Activity() {
    private val handler = Handler(Looper.getMainLooper())
    private lateinit var content: LinearLayout
    private val tick = object : Runnable { override fun run() { render(); handler.postDelayed(this, 30_000) } }
    override fun onCreate(savedInstanceState: Bundle?) { super.onCreate(savedInstanceState); content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(20),dp(24),dp(20),dp(20)); setBackgroundColor(Color.rgb(13,13,15)) }; setContentView(content); render() }
    override fun onResume() { super.onResume(); handler.post(tick) }
    override fun onPause() { super.onPause(); handler.removeCallbacks(tick) }
    private fun render() {
        content.removeAllViews()
        val date = LocalDate.now()
        addText("9 «А»   |   " + date.format(DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale("ru"))), 18, "#FFFFFF", true, 0, 14)
        val s = TimeStatus.calculate()
        addText(s.label, 13, "#BDBDC2", true, 0, 6)
        addText(s.subject, 30, "#FFFFFF", true, 0, 0)
        if (s.room.isNotBlank()) addText(s.room, 16, "#FFFFFF", true, 0, 8)
        if (s.time.isNotBlank()) addText(s.time, 22, "#FFFFFF", true, 0, 4)
        if (s.remaining.isNotBlank()) addText(s.remaining, 14, "#BDBDC2", false, 0, 14)
        addText("ДАЛЬШЕ", 13, "#BDBDC2", true, 0, 4)
        addText(s.next?.let { "${it.subject}  •  ${it.timeText()}  •  ${if (it.room == "—") "без кабинета" else if (it.room == "Спортзал") it.room else "каб. ${it.room}"}" } ?: s.nextMeta, 17, "#FFFFFF", true, 0, 16)
        addText("РАСПИСАНИЕ НА ДЕНЬ", 13, "#BDBDC2", true, 0, 8)
        if (s.lessons.isEmpty()) addText("На сегодня занятий нет", 16, "#FFFFFF", false, 0, 8)
        s.lessons.forEach { l ->
            val row = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(0),dp(8),dp(0),dp(8)) }
            val title = TextView(this).apply { text = "${l.number}. ${l.subject}"; setTextColor(Color.WHITE); textSize = 16f; setTypeface(null, Typeface.BOLD) }
            val detail = TextView(this).apply { text = "${l.timeText()}   •   ${if(l.room=="—") "кабинет не указан" else if(l.room=="Спортзал") l.room else "каб. ${l.room}"}"; setTextColor(Color.LTGRAY); textSize = 13f }
            row.addView(title); row.addView(detail); content.addView(row, LinearLayout.LayoutParams(-1,-2))
            val line = TextView(this).apply { setBackgroundColor(Color.rgb(55,55,59)); height = dp(1) }; content.addView(line)
        }
        addText("Время обновляется автоматически на экране приложения. В виджете нажми нижнюю строку для обновления.", 11, "#88888E", false, 0, 12)
    }
    private fun addText(text:String, size:Int, color:String, bold:Boolean, top:Int, bottom:Int) {
        val v = TextView(this).apply { this.text=text; textSize=size.toFloat(); setTextColor(Color.parseColor(color)); if(bold) setTypeface(null, Typeface.BOLD); setPadding(0,dp(top),0,dp(bottom)) }
        content.addView(v, LinearLayout.LayoutParams(-1,-2))
    }
    private fun dp(v:Int) = (v * resources.displayMetrics.density).toInt()
}
