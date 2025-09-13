package posmoveis.samuelparzianello.trabalhofinalapi.infrastructure.repositories

import posmoveis.samuelparzianello.trabalhofinalapi.core.utils.mapper.CarMapper.toCar
import posmoveis.samuelparzianello.trabalhofinalapi.core.utils.mapper.CarMapper.toDto
import posmoveis.samuelparzianello.trabalhofinalapi.domain.entities.Car
import posmoveis.samuelparzianello.trabalhofinalapi.domain.interfaces.ICarRepository
import posmoveis.samuelparzianello.trabalhofinalapi.infrastructure.remotes.api.ICarApiService

class CarRepository(private val carApiService: ICarApiService) : ICarRepository {

  override suspend fun getCar(id: String): Result<Car> {
    return try {
      val response = carApiService.getCar(id)
      Result.success(toCar(response.value))
    } catch (e: Exception) {
      Result.failure(e)
    }
  }


  override suspend fun getAllCars(): Result<List<Car>> {
    return try {
      val carsDto = carApiService.getAllCars()
      val cars = carsDto.map { toCar(it) }
      Result.success(cars)
    } catch (e: Exception) {
      Result.failure(e)
    }
  }

  override suspend fun createCar(car: Car): Result<Car> {
    return try {
      val carDto = toDto(car)
      val createdCarDto = carApiService.createCar(carDto)
      Result.success(toCar(createdCarDto))
    } catch (e: Exception) {
      Result.failure(e)
    }
  }

  override suspend fun updateCar(id: String, car: Car): Result<Car> {
    return try {
      val carDto = toDto(car)
      val updatedCarDto = carApiService.updateCar(id, carDto)
      Result.success(toCar(updatedCarDto))
    } catch (e: Exception) {
      Result.failure(e)
    }
  }

  override suspend fun deleteCar(id: String): Result<Boolean> {
    return try {
      val response = carApiService.deleteCar(id)
      Result.success(response)
    } catch (e: Exception) {
      Result.failure(e)
    }
  }
}