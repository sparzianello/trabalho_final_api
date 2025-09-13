package posmoveis.samuelparzianello.trabalhofinalapi.domain.usecases.auth

import posmoveis.samuelparzianello.trabalhofinalapi.domain.entities.User
import posmoveis.samuelparzianello.trabalhofinalapi.domain.interfaces.IAuthRepository

class GetCurrentUserUseCase(private val authRepository: IAuthRepository) {
  operator fun invoke(): User? = authRepository.getCurrentUser()
}