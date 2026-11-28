package kr.personal.vnime

/** Separates ordinary word aliases from sentence candidates. */
enum class DictionaryType { WORD, SENTENCE }

/** One local pronunciation entry; sentence entries may contain one or more tokens. */
data class DictionaryEntry(
    val type: DictionaryType,
    val pronunciation: List<String>,
    val vietnamese: String
)

/** A displayed result and the queue prefix it replaces after a successful commit. */
data class TranslationCandidate(val text: String, val inputTokens: List<String>)

/** Keeps completed Hangul tokens transient and consumes them only after editor commit succeeds. */
class PendingTokenQueue(private val dictionary: List<DictionaryEntry>) {
    private val pending = mutableListOf<String>()

    val tokens: List<String>
        get() = pending.toList()

    /** Adds one completed non-empty Hangul token to the FIFO. */
    fun enqueue(token: String) {
        token.trim().takeIf(String::isNotEmpty)?.let(pending::add)
    }

    /** Returns exact multi-token sentences before candidates for the oldest completed token. */
    fun candidates(): List<TranslationCandidate> {
        val phrases = dictionary
            .filter {
                it.type == DictionaryType.SENTENCE &&
                    it.pronunciation.size in 3..4 && pending.startsWith(it.pronunciation)
            }
            .sortedByDescending { it.pronunciation.size }
            .map { TranslationCandidate(it.vietnamese, pending.take(it.pronunciation.size)) }
        if (phrases.isNotEmpty()) return phrases

        val head = pending.firstOrNull() ?: return emptyList()
        return candidatesForToken(head, listOf(head))
    }

    /** Previews word or full-sentence candidates while the current token is composed. */
    fun suggestionsForCurrentToken(token: String): List<TranslationCandidate> =
        token.takeIf(String::isNotBlank)?.let { candidatesForToken(it, listOf(it)) } ?: emptyList()

    private fun candidatesForToken(token: String, inputTokens: List<String>): List<TranslationCandidate> {
        val normalized = normalize(token)
        return dictionary.asSequence()
            .filter { it.pronunciation.size == 1 }
            .mapNotNull { entry ->
                val alias = normalize(entry.pronunciation.single())
                val rank = when {
                    alias == normalized -> 0
                    alias.startsWith(normalized) -> 1
                    entry.type == DictionaryType.WORD && editDistanceAtMostOne(alias, normalized) -> 2
                    else -> return@mapNotNull null
                }
                Triple(
                    rank,
                    if (entry.type == DictionaryType.SENTENCE) 0 else 1,
                    TranslationCandidate(entry.vietnamese, inputTokens)
                )
            }
            .sortedWith(compareBy<Triple<Int, Int, TranslationCandidate>> { it.first }.thenBy { it.second })
            .map { it.third }
            .toList()
    }

    /** Commits a still-current candidate and consumes its prefix only on success. */
    fun choose(candidate: TranslationCandidate, commit: (String) -> Boolean): Boolean {
        val count = candidate.inputTokens.size
        if (count == 0 || pending.take(count) != candidate.inputTokens) return false
        if (!commit(candidate.text)) return false
        repeat(count) { pending.removeAt(0) }
        return true
    }

    /** Drops all buffered pronunciation tokens at the end of an IME session. */
    fun clear() {
        pending.clear()
    }

    private fun normalize(value: String): String =
        java.text.Normalizer.normalize(value.trim(), java.text.Normalizer.Form.NFC)

    private fun editDistanceAtMostOne(left: String, right: String): Boolean {
        if (kotlin.math.abs(left.length - right.length) > 1) return false
        var leftIndex = 0
        var rightIndex = 0
        var differences = 0
        while (leftIndex < left.length && rightIndex < right.length) {
            if (left[leftIndex] == right[rightIndex]) {
                leftIndex++
                rightIndex++
            } else {
                if (++differences > 1) return false
                when {
                    left.length > right.length -> leftIndex++
                    right.length > left.length -> rightIndex++
                    else -> { leftIndex++; rightIndex++ }
                }
            }
        }
        return differences + (left.length - leftIndex) + (right.length - rightIndex) <= 1
    }

    private fun List<String>.startsWith(prefix: List<String>): Boolean =
        size >= prefix.size && take(prefix.size).map(::normalize) == prefix.map(::normalize)
}

/** Small local dictionary used by the IME preview and its candidate-ranking tests. */
internal val demoDictionary = listOf(
    DictionaryEntry(DictionaryType.WORD, listOf("씬짜오"), "Xin chào"),
    DictionaryEntry(DictionaryType.WORD, listOf("깜언"), "Cảm ơn"),
    DictionaryEntry(DictionaryType.SENTENCE, listOf("씬", "깜", "언"), "Xin cảm ơn"),
    DictionaryEntry(DictionaryType.WORD, listOf("반"), "bạn"),
    DictionaryEntry(DictionaryType.WORD, listOf("반다"), "bánh đa"),
    DictionaryEntry(DictionaryType.WORD, listOf("반미"), "bánh mì"),
    DictionaryEntry(DictionaryType.SENTENCE, listOf("반다쯥더"), "bạn đã giúp đỡ")
)
