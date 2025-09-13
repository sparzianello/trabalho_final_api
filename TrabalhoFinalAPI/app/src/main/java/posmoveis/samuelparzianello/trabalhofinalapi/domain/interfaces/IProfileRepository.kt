package posmoveis.samuelparzianello.trabalhofinalapi.domain.interfaces

interface IProfileRepository {
  suspend fun updateDisplayName(displayName: String): Result<Unit>
}