package posmoveis.samuelparzianello.trabalhofinalapi.presentation.login

import android.util.Patterns
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import posmoveis.samuelparzianello.trabalhofinalapi.domain.usecases.auth.GetCurrentUserUseCase
import posmoveis.samuelparzianello.trabalhofinalapi.domain.usecases.auth.LoginWithEmailUseCase
import posmoveis.samuelparzianello.trabalhofinalapi.domain.usecases.auth.RegisterWithEmailUseCase
import posmoveis.samuelparzianello.trabalhofinalapi.domain.usecases.auth.SignInWithPhoneUseCase
import posmoveis.samuelparzianello.trabalhofinalapi.domain.usecases.auth.SignOutUseCase
import posmoveis.samuelparzianello.trabalhofinalapi.presentation.login.states.AuthState
import posmoveis.samuelparzianello.trabalhofinalapi.presentation.login.states.LoginFormState
import posmoveis.samuelparzianello.trabalhofinalapi.presentation.login.states.PhoneFormState
import posmoveis.samuelparzianello.trabalhofinalapi.presentation.login.states.RegisterFormState

class AuthViewModel(
  private val loginWithEmailUseCase: LoginWithEmailUseCase,
  private val registerWithEmailUseCase: RegisterWithEmailUseCase,
  getCurrentUserUseCase: GetCurrentUserUseCase,
  private val signOutUseCase: SignOutUseCase,
  private val signInWithPhoneUseCase: SignInWithPhoneUseCase
) : ViewModel() {

  //#region Auth State e init
  private val _authState = MutableStateFlow<AuthState>(AuthState.Unauthenticated)
  val authState: StateFlow<AuthState> = _authState

  init {
    val user = getCurrentUserUseCase()
    _authState.value = user?.let { AuthState.Authenticated(it) } ?: AuthState.Unauthenticated
  }
  //#endregion

  //#region Ações: Login, Cadastro, Login com Telefone, Logout
  fun loginWithEmail(email: String, password: String) {
    _authState.value = AuthState.Loading

    viewModelScope.launch {
      val result = loginWithEmailUseCase(email, password)
      _authState.value = result.fold(
        onSuccess = { AuthState.Authenticated(it) },
        onFailure = { AuthState.Error(it.message ?: "Erro desconhecido") }
      )
    }
  }

  fun registerWithEmail(email: String, password: String) {
    _authState.value = AuthState.Loading

    viewModelScope.launch {
      val result = registerWithEmailUseCase(email, password)
      _authState.value = result.fold(
        onSuccess = { AuthState.Authenticated(it) },
        onFailure = { AuthState.Error(it.message ?: "Erro desconhecido") }
      )
    }
  }

  fun signInWithPhone(phoneNumber: String, code: String, activity: AppCompatActivity) {
    _authState.value = AuthState.Loading

    viewModelScope.launch {
      val result = signInWithPhoneUseCase(phoneNumber, code, activity)
      _authState.value = result.fold(
        onSuccess = { AuthState.Authenticated(it) },
        onFailure = { AuthState.Error(it.message ?: "Erro desconhecido") }
      )
    }
  }

  fun signOut() {
    signOutUseCase()
    _authState.value = AuthState.Unauthenticated
  }
  //#endregion

  //#region Form State do Cadastro (com E-Mail e senha)
  private val _registerFormState = MutableStateFlow(RegisterFormState())
  val registerFormState: StateFlow<RegisterFormState> = _registerFormState

  fun validateEmail(email: String) {
    val emailError = when {
      email.isEmpty() -> "E-mail é obrigatório"
      !Patterns.EMAIL_ADDRESS.matcher(email).matches() -> "Formato inválido"
      else -> null
    }

    _registerFormState.value = _registerFormState.value.copy(
      emailError = emailError,
      isFormValid = isFormValid(
        emailError,
        registerFormState.value.passwordError,
        registerFormState.value.confirmPasswordError
      ),
      emailTouched = true
    )
  }

  fun validatePassword(password: String, confirmPassword: String) {
    val passwordError = when {
      password.isEmpty() -> "Senha é obrigatória"
      password.length < 6 -> "Mínimo de 6 caracteres"
      else -> null
    }

    val confirmPasswordError = when {
      confirmPassword.isEmpty() -> "Confirme sua senha"
      confirmPassword != password -> "Senhas não conferem"
      else -> null
    }

    _registerFormState.value = _registerFormState.value.copy(
      passwordError = passwordError,
      confirmPasswordError = confirmPasswordError,
      isFormValid = isFormValid(
        registerFormState.value.emailError,
        passwordError,
        confirmPasswordError),
      passwordTouched = true,
      confirmTouched = true
    )
  }

  private fun isFormValid(emailError: String?, passwordError: String?, confirmPasswordError: String?): Boolean {
    return emailError == null && passwordError == null && confirmPasswordError == null
  }

  fun resetRegisterFormState() {
    _registerFormState.value = RegisterFormState()
  }
  //#endregion

  //#region Form State do Login (com telefone)
  private val _phoneFormState = MutableStateFlow(PhoneFormState())
  val phoneFormState: StateFlow<PhoneFormState> = _phoneFormState

  fun validatePhone(phone: String) {
    val isValid = phone == "+5511912345678"
    val phoneError = if (!isValid) "Telefone inválido" else null
    val current = _phoneFormState.value

    _phoneFormState.value = current.copy(
      phoneError = phoneError,
      phoneTouched = true,
      isFormValid = isValid && current.codeError == null
    )
  }


  fun validateCode(code: String) {
    val codeError = if (code != "123456") "Código inválido" else null
    val current = _phoneFormState.value

    _phoneFormState.value = current.copy(
      codeError = codeError,
      codeTouched = true,
      isFormValid = current.phoneError == null && codeError == null
    )
  }

  fun resetPhoneFormState() {
    _phoneFormState.value = PhoneFormState()
  }
  //#endregion

  //#region Form State do Login (com E-Mail e senha)
  private val _loginFormState = MutableStateFlow(LoginFormState())
  val loginFormState: StateFlow<LoginFormState> = _loginFormState

  fun validateLoginEmail(email: String) {
    val emailError = when {
      email.isEmpty() -> "E-mail é obrigatório"
      !Patterns.EMAIL_ADDRESS.matcher(email).matches() -> "Formato inválido"
      else -> null
    }

    val current = _loginFormState.value
    _loginFormState.value = current.copy(
      emailError = emailError,
      emailTouched = true,
      isFormValid = emailError == null && current.passwordError == null
    )
  }

  fun validateLoginPassword(password: String) {
    val passwordError = when {
      password.isEmpty() -> "Senha é obrigatória"
      password.length < 6 -> "Mínimo de 6 caracteres"
      else -> null
    }

    val current = _loginFormState.value
    _loginFormState.value = current.copy(
      passwordError = passwordError,
      passwordTouched = true,
      isFormValid = current.emailError == null && passwordError == null
    )
  }

  fun attemptLogin(email: String, password: String) {
    validateLoginEmail(email)
    validateLoginPassword(password)

    val current = _loginFormState.value
    if (current.emailError == null && current.passwordError == null) {
      loginWithEmail(email, password)
    }
  }

  fun resetLoginFormState() {
    _loginFormState.value = LoginFormState()
  }
  //#endregion
}