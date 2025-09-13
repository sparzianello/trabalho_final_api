package posmoveis.samuelparzianello.trabalhofinalapi.presentation.login.states

data class LoginFormState(
  val emailError: String? = null,
  val passwordError: String? = null,
  val emailTouched: Boolean = false,
  val passwordTouched: Boolean = false,
  val isFormValid: Boolean = false
)