package `in`.abhyascore.domain.engines

import java.text.Normalizer

/**
 * Unicode-safe and Hinglish-friendly search normalizer.
 */
object SearchNormalizer {

    private val diacritics = Regex("\\p{M}+")
    private val nonWord = Regex("[^\\p{L}\\p{N}\\s]+")
    private val whitespace = Regex("\\s+")

    private val hinglishAliases: Map<String, String> = mapOf(
        "pratishat" to "percentage",
        "labh" to "profit",
        "hani" to "loss",
        "anupat" to "ratio",
        "samanupat" to "proportion",
        "samvidhan" to "constitution",
        "maulik adhikar" to "fundamental rights",
        "sankhya" to "number",
        "bhajya" to "divisibility"
    )

    fun normalize(raw: String): String {
        val decomposed = Normalizer.normalize(raw.lowercase(), Normalizer.Form.NFKC)
        return decomposed
            .replace(diacritics, "")
            .replace(nonWord, " ")
            .replace(whitespace, " ")
            .trim()
    }

    fun expandQueryTokens(query: String): List<String> {
        val norm = normalize(query)
        if (norm.isBlank()) return emptyList()
        val results = mutableSetOf(norm)
        hinglishAliases.forEach { (hi, en) ->
            if (norm.contains(hi)) results += norm.replace(hi, en)
            if (norm.contains(en)) results += norm.replace(en, hi)
        }
        return results.toList()
    }

    fun matches(searchableText: String, query: String): Boolean {
        val target = normalize(searchableText)
        return expandQueryTokens(query).any { token ->
            token.isNotBlank() && target.contains(token)
        }
    }
}
