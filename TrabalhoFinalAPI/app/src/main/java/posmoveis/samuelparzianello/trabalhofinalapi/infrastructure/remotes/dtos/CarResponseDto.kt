package posmoveis.samuelparzianello.trabalhofinalapi.infrastructure.remotes.dtos

import com.google.gson.annotations.SerializedName

data class CarResponseDto(
  @SerializedName("id") val id: String,
  @SerializedName("value") val value: CarDto
)