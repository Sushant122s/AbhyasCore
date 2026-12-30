package `in`.abhyascore.core.common

/**
 * Pure Kotlin API-24-safe replacements for API 26+ JDK utilities
 * (java.util.Base64, java.time.LocalDate, java.time.Instant) and strict SHA-256 validation.
 * Works identically on Android API 24+, API 36, and plain JVM unit tests.
 */
object Api24Compat {

    private const val BASE64_ALPHABET = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/"
    private val BASE64_DECODE_TABLE = IntArray(128) { -1 }.apply {
        for (i in BASE64_ALPHABET.indices) {
            this[BASE64_ALPHABET[i].code] = i
        }
    }

    private val SHA256_HEX_REGEX = Regex("^[0-9a-fA-F]{64}$")
    private val ISO_DATE_REGEX = Regex("^(\\d{4})-(\\d{2})-(\\d{2})$")
    private val ISO_INSTANT_REGEX = Regex(
        "^(\\d{4})-(\\d{2})-(\\d{2})T(\\d{2}):(\\d{2}):(\\d{2})(?:\\.(\\d{1,9}))?(Z|([+-])(\\d{2}):(\\d{2}))$"
    )

    fun isValidSha256Hex(value: String?): Boolean =
        !value.isNullOrBlank() && SHA256_HEX_REGEX.matches(value.trim())

    fun normalizeSha256Hex(value: String?): String? {
        val trimmed = value?.trim() ?: return null
        return if (SHA256_HEX_REGEX.matches(trimmed)) trimmed.lowercase() else null
    }

    /**
     * Strict standard RFC-4648 Base64 decoder (ASCII line whitespace permitted).
     * Rejects non-Base64 characters, invalid length, or malformed padding.
     */
    fun decodeBase64Strict(input: String): ByteArray {
        val cleaned = buildString(input.length) {
            for (ch in input) {
                when (ch) {
                    ' ', '\n', '\r', '\t' -> Unit
                    else -> append(ch)
                }
            }
        }
        if (cleaned.isEmpty()) return ByteArray(0)
        require(cleaned.length % 4 == 0) { "Invalid Base64 length: ${cleaned.length}" }

        var padding = 0
        if (cleaned.endsWith("==")) padding = 2
        else if (cleaned.endsWith("=")) padding = 1

        val outLen = (cleaned.length / 4) * 3 - padding
        val out = ByteArray(outLen)
        var outIdx = 0
        var i = 0
        while (i < cleaned.length) {
            val isLastBlock = i == cleaned.length - 4
            val c0 = decodeChar(cleaned[i])
            val c1 = decodeChar(cleaned[i + 1])
            val ch2 = cleaned[i + 2]
            val ch3 = cleaned[i + 3]

            require(ch2 != '=' || (isLastBlock && ch3 == '=')) { "Invalid Base64 padding placement" }
            require(ch3 != '=' || isLastBlock) { "Invalid Base64 padding placement" }

            val c2 = if (ch2 == '=') 0 else decodeChar(ch2)
            val c3 = if (ch3 == '=') 0 else decodeChar(ch3)

            val triple = (c0 shl 18) or (c1 shl 12) or (c2 shl 6) or c3
            out[outIdx++] = ((triple shr 16) and 0xFF).toByte()
            if (ch2 != '=') out[outIdx++] = ((triple shr 8) and 0xFF).toByte()
            if (ch3 != '=') out[outIdx++] = (triple and 0xFF).toByte()
            i += 4
        }
        return out
    }

    /**
     * Standard RFC-4648 Base64 encoder without line wrapping.
     */
    fun encodeBase64(bytes: ByteArray): String {
        if (bytes.isEmpty()) return ""
        val out = StringBuilder(((bytes.size + 2) / 3) * 4)
        var i = 0
        while (i < bytes.size) {
            val b0 = bytes[i].toInt() and 0xFF
            val hasB1 = i + 1 < bytes.size
            val hasB2 = i + 2 < bytes.size
            val b1 = if (hasB1) bytes[i + 1].toInt() and 0xFF else 0
            val b2 = if (hasB2) bytes[i + 2].toInt() and 0xFF else 0
            val triple = (b0 shl 16) or (b1 shl 8) or b2
            out.append(BASE64_ALPHABET[(triple shr 18) and 0x3F])
            out.append(BASE64_ALPHABET[(triple shr 12) and 0x3F])
            out.append(if (hasB1) BASE64_ALPHABET[(triple shr 6) and 0x3F] else '=')
            out.append(if (hasB2) BASE64_ALPHABET[triple and 0x3F] else '=')
            i += 3
        }
        return out.toString()
    }

