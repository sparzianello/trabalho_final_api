package posmoveis.samuelparzianello.trabalhofinalapi.presentation.login

import android.content.Intent
import android.content.res.ColorStateList
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch
import org.koin.androidx.viewmodel.ext.android.viewModel
import posmoveis.samuelparzianello.trabalhofinalapi.R
import posmoveis.samuelparzianello.trabalhofinalapi.core.utils.extensions.TextInputExtensions.onTextChanged
import posmoveis.samuelparzianello.trabalhofinalapi.databinding.ActivityAuthBinding
import posmoveis.samuelparzianello.trabalhofinalapi.databinding.BottomSheetPhoneBinding
import posmoveis.samuelparzianello.trabalhofinalapi.databinding.BottomSheetRegisterBinding
import posmoveis.samuelparzianello.trabalhofinalapi.presentation.main.MainActivity
import posmoveis.samuelparzianello.trabalhofinalapi.presentation.login.states.getErrorMessageOrNull
import posmoveis.samuelparzianello.trabalhofinalapi.presentation.login.states.getUserOrNull
import posmoveis.samuelparzianello.trabalhofinalapi.presentation.login.states.isError
import posmoveis.samuelparzianello.trabalhofinalapi.presentation.login.states.isLoading

class AuthActivity : AppCompatActivity() {

