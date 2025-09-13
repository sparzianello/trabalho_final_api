package posmoveis.samuelparzianello.trabalhofinalapi.domain.usecases.api

import posmoveis.samuelparzianello.trabalhofinalapi.domain.entities.Car
import posmoveis.samuelparzianello.trabalhofinalapi.domain.interfaces.ICarRepository

class GetAllCarsUseCase(private val carRepository: ICarRepository) {
  suspend operator fun invoke(): Result<List<Car>> = carRepository.getAllCars()
}