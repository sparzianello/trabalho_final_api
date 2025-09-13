package posmoveis.samuelparzianello.trabalhofinalapi.domain.interfaces.location

import android.location.Location
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest

interface ILocationProvider {
  fun requestSingleLocation(locationRequest: LocationRequest, callback: LocationCallback)
  fun requestContinuousLocation(locationRequest: LocationRequest, callback: LocationCallback)
  fun removeLocationUpdates(callback: LocationCallback)
  fun getLastKnownLocation(onSuccess: (Location?) -> Unit, onFailure: (Exception) -> Unit)
}