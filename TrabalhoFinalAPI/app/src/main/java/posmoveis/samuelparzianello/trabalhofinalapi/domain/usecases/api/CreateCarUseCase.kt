package posmoveis.samuelparzianello.trabalhofinalapi.domain.usecases.api

import posmoveis.samuelparzianello.trabalhofinalapi.domain.entities.Car
import posmoveis.samuelparzianello.trabalhofinalapi.domain.interfaces.ICarRepository

class CreateCarUseCase(private val carRepository: ICarRepository) {
  suspend operator fun invoke(car: Car): Result<Car> = carRepository.createCar(car)
}