    /**
     * Parses strict ISO-8601 date (`YYYY-MM-DD`) into epoch day (1970-01-01 = 0).
     * Returns null for blank, malformed, or invalid calendar dates (e.g. 2025-02-29).
     */
    fun parseIsoDateToEpochDay(iso: String): Long? {
        val trimmed = iso.trim()
        val match = ISO_DATE_REGEX.matchEntire(trimmed) ?: return null
        val year = match.groupValues[1].toInt()
        val month = match.groupValues[2].toInt()
        val day = match.groupValues[3].toInt()
        if (!isValidCalendarDate(year, month, day)) return null
        return daysFromCivil(year, month, day)
    }

    /**
     * Parses strict ISO-8601 timestamp with `Z` or `±HH:MM` offset into UTC epoch milliseconds.
     * Returns null for blank, malformed, or out-of-range dates/times.
     */
    fun parseIsoInstantMillis(iso: String): Long? {
        val trimmed = iso.trim()
        val match = ISO_INSTANT_REGEX.matchEntire(trimmed) ?: return null
        val year = match.groupValues[1].toInt()
        val month = match.groupValues[2].toInt()
        val day = match.groupValues[3].toInt()
        val hour = match.groupValues[4].toInt()
        val minute = match.groupValues[5].toInt()
        val second = match.groupValues[6].toInt()
        val fracStr = match.groupValues[7]
        val zone = match.groupValues[8]

        if (!isValidCalendarDate(year, month, day)) return null
        if (hour !in 0..23 || minute !in 0..59 || second !in 0..59) return null

        val offsetSeconds = if (zone == "Z") {
            0L
        } else {
            val sign = if (match.groupValues[9] == "-") -1L else 1L
            val offH = match.groupValues[10].toLong()
            val offM = match.groupValues[11].toLong()
            if (offH > 18L || offM > 59L || (offH == 18L && offM > 0L)) return null
            sign * (offH * 3600L + offM * 60L)
        }

        val millisPart = if (fracStr.isEmpty()) {
            0L
        } else {
            fracStr.padEnd(3, '0').substring(0, 3).toLong()
        }

        val epochDay = daysFromCivil(year, month, day)
        val totalSeconds = epochDay * 86_400L + hour * 3600L + minute * 60L + second - offsetSeconds
        return totalSeconds * 1000L + millisPart
    }

    private fun decodeChar(ch: Char): Int {
        val code = ch.code
        require(code < 128 && BASE64_DECODE_TABLE[code] >= 0) { "Invalid Base64 character: '$ch'" }
        return BASE64_DECODE_TABLE[code]
    }

    private fun isLeapYear(year: Int): Boolean =
        (year % 4 == 0 && year % 100 != 0) || (year % 400 == 0)

    private fun isValidCalendarDate(year: Int, month: Int, day: Int): Boolean {
        if (year < 1 || month !in 1..12) return false
        val maxDay = when (month) {
            1, 3, 5, 7, 8, 10, 12 -> 31
            4, 6, 9, 11 -> 30
            2 -> if (isLeapYear(year)) 29 else 28
            else -> return false
        }
        return day in 1..maxDay
    }

    // Howard Hinnant's civil-to-days algorithm (proleptic Gregorian calendar, 1970-01-01 = 0).
    private fun daysFromCivil(year: Int, month: Int, day: Int): Long {
        val y = year.toLong() - if (month <= 2) 1L else 0L
        val era = (if (y >= 0L) y else y - 399L) / 400L
        val yoe = y - era * 400L
        val m = month.toLong()
        val doy = (153L * (m + if (m > 2L) -3L else 9L) + 2L) / 5L + day.toLong() - 1L
        val doe = yoe * 365L + yoe / 4L - yoe / 100L + doy
        return era * 146_097L + doe - 719_468L
    }
}
