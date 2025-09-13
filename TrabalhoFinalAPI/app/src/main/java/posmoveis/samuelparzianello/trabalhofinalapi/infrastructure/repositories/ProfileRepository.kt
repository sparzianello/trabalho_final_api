package posmoveis.samuelparzianello.trabalhofinalapi.infrastructure.repositories

import com.google.firebase.Firebase
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.auth.auth
import kotlinx.coroutines.tasks.await
import posmoveis.samuelparzianello.trabalhofinalapi.domain.interfaces.IProfileRepository

class ProfileRepository : IProfileRepository {

  private val firebaseAuth = Firebase.auth

  override suspend fun updateDisplayName(displayName: String): Result<Unit> {
    return try {
      val user = firebaseAuth.currentUser
        ?: return Result.failure(Exception("Usuário não autenticado"))

      val profileUpdates = UserProfileChangeRequest.Builder()
        .setDisplayName(displayName)
        .build()

      user.updateProfile(profileUpdates).await()
      Result.success(Unit)
    } catch (e: Exception) {
      Result.failure(e)
    }
  }
}