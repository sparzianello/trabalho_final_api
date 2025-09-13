package posmoveis.samuelparzianello.trabalhofinalapi.domain.usecases.profile

import posmoveis.samuelparzianello.trabalhofinalapi.domain.entities.User
import posmoveis.samuelparzianello.trabalhofinalapi.domain.interfaces.IAuthRepository

class GetProfileUseCase(private val authRepository: IAuthRepository) {
  operator fun invoke(): User? = authRepository.getCurrentUser()
}