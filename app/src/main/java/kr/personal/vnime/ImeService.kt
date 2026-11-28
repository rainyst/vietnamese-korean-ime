package kr.personal.vnime

import android.inputmethodservice.InputMethodService
import android.view.View
import android.widget.TextView

/**
 * First verified slice: an installable IME service placeholder.
 *
 * Later slices add 2-beolsik composition, the memory-only pending queue,
 * local dictionary candidates, and explicit commit actions. This class
 * only proves the project builds, installs, and is selectable as an IME.
 */
class ImeService : InputMethodService() {
    override fun onCreateInputView(): View {
        return TextView(this).apply { text = "VN-KR IME (slice 1)" }
    }
}
