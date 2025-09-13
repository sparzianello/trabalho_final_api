package posmoveis.samuelparzianello.trabalhofinalapi.domain.entities

data class Car(
  val id: String,
  val imageUrl: String,
  val year: String,
  val name: String,
  val licence: String,
  val latitude: Double,
  val longitude: Double
)