  //#region ViewBinding /ViewModel / Life Cycle
  private lateinit var binding: ActivityAuthBinding
  private val authViewModel: AuthViewModel by viewModel()

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)

    binding = ActivityAuthBinding.inflate(layoutInflater)
    setContentView(binding.root)

    authViewModel.resetLoginFormState()
    observeViewModelState()
    bindUserActions()
  }
  //#endregion

  //#region Observers do ViewModel
  private fun observeViewModelState() {
    observeLoginValidation()

    lifecycleScope.launch {
      repeatOnLifecycle(Lifecycle.State.STARTED) {
        authViewModel.authState.collect { state ->

          binding.progressBar.visibility = if (state.isLoading) View.VISIBLE else View.GONE
          binding.btnLogin.isEnabled = !state.isLoading

          if (state.isError) {
            state.getErrorMessageOrNull()?.let {
              Snackbar.make(binding.root, it, Snackbar.LENGTH_LONG).show()
            }
          }

          state.getUserOrNull()?.let { goToMainScreen() }
        }
      }
    }
  }

  private fun observeLoginValidation() {
    val errorColor = ColorStateList.valueOf(ContextCompat.getColor(this, R.color.error_red))

    lifecycleScope.launch {
      repeatOnLifecycle(Lifecycle.State.STARTED) {
        authViewModel.loginFormState.collect { state ->

          if (state.emailTouched) {
            binding.tilEmail.apply {
              if (state.emailError != null) {
                error = state.emailError
                helperText = null
                setErrorTextColor(errorColor)
              } else {
                error = null
              }
            }
          } else {
            binding.tilEmail.error = null
            binding.tilEmail.helperText = null
          }

          if (state.passwordTouched) {
            binding.tilPassword.apply {
              if (state.passwordError != null) {
                error = state.passwordError
                helperText = null
                setErrorTextColor(errorColor)
              } else {
                error = null
              }
            }
          } else {
            binding.tilPassword.error = null
            binding.tilPassword.helperText = null
          }

          binding.btnLogin.isEnabled = state.isFormValid
        }
      }
    }
  }
  //#endregion

  //#region Interações na Activity
  private fun bindUserActions() {
    bindLoginFormEvents()
    binding.btnPhone.setOnClickListener { launchPhoneLoginSheet() }
    binding.btnRegister.setOnClickListener { launchRegisterSheet() }
  }

  private fun bindLoginFormEvents() {
    binding.etEmail.onTextChanged {
      authViewModel.validateLoginEmail(it.trim())
    }

    binding.etPassword.onTextChanged {
      authViewModel.validateLoginPassword(it.trim())
    }

    binding.btnLogin.setOnClickListener {
      val email = binding.etEmail.text.toString().trim()
      val password = binding.etPassword.text.toString().trim()
      authViewModel.attemptLogin(email, password)
    }
  }
  //#endregion

  //#region BottomSheets
  private fun launchRegisterSheet() {
    binding.etEmail.text?.clear()
    binding.etEmail.clearFocus()
    binding.etPassword.text?.clear()
    binding.etPassword.clearFocus()

    authViewModel.resetLoginFormState()
    authViewModel.resetPhoneFormState()


    val errorColor = ColorStateList.valueOf(ContextCompat.getColor(this, R.color.error_red))
    val successColor = ColorStateList.valueOf(ContextCompat.getColor(this, R.color.success_green))

    val dialog = BottomSheetDialog(this)
    val registerBinding = BottomSheetRegisterBinding.inflate(layoutInflater)
    dialog.setContentView(registerBinding.root)

    registerBinding.etRegisterEmail.requestFocus()

    lifecycleScope.launch {
      repeatOnLifecycle(Lifecycle.State.STARTED) {
        authViewModel.registerFormState.collect { state ->

          if (state.emailTouched) {
            registerBinding.tilRegisterEmail.apply {
              if (state.emailError != null) {
                error = state.emailError
                helperText = null
                setErrorTextColor(errorColor)
              } else {
                error = null
                helperText = "E-mail válido"
                setHelperTextColor(successColor)
              }
            }
          } else {
            registerBinding.tilRegisterEmail.error = null
            registerBinding.tilRegisterEmail.helperText = null
          }

          if (state.passwordTouched) {
            registerBinding.tilRegisterPassword.apply {
              if (state.passwordError != null) {
                error = state.passwordError
                helperText = null
                setErrorTextColor(errorColor)
              } else {
                error = null
                helperText = "Senha válida"
                setHelperTextColor(successColor)
              }
            }
          } else {
            registerBinding.tilRegisterPassword.error = null
            registerBinding.tilRegisterPassword.helperText = null
          }

          if (state.confirmTouched) {
            registerBinding.tilRegisterConfirmPassword.apply {
              if (state.confirmPasswordError != null) {
                error = state.confirmPasswordError
                helperText = null
                setErrorTextColor(errorColor)
              } else {
                error = null
                helperText = "Confirmação válida"
                setHelperTextColor(successColor)
              }
            }
          } else {
            registerBinding.tilRegisterConfirmPassword.error = null
            registerBinding.tilRegisterConfirmPassword.helperText = null
          }

          registerBinding.btnRegisterConfirm.isEnabled = state.isFormValid
        }
      }
    }

    registerBinding.apply {
      etRegisterEmail.onTextChanged { email ->
        authViewModel.validateEmail(email.trim())
      }

      etRegisterPassword.onTextChanged { password ->
        val confirm = etRegisterConfirmPassword.text.toString().trim()
        authViewModel.validatePassword(password.trim(), confirm)
      }

      etRegisterConfirmPassword.onTextChanged { confirm ->
        val password = etRegisterPassword.text.toString().trim()
        authViewModel.validatePassword(password, confirm.trim())
      }
    }

    registerBinding.btnRegisterConfirm.setOnClickListener {
      val email = registerBinding.etRegisterEmail.text.toString().trim()
      val password = registerBinding.etRegisterPassword.text.toString().trim()
      authViewModel.registerWithEmail(email, password)
      dialog.dismiss()
    }

    dialog.setOnDismissListener {
      authViewModel.resetRegisterFormState()

      registerBinding.apply {
        etRegisterEmail.text?.clear()
        etRegisterPassword.text?.clear()
        etRegisterConfirmPassword.text?.clear()

        tilRegisterEmail.error = null
        tilRegisterPassword.error = null
        tilRegisterConfirmPassword.error = null
      }
    }

    dialog.show()
  }

  private fun launchPhoneLoginSheet() {
    binding.etEmail.text?.clear()
    binding.etEmail.clearFocus()
    binding.etPassword.text?.clear()
    binding.etPassword.clearFocus()

    authViewModel.resetLoginFormState()
    authViewModel.resetPhoneFormState()


    val errorColor = ColorStateList.valueOf(ContextCompat.getColor(this, R.color.error_red))
    val successColor = ColorStateList.valueOf(ContextCompat.getColor(this, R.color.success_green))

    val dialog = BottomSheetDialog(this)
    val phoneLoginBinding = BottomSheetPhoneBinding.inflate(layoutInflater)
    dialog.setContentView(phoneLoginBinding.root)

    phoneLoginBinding.etTestPhoneNumber.requestFocus()

    lifecycleScope.launch {
      repeatOnLifecycle(Lifecycle.State.STARTED) {
        authViewModel.phoneFormState.collect { state ->

          if (state.phoneTouched) {
            phoneLoginBinding.tilTestPhoneNumber.apply {
              if (state.phoneError != null) {
                error = state.phoneError
                helperText = null
                setErrorTextColor(errorColor)
              } else {
                error = null
                helperText = "Telefone válido"
                setHelperTextColor(successColor)
              }
            }
          } else {
            phoneLoginBinding.tilTestPhoneNumber.error = null
            phoneLoginBinding.tilTestPhoneNumber.helperText = null
          }

          val isPhoneValid = state.phoneError == null && state.phoneTouched
          val codeField = phoneLoginBinding.tilTestVerificationCode

          if (isPhoneValid && codeField.visibility != View.VISIBLE) {
            codeField.apply {
              alpha = 0f
              visibility = View.VISIBLE
              animate().alpha(1f).setDuration(200).start()
            }
          } else if (!isPhoneValid && codeField.isVisible) {
            codeField.animate()
              .alpha(0f)
              .setDuration(200)
              .withEndAction { codeField.visibility = View.GONE }
              .start()
          }

          if (state.codeTouched) {
            codeField.apply {
              if (state.codeError != null) {
                error = state.codeError
                helperText = null
                setErrorTextColor(errorColor)
              } else {
                error = null
                helperText = "Código válido"
                setHelperTextColor(successColor)
              }
            }
          } else {
            codeField.error = null
            codeField.helperText = null
          }

          phoneLoginBinding.btnAcessar.isEnabled = state.isFormValid
        }
      }
    }

    phoneLoginBinding.etTestPhoneNumber.onTextChanged {
      val phone = "+55${phoneLoginBinding.etTestPhoneNumber.unMasked}"
      authViewModel.validatePhone(phone)
    }

    phoneLoginBinding.etTestVerificationCode.onTextChanged {
      authViewModel.validateCode(it.trim())
    }

    phoneLoginBinding.btnAcessar.setOnClickListener {
      val phone = "+55${phoneLoginBinding.etTestPhoneNumber.unMasked}"
      val code = phoneLoginBinding.etTestVerificationCode.text.toString()
      authViewModel.signInWithPhone(phone, code, this)
      dialog.dismiss()
    }

    dialog.setOnDismissListener {
      authViewModel.resetPhoneFormState()
      phoneLoginBinding.apply {
        etTestPhoneNumber.text?.clear()
        etTestVerificationCode.text?.clear()
        tilTestPhoneNumber.error = null
        tilTestVerificationCode.error = null
        tilTestPhoneNumber.helperText = null
        tilTestVerificationCode.helperText = null
        tilTestVerificationCode.visibility = View.GONE
        tilTestVerificationCode.alpha = 1f
      }
    }

    dialog.show()
  }
  //#endregion

  //#region Navegação para MainActivity
  private fun goToMainScreen() {
    val intent = Intent(this, MainActivity::class.java)
    intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_NEW_TASK
    startActivity(intent)
    finish()
  }
  //#endregion
}