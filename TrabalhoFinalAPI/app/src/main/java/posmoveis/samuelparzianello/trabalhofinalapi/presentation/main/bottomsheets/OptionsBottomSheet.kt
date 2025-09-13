package posmoveis.samuelparzianello.trabalhofinalapi.presentation.main.bottomsheets

import android.app.Activity
import com.google.android.material.bottomsheet.BottomSheetDialog
import posmoveis.samuelparzianello.trabalhofinalapi.databinding.BottomSheetOptionsBinding

class OptionsBottomSheet(
  private val activity: Activity,
  private val onEditProfile: () -> Unit,
  private val onLogout: () -> Unit
) {
  fun show() {
    val dialog = BottomSheetDialog(activity)
    val binding = BottomSheetOptionsBinding.inflate(activity.layoutInflater)
    dialog.setContentView(binding.root)

    binding.btnEditProfile.setOnClickListener {
      dialog.dismiss()
      onEditProfile()
    }

    binding.btnLogout.setOnClickListener {
      dialog.dismiss()
      onLogout()
    }

    dialog.show()
  }
}