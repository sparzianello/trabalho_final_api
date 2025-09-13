package posmoveis.samuelparzianello.trabalhofinalapi.domain.usecases.api

import posmoveis.samuelparzianello.trabalhofinalapi.domain.entities.Car
import posmoveis.samuelparzianello.trabalhofinalapi.domain.interfaces.ICarRepository

class GetCarUseCase(private val carRepository: ICarRepository) {
  suspend operator fun invoke(id: String): Result<Car> = carRepository.getCar(id)
}