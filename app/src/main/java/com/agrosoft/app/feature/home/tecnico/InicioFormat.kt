package com.agrosoft.app.feature.home.tecnico

import java.text.NumberFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private val LOCALE = Locale("es", "CO")
private val DATE = DateTimeFormatter.ofPattern("EEEE, d 'de' MMMM", LOCALE)

/** "Viernes, 23 de octubre": día de la semana con mayúscula inicial, día y mes, sin año. */
fun formatHomeDate(date: LocalDate): String =
    date.format(DATE).replaceFirstChar { it.uppercase(LOCALE) }

/** "$438.000": como en el diseño, sin espacio ni decimales. */
fun formatSummaryMoney(amount: Double): String = "$" + NumberFormat.getIntegerInstance(LOCALE).format(Math.round(amount))
