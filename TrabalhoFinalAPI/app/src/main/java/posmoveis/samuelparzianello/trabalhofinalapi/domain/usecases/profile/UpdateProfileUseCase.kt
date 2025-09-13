package posmoveis.samuelparzianello.trabalhofinalapi.domain.usecases.profile

import posmoveis.samuelparzianello.trabalhofinalapi.domain.interfaces.IProfileRepository

class UpdateProfileUseCase (private val profileRepository: IProfileRepository) {
  suspend operator fun invoke(displayName: String): Result<Unit> = profileRepository.updateDisplayName(displayName)
}