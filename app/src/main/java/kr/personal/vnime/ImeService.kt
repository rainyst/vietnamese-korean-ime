package kr.personal.vnime

import android.inputmethodservice.InputMethodService
import android.text.InputType
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

/** A local-only Hangul keyboard that commits Vietnamese only after selection. */
class ImeService : InputMethodService() {
    private val composer = HangulComposer()
    private val pending = PendingTokenQueue(demoDictionary)
    private var shifted = false
    private var sensitiveField = false
    private var committedOutput = false
    private lateinit var preview: TextView
    private lateinit var queueView: TextView
    private lateinit var candidatesView: LinearLayout
    private lateinit var keyboardView: LinearLayout

    override fun onCreateInputView(): View {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(6, 4, 6, 4)
        }
        preview = TextView(this).apply { textSize = 20f }
        queueView = TextView(this).apply { textSize = 14f }
        candidatesView = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        keyboardView = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        root.addView(preview)
        root.addView(queueView)
        root.addView(candidatesView)
        root.addView(keyboardView)
        buildKeyboard()
        updateScreen()
        return root
    }

    override fun onStartInput(attribute: EditorInfo, restarting: Boolean) {
        super.onStartInput(attribute, restarting)
        if (!restarting) resetSession()
        sensitiveField = isSensitive(attribute.inputType)
        updateScreenIfReady()
    }

    override fun onStartInputView(info: EditorInfo, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        sensitiveField = isSensitive(info.inputType)
        updateScreenIfReady()
    }

    override fun onFinishInputView(finishingInput: Boolean) {
        super.onFinishInputView(finishingInput)
        resetSession()
    }

    override fun onFinishInput() {
        super.onFinishInput()
        resetSession()
    }

    private fun buildKeyboard() {
        listOf("qwertyuiop", "asdfghjkl").forEach { row ->
            val layout = newKeyRow()
            row.forEach { key -> layout.addView(keyButton(key)) }
            keyboardView.addView(layout)
        }
        val bottom = newKeyRow()
        bottom.addView(Button(this).apply {
            text = "⇧"
            setOnClickListener {
                shifted = !shifted
                updateKeyLabels()
            }
        }, keyParams(1.3f))
        "zxcvbnm".forEach { key -> bottom.addView(keyButton(key)) }
        bottom.addView(Button(this).apply {
            text = "⌫"
            setOnClickListener {
                composer.backspace()
                updateScreen()
            }
        }, keyParams(1.3f))
        keyboardView.addView(bottom)
        val controls = newKeyRow()
        controls.addView(Button(this).apply {
            text = "공백"
            setOnClickListener { completeToken() }
        }, keyParams(1f))
        keyboardView.addView(controls)
    }

    private fun newKeyRow() = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
    }

    private fun keyButton(key: Char) = Button(this).apply {
        tag = key
        text = keyLabel(key)
        setAllCaps(false)
        minWidth = 0
        minHeight = 0
        setOnClickListener {
            composer.appendKey(if (shifted) key.uppercaseChar() else key)
            shifted = false
            updateKeyLabels()
            updateScreen()
        }
        layoutParams = keyParams(1f)
    }

    private fun keyParams(weight: Float) = LinearLayout.LayoutParams(0, dp(42), weight)

    private fun keyLabel(key: Char): String = jamoLabels[key.uppercaseIf(shifted)] ?: key.toString()

    private fun updateKeyLabels() {
        keyboardView.children().forEach { row ->
            if (row is LinearLayout) row.children().forEach { child ->
                if (child is Button && child.tag is Char) child.text = keyLabel(child.tag as Char)
            }
        }
    }

    private fun completeToken() {
        composer.text.takeIf(String::isNotBlank)?.let(pending::enqueue)
        composer.clear()
        shifted = false
        updateKeyLabels()
        updateScreen()
    }

    private fun updateScreen() {
        preview.text = composer.text
        queueView.text = pending.tokens.joinToString("  ", prefix = "대기: ")
        candidatesView.removeAllViews()
        val composing = composer.text
        val candidates = when {
            sensitiveField -> emptyList()
            pending.tokens.isEmpty() && composing.isNotBlank() -> pending.suggestionsForCurrentToken(composing)
            else -> pending.candidates()
        }
        if (candidates.isEmpty()) {
            candidatesView.addView(TextView(this).apply { text = "추천 후보 없음" })
        } else {
            candidates.forEach { candidate ->
                candidatesView.addView(Button(this).apply {
                    text = candidate.text
                    setAllCaps(false)
                    isEnabled = composing.isBlank()
                    setOnClickListener { chooseCandidate(candidate) }
                })
            }
        }
    }

    private fun chooseCandidate(candidate: TranslationCandidate) {
        val connection = currentInputConnection ?: return
        val separator = if (committedOutput) " " else ""
        if (pending.choose(candidate) { text -> connection.commitText(separator + text, 1) }) {
            committedOutput = true
            updateScreen()
        }
    }

    private fun resetSession() {
        composer.clear()
        pending.clear()
        shifted = false
        committedOutput = false
        updateScreenIfReady()
    }

    private fun updateScreenIfReady() {
        if (::preview.isInitialized) updateScreen()
    }

    private fun isSensitive(inputType: Int): Boolean {
        val inputClass = inputType and InputType.TYPE_MASK_CLASS
        val variation = inputType and InputType.TYPE_MASK_VARIATION
        return (inputClass == InputType.TYPE_CLASS_TEXT && variation in setOf(
            InputType.TYPE_TEXT_VARIATION_PASSWORD,
            InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD,
            InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD
        )) || (inputClass == InputType.TYPE_CLASS_NUMBER &&
            variation == InputType.TYPE_NUMBER_VARIATION_PASSWORD)
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    private fun Char.uppercaseIf(uppercase: Boolean): Char = if (uppercase) uppercaseChar() else this

    private fun LinearLayout.children(): List<View> = (0 until childCount).map(::getChildAt)

    private companion object {
        val jamoLabels = mapOf(
            'q' to "ㅂ", 'Q' to "ㅃ", 'w' to "ㅈ", 'W' to "ㅉ", 'e' to "ㄷ", 'E' to "ㄸ",
            'r' to "ㄱ", 'R' to "ㄲ", 't' to "ㅅ", 'T' to "ㅆ", 'y' to "ㅛ", 'u' to "ㅕ",
            'i' to "ㅑ", 'o' to "ㅐ", 'O' to "ㅒ", 'p' to "ㅔ", 'P' to "ㅖ", 'a' to "ㅁ",
            's' to "ㄴ", 'd' to "ㅇ", 'f' to "ㄹ", 'g' to "ㅎ", 'h' to "ㅗ", 'j' to "ㅓ",
            'k' to "ㅏ", 'l' to "ㅣ", 'z' to "ㅋ", 'x' to "ㅌ", 'c' to "ㅊ", 'v' to "ㅍ",
            'b' to "ㅠ", 'n' to "ㅜ", 'm' to "ㅡ"
        )
    }
}
