package posmoveis.samuelparzianello.trabalhofinalapi.presentation.main.bottomsheets

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import posmoveis.samuelparzianello.trabalhofinalapi.databinding.BottomSheetEditProfileBinding

class EditProfileBottomSheet(
  private val currentDisplayName: String,
  private val onSave: (String) -> Unit
) : BottomSheetDialogFragment() {

  private var _binding: BottomSheetEditProfileBinding? = null
  private val binding get() = _binding!!

  override fun onCreateView(
    inflater: LayoutInflater, container: ViewGroup?,
    savedInstanceState: Bundle?
  ): View {
    _binding = BottomSheetEditProfileBinding.inflate(inflater, container, false)
    return binding.root
  }

  override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
    super.onViewCreated(view, savedInstanceState)

    binding.etName.setText(currentDisplayName)

    binding.btnSaveProfile.setOnClickListener {
      save(binding.etName.text.toString())
    }
  }

  override fun onDestroyView() {
    super.onDestroyView()
    _binding = null
  }

  private fun save(name: String) {
    if(name.isBlank()) {
      binding.etName.requestFocus()
      binding.etName.error = "Informe um nome válido."
    }
    onSave(name.trim())
    dismiss()
  }
}
