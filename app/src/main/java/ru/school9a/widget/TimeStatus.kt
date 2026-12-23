package ru.school9a.widget

import java.time.LocalDate
import java.time.LocalTime

data class Status(val label:String, val subject:String, val room:String, val time:String, val remaining:String, val next:Lesson?, val nextMeta:String, val lessons:List<Lesson>)

object TimeStatus {
    fun calculate(now: LocalTime = LocalTime.now(), date: LocalDate = LocalDate.now()): Status {
        val lessons = Schedule.today(date)
        val current = lessons.firstOrNull { !now.isBefore(it.start) && now.isBefore(it.end) }
        val next = lessons.firstOrNull { now.isBefore(it.start) }
        fun mins(until: LocalTime) = kotlin.math.max(0, java.time.Duration.between(now, until).toMinutes().toInt())
        if (current != null) {
            val following = lessons.firstOrNull { it.number == current.number + 1 }
            return Status("СЕЙЧАС УРОК", current.subject, room(current.room), current.timeText(),
                "${mins(current.end)} мин до конца", following, following?.let { "${it.number} урок" } ?: "Последний урок", lessons)
        }
        if (next != null) {
            val prev = lessons.lastOrNull { it.end.isBefore(now) || it.end == now }
            val breakText = if (prev != null) "Перемена" else "До начала"
            val remain = "${mins(next.start)} мин до ${next.number} урока"
            return Status(breakText.uppercase(), breakText, "", "", remain, next, "${next.number} урок", lessons)
        }
        if (lessons.isEmpty()) return Status("СЕГОДНЯ НЕТ УРОКОВ", "Выходной", "", "", "", null, "—", lessons)
        return Status("УРОКИ ОКОНЧЕНЫ", "На сегодня всё!", "", "", "", null, "До завтра", lessons)
    }
    private fun room(value:String) = if (value == "—") "" else if (value == "Спортзал") value else "Каб. $value"
}
