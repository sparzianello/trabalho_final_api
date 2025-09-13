package posmoveis.samuelparzianello.trabalhofinalapi.domain.usecases.api

import posmoveis.samuelparzianello.trabalhofinalapi.domain.entities.Car
import posmoveis.samuelparzianello.trabalhofinalapi.domain.interfaces.ICarRepository

class UpdateCarUseCase(private val carRepository: ICarRepository) {
  suspend operator fun invoke(id: String, car: Car): Result<Car> = carRepository.updateCar(id, car)
}