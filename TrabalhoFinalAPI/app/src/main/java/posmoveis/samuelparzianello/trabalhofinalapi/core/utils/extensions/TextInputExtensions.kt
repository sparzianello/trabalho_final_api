package posmoveis.samuelparzianello.trabalhofinalapi.core.utils.extensions

import android.text.Editable
import android.text.TextWatcher
import com.google.android.material.textfield.TextInputEditText

object TextInputExtensions {
  fun TextInputEditText.onTextChanged(callback: (String) -> Unit) {
    addTextChangedListener(object : TextWatcher {
      override fun afterTextChanged(s: Editable?) {
        callback(s?.toString() ?: "")
      }

      override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
      override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
    })
  }
}