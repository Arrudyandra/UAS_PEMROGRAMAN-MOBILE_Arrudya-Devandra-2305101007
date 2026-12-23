package com.example.util

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

object DateAndFormatUtils {
  private val indonesiaLocale = Locale.forLanguageTag("id-ID")

  private val rupiahSymbols =
    DecimalFormatSymbols(indonesiaLocale).apply {
      groupingSeparator = '.'
      decimalSeparator = ','
    }

  private val integerFormatter = DecimalFormat("#,###", rupiahSymbols)

  fun todayIsoDate(): String {
    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    return sdf.format(Date())
  }

  fun currentMonthKey(): String {
    val sdf = SimpleDateFormat("yyyy-MM", Locale.US)
    return sdf.format(Date())
  }

  fun currentTimeFormatted(): String {
    val sdf = SimpleDateFormat("HH:mm", Locale.US)
    return sdf.format(Date())
  }

  fun yesterdayIsoDate(): String {
    val cal = Calendar.getInstance()
    cal.add(Calendar.DAY_OF_YEAR, -1)
    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    return sdf.format(cal.time)
  }

  fun currentHourOfDay(): Int = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)

  fun formatFullDateDisplay(isoDate: String): String {
    val parsed = parseIsoDate(isoDate) ?: return isoDate
    val sdf = SimpleDateFormat("EEEE, d MMMM yyyy", indonesiaLocale)
    return sdf.format(parsed)
  }

  fun formatShortDateDisplay(isoDate: String): String {
    val parsed = parseIsoDate(isoDate) ?: return isoDate
    val sdf = SimpleDateFormat("d MMM yyyy", indonesiaLocale)
    return sdf.format(parsed)
  }

  fun formatMonthYearDisplay(monthKey: String): String {
    val parsed =
      runCatching {
        SimpleDateFormat("yyyy-MM", Locale.US).parse(monthKey)
      }.getOrNull() ?: return monthKey
    val sdf = SimpleDateFormat("MMMM yyyy", indonesiaLocale)
    return sdf.format(parsed)
  }

  fun formatDateGroupLabel(isoDate: String, todayLabel: String, yesterdayLabel: String): String {
    return when (isoDate) {
      todayIsoDate() -> "$todayLabel · ${formatShortDateDisplay(isoDate)}"
      yesterdayIsoDate() -> "$yesterdayLabel · ${formatShortDateDisplay(isoDate)}"
      else -> formatFullDateDisplay(isoDate)
    }
  }

  fun isoDateToUtcMillis(isoDate: String): Long {
    val parsed = parseIsoDate(isoDate) ?: Date()
    val localCal = Calendar.getInstance().apply { time = parsed }
    val utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
      clear()
      set(
        localCal.get(Calendar.YEAR),
        localCal.get(Calendar.MONTH),
        localCal.get(Calendar.DAY_OF_MONTH),
      )
    }
    return utcCal.timeInMillis
  }

  fun utcMillisToIsoDate(utcMillis: Long): String {
    val utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
      timeInMillis = utcMillis
    }
    val localCal = Calendar.getInstance().apply {
      clear()
      set(
        utcCal.get(Calendar.YEAR),
        utcCal.get(Calendar.MONTH),
        utcCal.get(Calendar.DAY_OF_MONTH),
      )
    }
    return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(localCal.time)
  }

  fun formatRupiah(amount: Long): String {
    val safeAmount = if (amount < 0L) -amount else amount
    val prefix = if (amount < 0L) "-Rp " else "Rp "
    return prefix + integerFormatter.format(safeAmount)
  }

  fun formatDigitsWithDots(rawDigits: String): String {
    val clean = rawDigits.filter { it.isDigit() }.take(12)
    if (clean.isEmpty()) return ""
    val number = clean.toLongOrNull() ?: return ""
    return integerFormatter.format(number)
  }

  fun parseRupiahInput(input: String): Long {
    val digits = input.filter { it.isDigit() }
    return digits.toLongOrNull() ?: 0L
  }

  fun formatTime(hour: Int, minute: Int): String =
    String.format(Locale.US, "%02d:%02d", hour.coerceIn(0, 23), minute.coerceIn(0, 59))

  fun parseTime(time: String): Pair<Int, Int> {
    val parts = time.split(":")
    val hour = parts.getOrNull(0)?.toIntOrNull()?.coerceIn(0, 23) ?: 7
    val minute = parts.getOrNull(1)?.toIntOrNull()?.coerceIn(0, 59) ?: 0
    return hour to minute
  }

  private fun parseIsoDate(isoDate: String): Date? =
    runCatching {
      SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(isoDate)
    }.getOrNull()
}
