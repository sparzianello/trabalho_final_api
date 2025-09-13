package posmoveis.samuelparzianello.trabalhofinalapi.domain.usecases.auth

import posmoveis.samuelparzianello.trabalhofinalapi.domain.interfaces.IAuthRepository

class SignOutUseCase(private val authRepository: IAuthRepository) {
  operator fun invoke() = authRepository.signOut()
}