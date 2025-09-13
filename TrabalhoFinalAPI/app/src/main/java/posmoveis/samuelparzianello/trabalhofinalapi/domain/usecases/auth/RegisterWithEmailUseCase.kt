package posmoveis.samuelparzianello.trabalhofinalapi.domain.usecases.auth

import posmoveis.samuelparzianello.trabalhofinalapi.domain.entities.User
import posmoveis.samuelparzianello.trabalhofinalapi.domain.interfaces.IAuthRepository

class RegisterWithEmailUseCase(private val authRepository: IAuthRepository) {
  suspend operator fun invoke(
    email: String,
    password: String): Result<User> = authRepository.registerWithEmail(email, password)
}