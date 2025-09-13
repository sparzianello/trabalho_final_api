package posmoveis.samuelparzianello.trabalhofinalapi.presentation.main.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import posmoveis.samuelparzianello.trabalhofinalapi.domain.interfaces.IPermissionRepository
import posmoveis.samuelparzianello.trabalhofinalapi.domain.usecases.location.GetCurrentLocationUseCase
import posmoveis.samuelparzianello.trabalhofinalapi.domain.usecases.location.TrackLocationUseCase
import posmoveis.samuelparzianello.trabalhofinalapi.presentation.main.states.LocationState

class LocationViewModel(
  private val permissionRepository: IPermissionRepository,
  private val getCurrentLocationUseCase: GetCurrentLocationUseCase,
  private val trackLocationUseCase: TrackLocationUseCase
) : ViewModel() {

  //#region State
  private val _locationState = MutableStateFlow<LocationState>(LocationState.Idle)
  val locationState: StateFlow<LocationState> = _locationState

  private var pendingAction: (() -> Unit)? = null
  //#endregion

  //#region Permission
  val permissionRepo: IPermissionRepository
    get() = permissionRepository
  //#endregion

  //#region Location Request
  fun requestLocationAndExecute(action: () -> Unit) {
    pendingAction = action

    if (!permissionRepository.hasLocationPermission()) {
      permissionRepository.requestLocationPermission(
        onGranted = { fetchLocation() },
        onDenied = {
          _locationState.value = LocationState.Error("Permissão de localização negada")
          pendingAction = null
        }
      )
    } else {
      fetchLocation()
    }
  }

  fun fetchLocation(preferFresh: Boolean = false) {
    _locationState.value = LocationState.Loading

    viewModelScope.launch {
      val result = getCurrentLocationUseCase(preferFresh)
      val location = result.getOrNull()

      if (location != null) {
        _locationState.value = LocationState.Success(location.latitude, location.longitude)
      } else if (!preferFresh) {
        fetchLocation(preferFresh = true)
        return@launch
      } else {
        _locationState.value = LocationState.Fallback
      }

      pendingAction?.invoke()
      pendingAction = null
    }
  }
  //#endregion

  //#region Location Tracking
  fun startTracking() {
    if (!permissionRepository.hasLocationPermission()) return

    trackLocationUseCase.start { location ->
      location.let {
        _locationState.value = LocationState.Success(it.latitude, it.longitude)
      }
    }
  }

  fun stopTracking() {
    trackLocationUseCase.stop()
  }
  //#endregion

  //#region Get Current Location
  fun getCurrentCoordinates(): Pair<Double, Double> {
    return when (val state = locationState.value) {
      is LocationState.Success -> Pair(state.latitude, state.longitude)
      else -> Pair(-25.4284, -49.2733) // fallback: Curitiba
    }
  }
  //#endregion
}