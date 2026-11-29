package com.example.jejaksehat.util

import java.time.Instant
import java.time.LocalDate
import java.time.Period
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

object Fmt {
    private val localeId = Locale("id", "ID")
    private val pretty = DateTimeFormatter.ofPattern("d MMM yyyy", localeId)

    fun todayIso(): String = LocalDate.now().toString()

    fun prettyDate(iso: String?): String {
        if (iso.isNullOrBlank()) return "-"
        return runCatching { LocalDate.parse(iso).format(pretty) }.getOrDefault(iso)
    }

    fun isFuture(iso: String?): Boolean {
        if (iso.isNullOrBlank()) return false
        return runCatching { LocalDate.parse(iso).isAfter(LocalDate.now()) }.getOrDefault(true)
    }

    fun initials(name: String?): String = name.orEmpty().trim()
        .split(Regex("\\s+"))
        .filter { it.isNotBlank() }
        .take(2)
        .map { it.first().uppercaseChar() }
        .joinToString("")
        .ifBlank { "?" }

    fun isoToMillis(iso: String?): Long? = runCatching {
        LocalDate.parse(iso).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
    }.getOrNull()

    fun millisToIso(millis: Long): String =
        Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate().toString()

    fun year(iso: String?): String = iso?.takeIf { it.length >= 4 }?.substring(0, 4).orEmpty()

    fun age(iso: String?): String {
        if (iso.isNullOrBlank()) return "-"
        val date = runCatching { LocalDate.parse(iso) }.getOrNull() ?: return "-"
        val period = Period.between(date, LocalDate.now())
        val years = period.years
        return when {
            years <= 0 -> "${period.months} bln"
            else -> "$years th"
        }
    }

    fun day(iso: String?): String =
        runCatching { LocalDate.parse(iso).dayOfMonth.toString().padStart(2, '0') }.getOrDefault("-")

    fun monthShort(iso: String?): String =
        runCatching { LocalDate.parse(iso).format(DateTimeFormatter.ofPattern("MMM", localeId)) }.getOrDefault("-")
}

object Rules {
    private val emailRegex = Regex("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")
    private val phoneRegex = Regex("^[0-9 +\\-]+$")

    fun email(v: String): String? = when {
        v.isBlank() -> "Email wajib diisi"
        !emailRegex.matches(v.trim()) -> "Format email tidak valid"
        else -> null
    }

    fun password(v: String): String? = when {
        v.isBlank() -> "Password wajib diisi"
        v.length < 8 -> "Password minimal 8 karakter"
        !v.any { it.isLetter() } || !v.any { it.isDigit() } -> "Password harus kombinasi huruf dan angka"
        else -> null
    }

    fun required(v: String, label: String, min: Int = 1): String? = when {
        v.isBlank() -> "$label wajib diisi"
        v.trim().length < min -> "$label minimal $min karakter"
        else -> null
    }

    fun optionalNumber(v: String, label: String, min: Double, max: Double): String? {
        if (v.isBlank()) return null
        val n = v.replace(',', '.').toDoubleOrNull() ?: return "$label harus berupa angka"
        return if (n < min || n > max) "$label harus antara ${min.toInt()} - ${max.toInt()}" else null
    }

    fun optionalInt(v: String, label: String, min: Int, max: Int): String? {
        if (v.isBlank()) return null
        val n = v.toIntOrNull() ?: return "$label harus berupa angka bulat"
        return if (n < min || n > max) "$label harus antara $min - $max" else null
    }

    fun phone(v: String): String? =
        if (v.isBlank() || phoneRegex.matches(v)) null else "Telepon hanya boleh angka, spasi, + dan -"

    fun dateNotFuture(v: String, label: String): String? =
        if (v.isBlank()) null else if (Fmt.isFuture(v)) "$label tidak boleh di masa depan" else null
}
