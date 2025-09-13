package posmoveis.samuelparzianello.trabalhofinalapi.infrastructure.remotes.dtos

import com.google.gson.annotations.SerializedName

data class CarDto(
  @SerializedName("id") val id: String,
  @SerializedName("imageUrl") val imageUrl: String,
  @SerializedName("year") val year: String,
  @SerializedName("name") val name: String,
  @SerializedName("licence") val licence: String,
  @SerializedName("place") val place: PlaceDto
)