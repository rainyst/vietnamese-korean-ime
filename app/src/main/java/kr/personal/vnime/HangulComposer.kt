package kr.personal.vnime

/** Builds Hangul text from two-beolsik key presses without sending it to an editor. */
class HangulComposer {
    private val keys = mutableListOf<Char>()

    val text: String
        get() = compose(keys)

    /** Adds one Latin key from the standard two-beolsik layout. */
    fun appendKey(key: Char) {
        if (keyToJamo.containsKey(key)) keys += key
    }

    /** Removes the most recent physical key press. */
    fun backspace() {
        if (keys.isNotEmpty()) keys.removeAt(keys.lastIndex)
    }

    /** Clears the current uncommitted syllable sequence. */
    fun clear() {
        keys.clear()
    }

    private fun compose(input: List<Char>): String {
        val parts = mutableListOf<Part>()
        input.mapNotNull { keyToJamo[it] }.forEach { jamo ->
            if (jamo in vowels) appendVowel(parts, jamo) else appendConsonant(parts, jamo)
        }
        return parts.joinToString("") { part ->
            val initial = part.initial ?: return@joinToString ""
            val vowel = part.vowel ?: return@joinToString initial
            val initialIndex = initials.indexOf(initial)
            val vowelIndex = vowels.indexOf(vowel)
            val finalIndex = finals.indexOf(part.final ?: "")
            if (initialIndex < 0 || vowelIndex < 0 || finalIndex < 0) ""
            else (0xAC00 + (initialIndex * 21 + vowelIndex) * 28 + finalIndex).toChar().toString()
        }
    }

    private fun appendVowel(parts: MutableList<Part>, vowel: String) {
        val last = parts.lastOrNull()
        when {
            last == null -> parts += Part("ㅇ", vowel)
            last.vowel == null && last.initial != null -> last.vowel = vowel
            last.vowel != null && last.final == null -> {
                last.vowel = combineVowels[last.vowel to vowel] ?: run {
                    parts += Part("ㅇ", vowel)
                    return
                }
            }
            last.vowel != null -> {
                val oldFinal = last.final!!
                val split = splitFinals[oldFinal]
                last.final = split?.first
                parts += Part(split?.second ?: oldFinal, vowel)
            }
            else -> parts += Part("ㅇ", vowel)
        }
    }

    private fun appendConsonant(parts: MutableList<Part>, consonant: String) {
        val last = parts.lastOrNull()
        when {
            last?.vowel != null && last.final.isNullOrEmpty() && consonant in finalIndices ->
                last.final = consonant
            last?.vowel != null && last.final != null -> {
                last.final = combineFinals[last.final!! to consonant] ?: run {
                    parts += Part(consonant)
                    return
                }
            }
            else -> parts += Part(consonant)
        }
    }

    private data class Part(var initial: String? = null, var vowel: String? = null, var final: String? = null)

    private companion object {
        val initials = listOf("ㄱ", "ㄲ", "ㄴ", "ㄷ", "ㄸ", "ㄹ", "ㅁ", "ㅂ", "ㅃ", "ㅅ", "ㅆ", "ㅇ", "ㅈ", "ㅉ", "ㅊ", "ㅋ", "ㅌ", "ㅍ", "ㅎ")
        val vowels = listOf("ㅏ", "ㅐ", "ㅑ", "ㅒ", "ㅓ", "ㅔ", "ㅕ", "ㅖ", "ㅗ", "ㅘ", "ㅙ", "ㅚ", "ㅛ", "ㅜ", "ㅝ", "ㅞ", "ㅟ", "ㅠ", "ㅡ", "ㅢ", "ㅣ")
        val finals = listOf("", "ㄱ", "ㄲ", "ㄳ", "ㄴ", "ㄵ", "ㄶ", "ㄷ", "ㄹ", "ㄺ", "ㄻ", "ㄼ", "ㄽ", "ㄾ", "ㄿ", "ㅀ", "ㅁ", "ㅂ", "ㅄ", "ㅅ", "ㅆ", "ㅇ", "ㅈ", "ㅊ", "ㅋ", "ㅌ", "ㅍ", "ㅎ")
        val finalIndices = finals.drop(1).toSet()
        val keyToJamo = mapOf(
            'r' to "ㄱ", 'R' to "ㄲ", 's' to "ㄴ", 'e' to "ㄷ", 'E' to "ㄸ", 'f' to "ㄹ",
            'a' to "ㅁ", 'q' to "ㅂ", 'Q' to "ㅃ", 't' to "ㅅ", 'T' to "ㅆ", 'd' to "ㅇ",
            'w' to "ㅈ", 'W' to "ㅉ", 'c' to "ㅊ", 'z' to "ㅋ", 'x' to "ㅌ", 'v' to "ㅍ", 'g' to "ㅎ",
            'k' to "ㅏ", 'o' to "ㅐ", 'i' to "ㅑ", 'O' to "ㅒ", 'j' to "ㅓ", 'p' to "ㅔ",
            'u' to "ㅕ", 'P' to "ㅖ", 'h' to "ㅗ", 'y' to "ㅛ", 'n' to "ㅜ", 'b' to "ㅠ", 'm' to "ㅡ", 'l' to "ㅣ"
        )
        val combineVowels = mapOf(
            ("ㅗ" to "ㅏ") to "ㅘ", ("ㅗ" to "ㅐ") to "ㅙ", ("ㅗ" to "ㅣ") to "ㅚ",
            ("ㅜ" to "ㅓ") to "ㅝ", ("ㅜ" to "ㅔ") to "ㅞ", ("ㅜ" to "ㅣ") to "ㅟ", ("ㅡ" to "ㅣ") to "ㅢ"
        )
        val combineFinals = mapOf(
            ("ㄱ" to "ㅅ") to "ㄳ", ("ㄴ" to "ㅈ") to "ㄵ", ("ㄴ" to "ㅎ") to "ㄶ",
            ("ㄹ" to "ㄱ") to "ㄺ", ("ㄹ" to "ㅁ") to "ㄻ", ("ㄹ" to "ㅂ") to "ㄼ", ("ㄹ" to "ㅅ") to "ㄽ",
            ("ㄹ" to "ㅌ") to "ㄾ", ("ㄹ" to "ㅍ") to "ㄿ", ("ㄹ" to "ㅎ") to "ㅀ", ("ㅂ" to "ㅅ") to "ㅄ"
        )
        val splitFinals = combineFinals.entries.associate { (pair, combined) -> combined to pair }
    }
}
