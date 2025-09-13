package posmoveis.samuelparzianello.trabalhofinalapi.infrastructure

import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import android.os.Looper
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationServices
import posmoveis.samuelparzianello.trabalhofinalapi.domain.interfaces.location.ILocationProvider

@SuppressLint("MissingPermission")
class FusedLocationProvider(private val context: Context) : ILocationProvider {

  private val fusedLocationClient: FusedLocationProviderClient by lazy {
    LocationServices.getFusedLocationProviderClient(context)
  }

  override fun requestSingleLocation(locationRequest: LocationRequest, callback: LocationCallback) {
    fusedLocationClient.requestLocationUpdates(locationRequest, callback, Looper.getMainLooper())
  }

  override fun requestContinuousLocation(locationRequest: LocationRequest, callback: LocationCallback) {
    fusedLocationClient.requestLocationUpdates(locationRequest, callback, Looper.getMainLooper())
  }

  override fun removeLocationUpdates(callback: LocationCallback) {
    fusedLocationClient.removeLocationUpdates(callback)
  }

  override fun getLastKnownLocation(onSuccess: (Location?) -> Unit, onFailure: (Exception) -> Unit) {
    fusedLocationClient.lastLocation
      .addOnSuccessListener(onSuccess)
      .addOnFailureListener(onFailure)
  }
}