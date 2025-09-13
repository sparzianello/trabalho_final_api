package posmoveis.samuelparzianello.trabalhofinalapi.presentation.main.services

import android.app.Activity
import android.content.Intent
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import posmoveis.samuelparzianello.trabalhofinalapi.databinding.ActivityMainBinding
import posmoveis.samuelparzianello.trabalhofinalapi.domain.entities.User
import posmoveis.samuelparzianello.trabalhofinalapi.presentation.login.AuthActivity
import posmoveis.samuelparzianello.trabalhofinalapi.presentation.login.AuthViewModel
import posmoveis.samuelparzianello.trabalhofinalapi.presentation.main.bottomsheets.EditProfileBottomSheet
import posmoveis.samuelparzianello.trabalhofinalapi.presentation.main.viewmodels.ProfileViewModel

class ProfileService(
  private val activity: Activity,
  private val binding: ActivityMainBinding,
  private val profileViewModel: ProfileViewModel,
  private val authViewModel: AuthViewModel
) {

  fun updateUserHeader(user: User?) {
    val displayName = user?.displayName ?: user?.email ?: "Usuário"
    binding.customToolbar.tvUserName.text = displayName
  }

  fun showEditProfileBottomSheet() {
    val currentName = profileViewModel.currentUser.value?.displayName ?: ""
    val bottomSheet = EditProfileBottomSheet(currentName) { updatedName ->
      profileViewModel.updateDisplayName(updatedName) { errorMessage ->
        Toast.makeText(activity, errorMessage, Toast.LENGTH_LONG).show()
      }
    }
    bottomSheet.show((activity as AppCompatActivity).supportFragmentManager, "EditProfileBottomSheet")
  }

  fun showLogoutConfirmation() {
    MaterialAlertDialogBuilder(activity)
      .setTitle("Sair da conta")
      .setMessage("Tem certeza que deseja sair?")
      .setPositiveButton("Sair") { dialog, _ ->
        authViewModel.signOut()
        val intent = Intent(activity, AuthActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        activity.startActivity(intent)
        activity.finish()
        dialog.dismiss()
      }
      .setNegativeButton("Cancelar") { dialog, _ ->
        dialog.dismiss()
      }
      .show()
  }
}