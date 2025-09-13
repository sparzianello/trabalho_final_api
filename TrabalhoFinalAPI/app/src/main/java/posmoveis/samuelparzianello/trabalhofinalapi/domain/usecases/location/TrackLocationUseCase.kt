package posmoveis.samuelparzianello.trabalhofinalapi.domain.usecases.location

import android.location.Location
import posmoveis.samuelparzianello.trabalhofinalapi.domain.interfaces.location.ILocationRepository

class TrackLocationUseCase(
  private val locationRepository: ILocationRepository
) {
  fun start(onLocationUpdate: (Location) -> Unit) {
    locationRepository.startTracking(onLocationUpdate)
  }

  fun stop() {
    locationRepository.stopTracking()
  }
}