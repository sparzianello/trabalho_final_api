package posmoveis.samuelparzianello.trabalhofinalapi.core.configs

data class LocationConfiguration(
  val highAccuracyIntervalMs: Long = 10_000L,
  val minUpdateIntervalMs: Long = 5_000L,
  val minDistanceMeters: Float = 10f,
  val timeoutMs: Long = 30_000L
)