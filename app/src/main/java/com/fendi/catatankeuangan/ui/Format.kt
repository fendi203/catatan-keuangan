package com.fendi.catatankeuangan.ui

import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

val ID_LOCALE: Locale = Locale.forLanguageTag("id-ID")
private val dayHeader = DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", ID_LOCALE)
private val shortDate = DateTimeFormatter.ofPattern("d MMM yyyy", ID_LOCALE)
private val monthFmt = DateTimeFormatter.ofPattern("MMMM yyyy", ID_LOCALE)

fun dayHeader(epochDay: Long, today: LocalDate = LocalDate.now()): String {
    val d = LocalDate.ofEpochDay(epochDay)
    return when (d) {
        today -> "Hari ini"
        today.minusDays(1) -> "Kemarin"
        else -> d.format(dayHeader)
    }
}

fun shortDate(epochDay: Long): String = LocalDate.ofEpochDay(epochDay).format(shortDate)

fun monthLabel(ym: YearMonth): String =
    ym.format(monthFmt).replaceFirstChar { it.titlecase(ID_LOCALE) }
