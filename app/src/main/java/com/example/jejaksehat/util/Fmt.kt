package com.example.jejaksehat.util

import java.time.Instant
import java.time.LocalDate
import java.time.Period
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

object Fmt {
    private val localeId = Locale.forLanguageTag("id-ID")
    private val pretty = DateTimeFormatter.ofPattern("d MMM yyyy", localeId)

    /**
     * Menerima "yyyy-MM-dd" maupun timestamp ISO lengkap dari API, lalu
     * mengembalikan tanggal kalender yang benar di zona waktu perangkat.
     */
    private fun parseDate(iso: String?): LocalDate? {
        if (iso.isNullOrBlank()) return null
        val raw = iso.trim()
        if (raw.length == 10 && raw[4] == '-' && raw[7] == '-') {
            return runCatching { LocalDate.parse(raw) }.getOrNull()
        }
        return runCatching {
            Instant.parse(raw).atZone(ZoneId.systemDefault()).toLocalDate()
        }.recoverCatching {
            LocalDate.parse(raw.take(10))
        }.getOrNull()
    }

    fun todayIso(): String = LocalDate.now().toString()

    fun prettyDate(iso: String?): String {
        if (iso.isNullOrBlank()) return "-"
        val date = parseDate(iso) ?: return iso
        return date.format(pretty)
    }

    fun isFuture(iso: String?): Boolean {
        if (iso.isNullOrBlank()) return false
        val date = parseDate(iso) ?: return true
        return date.isAfter(LocalDate.now())
    }

    fun initials(name: String?): String = name.orEmpty().trim()
        .split(Regex("\\s+"))
        .filter { it.isNotBlank() }
        .take(2)
        .map { it.first().uppercaseChar() }
        .joinToString("")
        .ifBlank { "?" }

    fun isoToMillis(iso: String?): Long? =
        parseDate(iso)?.atStartOfDay(ZoneOffset.UTC)?.toInstant()?.toEpochMilli()

    fun millisToIso(millis: Long): String =
        Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate().toString()

    fun year(iso: String?): String = parseDate(iso)?.year?.toString() ?: iso?.takeIf { it.length >= 4 }?.substring(0, 4).orEmpty()

    fun age(iso: String?): String {
        val date = parseDate(iso) ?: return "-"
        val period = Period.between(date, LocalDate.now())
        val years = period.years
        return when {
            years <= 0 -> "${period.months} bln"
            else -> "$years th"
        }
    }

    fun day(iso: String?): String =
        parseDate(iso)?.dayOfMonth?.toString()?.padStart(2, '0') ?: "-"

    fun monthShort(iso: String?): String =
        parseDate(iso)?.format(DateTimeFormatter.ofPattern("MMM", localeId)) ?: "-"
}

object Rules {
    private val emailRegex = Regex("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")
    private val phoneRegex = Regex("^\\+?[0-9][0-9 \\-]*$")
    private val nameRegex = Regex("^[\\p{L}][\\p{L} .'-]*$")

    fun name(v: String): String? {
        val t = v.trim()
        return when {
            t.isEmpty() -> "Nama lengkap wajib diisi"
            t.length < 3 -> "Nama lengkap minimal 3 karakter"
            !nameRegex.matches(t) -> "Nama hanya boleh berisi huruf, spasi, titik, apostrof, dan tanda hubung"
            else -> null
        }
    }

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

    fun phone(v: String, required: Boolean = false): String? {
        val t = v.trim()
        if (t.isEmpty()) return if (required) "Nomor HP wajib diisi" else null
        if (!phoneRegex.matches(t)) return "Nomor HP hanya boleh berisi angka, spasi, +, dan -"
        val digits = t.filter { it.isDigit() }
        if (digits.length !in 10..15) return "Nomor HP harus 10-15 digit"
        return null
    }

    fun dateNotFuture(v: String, label: String): String? =
        if (v.isBlank()) null else if (Fmt.isFuture(v)) "$label tidak boleh di masa depan" else null
}
