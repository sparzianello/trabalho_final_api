package posmoveis.samuelparzianello.trabalhofinalapi.infrastructure.repositories

import android.Manifest
import android.location.Location
import android.os.Handler
import android.os.Looper
import androidx.annotation.RequiresPermission
import com.google.android.gms.location.*
import kotlinx.coroutines.suspendCancellableCoroutine
import posmoveis.samuelparzianello.trabalhofinalapi.core.configs.LocationConfiguration
import posmoveis.samuelparzianello.trabalhofinalapi.domain.interfaces.location.ILocationRepository
import kotlin.coroutines.resume

class LocationRepository(
  private val fusedLocationClient: FusedLocationProviderClient,
  private val config: LocationConfiguration
) : ILocationRepository {

  private var locationCallback: LocationCallback? = null

  @RequiresPermission(anyOf = [
    Manifest.permission.ACCESS_FINE_LOCATION,
    Manifest.permission.ACCESS_COARSE_LOCATION]
  )
  override suspend fun getLastKnownLocation(): Location? =
    suspendCancellableCoroutine { cont ->
      fusedLocationClient.lastLocation
        .addOnSuccessListener { cont.resume(it) }
        .addOnFailureListener { cont.resume(null) }
    }

  @RequiresPermission(anyOf = [
    Manifest.permission.ACCESS_FINE_LOCATION,
    Manifest.permission.ACCESS_COARSE_LOCATION]
  )
  override suspend fun getFreshLocation(): Location? =
    suspendCancellableCoroutine { cont ->
      val request = LocationRequest.Builder(
        Priority.PRIORITY_HIGH_ACCURACY,
        config.highAccuracyIntervalMs
      ).apply {
        setMinUpdateIntervalMillis(config.minUpdateIntervalMs)
        setMinUpdateDistanceMeters(config.minDistanceMeters)
      }.build()

      val callback = object : LocationCallback() {
        override fun onLocationResult(result: LocationResult) {
          fusedLocationClient.removeLocationUpdates(this)
          cont.resume(result.lastLocation)
        }
      }

      fusedLocationClient.requestLocationUpdates(request, callback, Looper.getMainLooper())

      Handler(Looper.getMainLooper()).postDelayed({
        fusedLocationClient.removeLocationUpdates(callback)
        cont.resume(null)
      }, config.timeoutMs)
    }

  @RequiresPermission(anyOf = [
    Manifest.permission.ACCESS_FINE_LOCATION,
    Manifest.permission.ACCESS_COARSE_LOCATION]
  )
  override fun startTracking(onLocationUpdate: (Location) -> Unit) {
    val request = LocationRequest.Builder(
      Priority.PRIORITY_HIGH_ACCURACY,
      config.highAccuracyIntervalMs
    ).apply {
      setMinUpdateIntervalMillis(config.minUpdateIntervalMs)
      setMinUpdateDistanceMeters(config.minDistanceMeters)
    }.build()

    locationCallback = object : LocationCallback() {
      override fun onLocationResult(result: LocationResult) {
        result.lastLocation?.let { onLocationUpdate(it) }
      }
    }

    fusedLocationClient.requestLocationUpdates(
      request,
      locationCallback!!,
      Looper.getMainLooper()
    )
  }

  override fun stopTracking() {
    locationCallback?.let {
      fusedLocationClient.removeLocationUpdates(it)
      locationCallback = null
    }
  }
}
