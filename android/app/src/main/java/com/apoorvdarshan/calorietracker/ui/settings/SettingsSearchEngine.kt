package com.apoorvdarshan.calorietracker.ui.settings

import java.text.Normalizer

/**
 * Typo-tolerant matching for the Settings search box. Accents and case are ignored, a word may
 * be typed partly ("idio" finds Idioma), misspelled ("contraseña" is a keyword, "idoma" still
 * finds Idioma) or replaced by a related word listed in the entry's keywords ("reloj" finds
 * the watch switch). Pure Kotlin so it can be unit-tested.
 */
internal object SettingsSearchEngine {

    /** One searchable setting with its words already resolved to text. */
    data class Item<T>(val key: T, val title: String, val section: String, val keywords: List<String>)

    data class Hit<T>(val item: Item<T>, val score: Double, val usedTypo: Boolean)

    /** Ranked hits, plus a corrected query when the matches only work by fixing typos. */
    data class Result<T>(val hits: List<Hit<T>>, val didYouMean: String?)

    // Filler words that say nothing about which setting is wanted.
    private val stopWords = setOf(
        "de", "del", "la", "el", "los", "las", "mi", "mis", "y", "o", "en", "a", "al", "para", "con",
        "un", "una", "como", "donde", "quiero", "cambiar", "poner", "ver", "configurar", "activar",
        "desactivar", "quitar", "que", "se", "me", "por", "the", "my", "of", "to", "how", "where",
        "change", "set", "turn", "on", "off", "a", "an", "and", "or", "in", "for", "i"
    )

    fun normalize(text: String): String =
        Normalizer.normalize(text.lowercase(), Normalizer.Form.NFD)
            .replace(Regex("\\p{Mn}+"), "")
            .replace(Regex("[^\\p{L}\\p{N}]+"), " ")
            .trim()

    fun tokens(text: String): List<String> = normalize(text).split(' ').filter { it.isNotEmpty() }

    /** Normalized word to how it is written, so a suggestion keeps its accents ("sueño", not "sueno"). */
    private fun spellings(text: String): Map<String, String> =
        text.lowercase().split(Regex("[^\\p{L}\\p{N}]+")).filter { it.isNotEmpty() }.associateBy { normalize(it) }

    private fun queryTokens(query: String): List<String> {
        val all = tokens(query)
        return all.filter { it !in stopWords }.ifEmpty { all }
    }

    /** Optimal string alignment distance (Damerau–Levenshtein with adjacent swaps). */
    fun editDistance(a: String, b: String): Int {
        val d = Array(a.length + 1) { IntArray(b.length + 1) }
        for (i in 0..a.length) d[i][0] = i
        for (j in 0..b.length) d[0][j] = j
        for (i in 1..a.length) for (j in 1..b.length) {
            val cost = if (a[i - 1] == b[j - 1]) 0 else 1
            d[i][j] = minOf(d[i - 1][j] + 1, d[i][j - 1] + 1, d[i - 1][j - 1] + cost)
            if (i > 1 && j > 1 && a[i - 1] == b[j - 2] && a[i - 2] == b[j - 1]) {
                d[i][j] = minOf(d[i][j], d[i - 2][j - 2] + 1)
            }
        }
        return d[a.length][b.length]
    }

    private fun allowedTypos(length: Int): Int = when {
        length <= 3 -> 0
        length == 4 -> 1
        else -> 2
    }

    /** How well one typed word matches one word of a setting, and whether a typo had to be forgiven. */
    private fun wordScore(q: String, w: String): Pair<Double, Boolean> {
        if (q == w) return 1.0 to false
        if (q.length >= 2 && w.startsWith(q)) return 0.85 to false
        if (q.length >= 4 && w.contains(q)) return 0.6 to false
        if (q.length >= 4 && q.startsWith(w) && w.length >= 4) return 0.7 to false
        val allowed = allowedTypos(q.length)
        if (allowed > 0) {
            val full = editDistance(q, w)
            if (full <= allowed) return (0.78 - 0.12 * full) to true
            if (w.length > q.length && editDistance(q, w.take(q.length)) <= 1) return 0.55 to true
        }
        return 0.0 to false
    }

    private class Best(var score: Double = 0.0, var typo: Boolean = false, var word: String? = null)

    fun <T> search(query: String, items: List<Item<T>>, limit: Int = 8): Result<T> {
        val qs = queryTokens(query)
        if (qs.isEmpty()) return Result(emptyList(), null)
        val scored = items.mapNotNull { item ->
            val titleWords = tokens(item.title).toSet()
            val written = spellings(item.title) + spellings(item.section) + item.keywords.fold(emptyMap<String, String>()) { acc, k -> acc + spellings(k) }
            val words = titleWords + tokens(item.section) + item.keywords.flatMap(::tokens)
            val bests = qs.map { q ->
                val best = Best()
                for (w in words) {
                    var (s, typo) = wordScore(q, w)
                    if (s > 0 && w in titleWords) s += 0.1
                    if (s > best.score) {
                        best.score = s; best.typo = typo; best.word = written[w] ?: w
                    }
                }
                best
            }
            val matched = bests.count { it.score > 0 }
            if (matched == 0) return@mapNotNull null
            // Every word should match; with several words, half is still worth showing lower down.
            if (matched < qs.size && matched * 2 < qs.size) return@mapNotNull null
            val coverage = matched.toDouble() / qs.size
            val score = bests.sumOf { it.score } / qs.size * (if (coverage < 1.0) 0.6 else 1.0)
            Triple(Hit(item, score, bests.any { it.typo }), bests, coverage)
        }.sortedByDescending { it.first.score }

        val hits = scored.map { it.first }.distinctBy { it.item.key }.take(limit)
        // Offer "did you mean" when the best match needed a typo fixed.
        val top = scored.firstOrNull()
        val didYouMean = if (top != null && top.first.usedTypo) {
            qs.zip(top.second).joinToString(" ") { (q, b) -> if (b.typo) b.word ?: q else q }
                .takeIf { it != qs.joinToString(" ") }
        } else null
        return Result(hits, didYouMean)
    }
}
