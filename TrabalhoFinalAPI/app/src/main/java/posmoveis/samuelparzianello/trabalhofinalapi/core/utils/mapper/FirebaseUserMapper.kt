package posmoveis.samuelparzianello.trabalhofinalapi.core.utils.mapper

import com.google.firebase.auth.FirebaseUser
import posmoveis.samuelparzianello.trabalhofinalapi.domain.entities.User

object FirebaseUserMapper {
  fun toUser(firebaseUser: FirebaseUser): User {
    return User(
      uid = firebaseUser.uid,
      email = firebaseUser.email,
      displayName = firebaseUser.displayName
    )
  }

  fun toNullableUser(firebaseUser: FirebaseUser?): User? {
    return firebaseUser?.let { toUser(it) }
  }

  fun FirebaseUser?.toDomainNullableUser(): User? {
    return toNullableUser(this)
  }
}