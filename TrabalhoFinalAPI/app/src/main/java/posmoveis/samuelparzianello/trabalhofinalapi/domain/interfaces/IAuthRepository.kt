package posmoveis.samuelparzianello.trabalhofinalapi.domain.interfaces

import androidx.appcompat.app.AppCompatActivity
import posmoveis.samuelparzianello.trabalhofinalapi.domain.entities.User

interface IAuthRepository {
  suspend fun loginWithEmail(email: String, password: String): Result<User>
  suspend fun registerWithEmail(email: String, password: String): Result<User>
  suspend fun signInWithPhone(phoneNumber: String, code: String, activity: AppCompatActivity): Result<User>
  fun getCurrentUser(): User?
  fun signOut()
}