package posmoveis.samuelparzianello.trabalhofinalapi.domain.interfaces.location

import android.location.Location

interface ILocationRepository {
  suspend fun getLastKnownLocation(): Location?
  suspend fun getFreshLocation(): Location?
  fun startTracking(onLocationUpdate: (Location) -> Unit)
  fun stopTracking()
}