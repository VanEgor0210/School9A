package ru.school9a.widget

import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

data class Lesson(val subject: String, val room: String, val start: LocalTime, val end: LocalTime, val number: Int) {
    fun timeText() = "${start.format(FMT)} – ${end.format(FMT)}"
    companion object { val FMT: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm") }
}

object Schedule {
    private val starts = listOf("08:30","09:30","10:30","11:30","12:20","13:20","14:10")
    private val ends   = listOf("09:10","10:10","11:10","12:10","13:00","14:00","14:50")
    private fun day(vararg pairs: Pair<String,String>) = pairs.mapIndexed { i, p ->
        Lesson(p.first, p.second, LocalTime.parse(starts[i]), LocalTime.parse(ends[i]), i+1)
    }
    val week: Map<Int,List<Lesson>> = mapOf(
        1 to day("Разговоры о важном" to "18", "Алгебра" to "42", "Литература" to "25", "Физическая культура" to "Спортзал", "Физика" to "33", "Иностранный язык" to "48, 49", "Русский язык" to "43"),
        2 to day("Литература" to "25", "ОБЗР" to "18", "Химия" to "46", "Геометрия" to "42", "Физика" to "33", "Информатика 1 / 2" to "34, 47", "Алгебра" to "42"),
        3 to day("Иностранный язык" to "48, 49", "Русский язык" to "43", "Биология" to "45", "История" to "37", "Обществознание" to "37", "Алгебра" to "42", "География" to "51"),
        4 to day("Россия — мои горизонты" to "18", "Русский язык" to "43", "Геометрия" to "42", "Информатика 1 / 2" to "34, 47", "Химия" to "46", "Физика" to "33", "Биология" to "45"),
        5 to day("Труд (технология)" to "—", "История" to "37", "Литература" to "25", "Иностранный язык" to "48, 49", "Физическая культура" to "Спортзал", "География" to "51", "Вероятность и статистика" to "42")
    )
    fun today(date: LocalDate = LocalDate.now()) = week[date.dayOfWeek.value].orEmpty()
    fun breakAfter(lessonNumber: Int): Int = when (lessonNumber) { 1,2,5 -> 20; 3,4,6 -> 10; else -> 0 }
}
