package posmoveis.samuelparzianello.trabalhofinalapi.presentation.login.states

data class PhoneFormState(
  val phoneError: String? = null,
  val codeError: String? = null,
  val phoneTouched: Boolean = false,
  val codeTouched: Boolean = false,
  val isFormValid: Boolean = false
)