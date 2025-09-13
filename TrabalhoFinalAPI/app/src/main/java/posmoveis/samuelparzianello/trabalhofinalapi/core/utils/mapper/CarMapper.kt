package posmoveis.samuelparzianello.trabalhofinalapi.core.utils.mapper

import posmoveis.samuelparzianello.trabalhofinalapi.domain.entities.Car
import posmoveis.samuelparzianello.trabalhofinalapi.infrastructure.remotes.dtos.CarDto
import posmoveis.samuelparzianello.trabalhofinalapi.infrastructure.remotes.dtos.PlaceDto

object CarMapper {
  fun toCar(dto: CarDto): Car {
    return Car(
      id = dto.id,
      imageUrl = dto.imageUrl,
      year = dto.year,
      name = dto.name,
      licence = dto.licence,
      latitude = dto.place.lat,
      longitude = dto.place.long
    )
  }

  fun toDto(car: Car): CarDto {
    return CarDto(
      id = car.id,
      imageUrl = car.imageUrl,
      year = car.year,
      name = car.name,
      licence = car.licence,
      place = PlaceDto(car.latitude, car.longitude)
    )
  }
}