package posmoveis.samuelparzianello.trabalhofinalapi.presentation.main.states

sealed class LocationState {
  object Idle : LocationState()
  object Loading : LocationState()
  data class Success(val latitude: Double, val longitude: Double) : LocationState()
  object Fallback : LocationState()
  data class Error(val message: String) : LocationState()
}
