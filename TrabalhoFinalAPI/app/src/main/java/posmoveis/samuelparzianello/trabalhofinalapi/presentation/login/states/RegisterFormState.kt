package posmoveis.samuelparzianello.trabalhofinalapi.presentation.login.states

data class RegisterFormState(
  val emailError: String? = null,
  val passwordError: String? = null,
  val confirmPasswordError: String? = null,
  val isFormValid: Boolean = false,
  val emailTouched: Boolean = false,
  val passwordTouched: Boolean = false,
  val confirmTouched: Boolean = false
)
