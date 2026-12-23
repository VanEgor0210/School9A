package ru.school9a.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews

class ScheduleWidget : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        refreshAll(context, manager, ids)
        WidgetUpdateScheduler.scheduleNextMinute(context)
    }

    override fun onEnabled(context: Context) {
        super.onEnabled(context)
        WidgetUpdateScheduler.scheduleNextMinute(context)
    }

    override fun onDisabled(context: Context) {
        WidgetUpdateScheduler.cancel(context)
        super.onDisabled(context)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_REFRESH) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(ComponentName(context, ScheduleWidget::class.java))
            refreshAll(context, manager, ids)
        }
    }

    companion object {
        const val ACTION_REFRESH = "ru.school9a.widget.REFRESH"

        fun refreshAll(context: Context, manager: AppWidgetManager, ids: IntArray) {
            ids.forEach { update(context, manager, it) }
        }

        fun update(context: Context, manager: AppWidgetManager, id: Int) {
            val s = TimeStatus.calculate()
            val v = RemoteViews(context.packageName, R.layout.widget)
            v.setTextViewText(R.id.currentLabel, s.label)
            v.setTextViewText(R.id.currentSubject, s.subject)
            v.setTextViewText(R.id.currentRoom, s.room)
            v.setTextViewText(R.id.currentTime, s.time)
            v.setTextViewText(R.id.currentRemaining, s.remaining)
            v.setTextViewText(R.id.nextSubject, s.next?.subject ?: "Нет занятий")
            v.setTextViewText(R.id.nextRoom, s.next?.let { if (it.room == "—") "" else if (it.room == "Спортзал") it.room else "Каб. ${it.room}" } ?: "")
            v.setTextViewText(R.id.nextTime, s.next?.timeText() ?: "")
            v.setTextViewText(R.id.nextMeta, s.nextMeta)
            v.removeAllViews(R.id.dayRows)
            s.lessons.forEach { lesson ->
                val row = RemoteViews(context.packageName, R.layout.widget_row)
                row.setTextViewText(R.id.rowSubject, "${lesson.number}. ${lesson.subject}")
                val room = if (lesson.room == "—") "" else if (lesson.room == "Спортзал") " • Спортзал" else " • каб. ${lesson.room}"
                row.setTextViewText(R.id.rowDetails, lesson.timeText() + room)
                v.addView(R.id.dayRows, row)
            }
            val open = PendingIntent.getActivity(context, 0, Intent(context, MainActivity::class.java), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
            v.setOnClickPendingIntent(R.id.widgetRoot, open)
            val refresh = PendingIntent.getBroadcast(context, 1, Intent(context, ScheduleWidget::class.java).setAction(ACTION_REFRESH), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
            v.setOnClickPendingIntent(R.id.widgetFooter, refresh)
            manager.updateAppWidget(id, v)
        }
    }
}
