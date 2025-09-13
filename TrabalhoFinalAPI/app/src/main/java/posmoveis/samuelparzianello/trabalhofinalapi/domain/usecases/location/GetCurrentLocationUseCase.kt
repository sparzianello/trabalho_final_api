package posmoveis.samuelparzianello.trabalhofinalapi.domain.usecases.location

import android.location.Location
import posmoveis.samuelparzianello.trabalhofinalapi.domain.interfaces.location.ILocationRepository

class GetCurrentLocationUseCase(
  private val locationRepository: ILocationRepository
) {
  suspend operator fun invoke(preferFresh: Boolean = false): Result<Location?> {
    return try {
      val location = if (preferFresh) {
        locationRepository.getFreshLocation()
      } else {
        locationRepository.getLastKnownLocation()
          ?: locationRepository.getFreshLocation()
      }
      Result.success(location)
    } catch (e: Exception) {
      Result.failure(e)
    }
  }
}