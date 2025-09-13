package posmoveis.samuelparzianello.trabalhofinalapi.presentation.main.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import posmoveis.samuelparzianello.trabalhofinalapi.domain.entities.User
import posmoveis.samuelparzianello.trabalhofinalapi.domain.usecases.profile.GetProfileUseCase
import posmoveis.samuelparzianello.trabalhofinalapi.domain.usecases.profile.UpdateProfileUseCase

class ProfileViewModel(
  private val updateProfileUseCase: UpdateProfileUseCase,
  getProfileUseCase: GetProfileUseCase
) : ViewModel() {

  //#region State
  private val _currentUser = MutableStateFlow(getProfileUseCase())
  val currentUser: StateFlow<User?> = _currentUser
  //#endregion

  //#region Profile Update
  fun updateDisplayName(
    displayName: String,
    onError: (String) -> Unit
  ) {
    viewModelScope.launch {
      val result = updateProfileUseCase(displayName)
      if (result.isSuccess) {
        val updatedUser = _currentUser.value?.copy(displayName = displayName)
        _currentUser.value = updatedUser
      } else {
        onError(result.exceptionOrNull()?.message ?: "Erro ao atualizar perfil")
      }
    }
  }
  //#endregion
}