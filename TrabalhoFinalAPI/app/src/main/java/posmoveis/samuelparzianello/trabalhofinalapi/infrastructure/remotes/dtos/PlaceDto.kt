package posmoveis.samuelparzianello.trabalhofinalapi.infrastructure.remotes.dtos

import com.google.gson.annotations.SerializedName

data class PlaceDto(
  @SerializedName("lat") val lat: Double,
  @SerializedName("long") val long: Double
)