package posmoveis.samuelparzianello.trabalhofinalapi.domain.usecases.api

import posmoveis.samuelparzianello.trabalhofinalapi.domain.interfaces.ICarRepository

class DeleteCarUseCase(private val carRepository: ICarRepository) {
  suspend operator fun invoke(id: String): Result<Boolean> = carRepository.deleteCar(id)
}