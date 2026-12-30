package com.example.jejaksehat

import java.time.LocalDate

object Validation {
    private val emailPattern = Regex("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")
    private val namePattern = Regex("^[\\p{L}][\\p{L} .'-]*$")
    private val phonePattern = Regex("^\\+?[0-9][0-9 \\-]*$")
    fun email(value: String) = emailPattern.matches(value.trim())
    fun name(value: String) = value.trim().length >= 2
    fun personName(value: String): Boolean {
        val t = value.trim()
        return t.length >= 3 && namePattern.matches(t)
    }
    fun phone(value: String): Boolean {
        val t = value.trim()
        return phonePattern.matches(t) && t.count { it.isDigit() } in 10..15
    }
    fun relation(value: String) = value.trim().isNotEmpty()
    fun height(value: String): Boolean = value.toIntOrNull()?.let { it in 30..250 } ?: false
    fun weight(value: String): Boolean = value.toDoubleOrNull()?.let { it in 1.0..300.0 } ?: false
    fun dateNotFuture(value: String): Boolean = runCatching { !LocalDate.parse(value.trim()).isAfter(LocalDate.now()) }.getOrDefault(false)
    fun recordCategory(value: String) = value.trim().uppercase() in setOf("PENYAKIT", "ALERGI")
    fun visitHasComplaintOrDiagnosis(complaint: String, diagnosis: String) = complaint.isNotBlank() || diagnosis.isNotBlank()
    fun document(mime: String, sizeBytes: Long) = mime in setOf("image/jpeg", "image/png") && sizeBytes <= 5L * 1024 * 1024
}
