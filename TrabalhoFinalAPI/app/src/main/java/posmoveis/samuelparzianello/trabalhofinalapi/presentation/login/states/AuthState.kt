package posmoveis.samuelparzianello.trabalhofinalapi.presentation.login.states

import posmoveis.samuelparzianello.trabalhofinalapi.domain.entities.User

sealed class AuthState {
  object Loading : AuthState()
  data class Authenticated(val user: User) : AuthState()
  object Unauthenticated : AuthState()
  data class Error(val message: String) : AuthState()
}

val AuthState.isLoading: Boolean
  get() = this is AuthState.Loading

val AuthState.isError: Boolean
  get() = this is AuthState.Error

fun AuthState.getUserOrNull(): User? = when (this) {
  is AuthState.Authenticated -> user
  else -> null
}

fun AuthState.getErrorMessageOrNull(): String? = when (this) {
  is AuthState.Error -> message
  else -> null
}