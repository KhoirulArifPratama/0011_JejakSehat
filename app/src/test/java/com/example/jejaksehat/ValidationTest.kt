package com.example.jejaksehat

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ValidationTest {
    @Test fun validMemberFields() { assertTrue(Validation.name("Budi")); assertTrue(Validation.height("170")); assertTrue(Validation.weight("65")) }
    @Test fun invalidMemberRanges() { assertFalse(Validation.height("20")); assertFalse(Validation.height("300")); assertFalse(Validation.weight("0")) }
    @Test fun futureDateRejected() { assertFalse(Validation.dateNotFuture("2999-01-01")); assertTrue(Validation.dateNotFuture("2020-01-01")); assertFalse(Validation.dateNotFuture("tanggal")) }
    @Test fun categoryIsCaseInsensitive() { assertTrue(Validation.recordCategory(" penyakit ")); assertFalse(Validation.recordCategory("demam")) }
    @Test fun medicalDocumentRule() { assertTrue(Validation.document("image/jpeg", 1024)); assertFalse(Validation.document("application/pdf", 1024)); assertFalse(Validation.document("image/png", 6L * 1024 * 1024)) }
    @Test fun visitNeedsComplaintOrDiagnosis() { assertTrue(Validation.visitHasComplaintOrDiagnosis("Demam", "")); assertFalse(Validation.visitHasComplaintOrDiagnosis("", "")) }
    @Test fun emailFormatMustBeComplete() { assertTrue(Validation.email("pasien@jejaksehat.local")); assertFalse(Validation.email("pasien")); assertFalse(Validation.email("pasien@localhost")) }
    @Test fun nameAndRelationMustNotBeBlank() { assertTrue(Validation.name("  Ani  ")); assertFalse(Validation.name(" A ")); assertTrue(Validation.relation("Ayah")); assertFalse(Validation.relation("   ")) }
    @Test fun heightAndWeightBoundaries() { assertTrue(Validation.height("30")); assertTrue(Validation.height("250")); assertFalse(Validation.height("29")); assertFalse(Validation.height("251")); assertTrue(Validation.weight("1")); assertTrue(Validation.weight("300")); assertFalse(Validation.weight("0.5")); assertFalse(Validation.weight("301")) }
    @Test fun documentSizeBoundaryIsInclusive() { val limit = 5L * 1024 * 1024; assertTrue(Validation.document("image/jpeg", limit)); assertTrue(Validation.document("image/png", limit)); assertFalse(Validation.document("image/jpeg", limit + 1)) }
    @Test fun personNameRejectsDigitsAndSymbols() { assertTrue(Validation.personName("Raka Pratama")); assertTrue(Validation.personName("Siti Nur'aini")); assertFalse(Validation.personName("Raka 123")); assertFalse(Validation.personName("R@ka")); assertFalse(Validation.personName("Al")) }
    @Test fun phoneAcceptsNumbersAndRejectsLetters() { assertTrue(Validation.phone("081234567890")); assertTrue(Validation.phone("+62 812-3456-7890")); assertFalse(Validation.phone("0812abc3456")); assertFalse(Validation.phone("0812")); assertFalse(Validation.phone("0812.3456.789")) }
}
