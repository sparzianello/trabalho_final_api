package posmoveis.samuelparzianello.trabalhofinalapi.domain.usecases.auth

import androidx.appcompat.app.AppCompatActivity
import posmoveis.samuelparzianello.trabalhofinalapi.domain.entities.User
import posmoveis.samuelparzianello.trabalhofinalapi.domain.interfaces.IAuthRepository

class SignInWithPhoneUseCase(private val authRepository: IAuthRepository) {
  suspend operator fun invoke(
    phoneNumber: String,
    code: String,
    activity: AppCompatActivity): Result<User> = authRepository.signInWithPhone(phoneNumber, code, activity)
}