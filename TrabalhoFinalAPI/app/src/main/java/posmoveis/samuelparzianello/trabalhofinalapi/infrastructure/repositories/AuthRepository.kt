package posmoveis.samuelparzianello.trabalhofinalapi.infrastructure.repositories

import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.FirebaseException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import kotlinx.coroutines.tasks.await
import posmoveis.samuelparzianello.trabalhofinalapi.core.utils.mapper.FirebaseUserMapper
import posmoveis.samuelparzianello.trabalhofinalapi.core.utils.mapper.FirebaseUserMapper.toDomainNullableUser
import posmoveis.samuelparzianello.trabalhofinalapi.domain.entities.User
import posmoveis.samuelparzianello.trabalhofinalapi.domain.interfaces.IAuthRepository
import java.util.concurrent.TimeUnit
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine

class AuthRepository(private val firebaseAuth: FirebaseAuth) : IAuthRepository {

  override suspend fun loginWithEmail(email: String,password: String): Result<User> {
    return try {
      val authResult = firebaseAuth.signInWithEmailAndPassword(email, password).await()
      val firebaseUser = authResult.user
      if (firebaseUser != null) {
        Result.success(FirebaseUserMapper.toUser(firebaseUser))
      } else {
        Result.failure(Exception("Falha no login"))
      }
    } catch (e: Exception) {
      Result.failure(e)
    }
  }

  override suspend fun registerWithEmail(email: String,password: String): Result<User> {
    return try {
      val authResult = firebaseAuth.createUserWithEmailAndPassword(email, password).await()
      val firebaseUser = authResult.user
      if (firebaseUser != null) {
        Result.success(FirebaseUserMapper.toUser(firebaseUser))
      } else {
        Result.failure(Exception("Falha no registro"))
      }
    } catch (e: Exception) {
      Result.failure(e)
    }
  }

  override suspend fun signInWithPhone(phoneNumber: String, code: String, activity: AppCompatActivity): Result<User> {
    return suspendCoroutine { continuation ->
      try {
        val options = PhoneAuthOptions.newBuilder(firebaseAuth)
          .setPhoneNumber(phoneNumber)
          .setTimeout(30L, TimeUnit.SECONDS)
          .setActivity(activity)
          .setCallbacks(object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
            override fun onVerificationCompleted(credential: PhoneAuthCredential) {
              firebaseAuth.signInWithCredential(credential)
                .addOnSuccessListener { authResult ->
                  val firebaseUser = authResult.user
                  if (firebaseUser != null) {
                    continuation.resume(Result.success(FirebaseUserMapper.toUser(firebaseUser)))
                  } else {
                    continuation.resume(Result.failure(Exception("Usuário nulo após autenticação")))
                  }
                }
                .addOnFailureListener { e ->
                  continuation.resume(Result.failure(e))
                }
            }

            override fun onVerificationFailed(e: FirebaseException) {
              continuation.resume(Result.failure(e))
            }

            override fun onCodeSent(
              verificationId: String,
              token: PhoneAuthProvider.ForceResendingToken
            ) {
              try {
                val credential = PhoneAuthProvider.getCredential(verificationId, code)
                firebaseAuth.signInWithCredential(credential)
                  .addOnSuccessListener { authResult ->
                    val firebaseUser = authResult.user
                    if (firebaseUser != null) {
                      continuation.resume(Result.success(FirebaseUserMapper.toUser(firebaseUser)))
                    } else {
                      continuation.resume(Result.failure(Exception("Usuário nulo após autenticação")))
                    }
                  }
                  .addOnFailureListener { e ->
                    continuation.resume(Result.failure(e))
                  }
              } catch (e: Exception) {
                continuation.resume(Result.failure(e))
              }
            }
          })
          .build()

        PhoneAuthProvider.verifyPhoneNumber(options)

      } catch (e: Exception) {
        continuation.resume(Result.failure(e))
      }
    }
  }

  override fun getCurrentUser(): User? {
    return firebaseAuth.currentUser?.toDomainNullableUser()
  }

  override fun signOut() {
    firebaseAuth.signOut()
  }
}