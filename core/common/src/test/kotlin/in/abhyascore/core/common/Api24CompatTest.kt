package `in`.abhyascore.core.common

import org.junit.Assert.*
import org.junit.Test

class Api24CompatTest {

    @Test
    fun base64RoundTripAndRejectsMalformedInputs() {
        val samples = listOf("", "a", "ab", "abc", "AbhyasCore-OTA-P256-Test-✓", "0123456789")
        for (s in samples) {
            val encoded = Api24Compat.encodeBase64(s.toByteArray(Charsets.UTF_8))
            val decoded = String(Api24Compat.decodeBase64Strict(encoded), Charsets.UTF_8)
            assertEquals(s, decoded)
        }
        // Standard RFC-4648 vectors
        assertEquals("Zm9vYmFy", Api24Compat.encodeBase64("foobar".toByteArray()))
        assertEquals("foobar", String(Api24Compat.decodeBase64Strict("Zm9v\nYmFy")))

        // Invalid length / char / padding placement
        assertThrows(IllegalArgumentException::class.java) { Api24Compat.decodeBase64Strict("abc") }
        assertThrows(IllegalArgumentException::class.java) { Api24Compat.decodeBase64Strict("ab*=") }
        assertThrows(IllegalArgumentException::class.java) { Api24Compat.decodeBase64Strict("ab=c") }
        assertThrows(IllegalArgumentException::class.java) { Api24Compat.decodeBase64Strict("a===abcd") }
    }

    @Test
    fun isoDateParsingHandlesLeapYearsAndInvalidDates() {
        assertEquals(0L, Api24Compat.parseIsoDateToEpochDay("1970-01-01"))
        val d2024 = Api24Compat.parseIsoDateToEpochDay("2024-02-29")!!
        val dMar = Api24Compat.parseIsoDateToEpochDay("2024-03-01")!!
        assertEquals(1L, dMar - d2024)

        assertNull(Api24Compat.parseIsoDateToEpochDay("2025-02-29")) // not a leap year
        assertNull(Api24Compat.parseIsoDateToEpochDay("2026-13-01"))
        assertNull(Api24Compat.parseIsoDateToEpochDay("2026-04-31"))
        assertNull(Api24Compat.parseIsoDateToEpochDay("not-a-date"))
        assertNull(Api24Compat.parseIsoDateToEpochDay(""))
    }

    @Test
    fun isoInstantParsingSupportsUtcAndOffsetsAndRejectsInvalid() {
        assertEquals(0L, Api24Compat.parseIsoInstantMillis("1970-01-01T00:00:00Z"))
        assertEquals(123L, Api24Compat.parseIsoInstantMillis("1970-01-01T00:00:00.123Z"))
        assertEquals(0L, Api24Compat.parseIsoInstantMillis("1970-01-01T05:30:00+05:30"))
        assertEquals(3_600_000L, Api24Compat.parseIsoInstantMillis("1970-01-01T00:00:00-01:00"))
        assertEquals(1_767_225_599_000L, Api24Compat.parseIsoInstantMillis("2025-12-31T23:59:59Z"))

        assertNull(Api24Compat.parseIsoInstantMillis("2026-12-30T24:00:00Z"))
        assertNull(Api24Compat.parseIsoInstantMillis("2026-02-29T10:00:00Z"))
        assertNull(Api24Compat.parseIsoInstantMillis("2026-12-30 10:00:00Z"))
        assertNull(Api24Compat.parseIsoInstantMillis("invalid"))
    }

    @Test
    fun strictSha256ValidationAcceptsOnly64HexChars() {
        assertTrue(Api24Compat.isValidSha256Hex("a".repeat(64)))
        assertTrue(Api24Compat.isValidSha256Hex("0123456789ABCDEF".repeat(4)))
        assertEquals("0123456789abcdef".repeat(4), Api24Compat.normalizeSha256Hex("  " + "0123456789ABCDEF".repeat(4) + "  "))

        assertFalse(Api24Compat.isValidSha256Hex(null))
        assertFalse(Api24Compat.isValidSha256Hex(""))
        assertFalse(Api24Compat.isValidSha256Hex("   "))
        assertFalse(Api24Compat.isValidSha256Hex("a".repeat(63)))
        assertFalse(Api24Compat.isValidSha256Hex("a".repeat(65)))
        assertFalse(Api24Compat.isValidSha256Hex("g".repeat(64)))
    }
}
