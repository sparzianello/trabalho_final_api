package posmoveis.samuelparzianello.trabalhofinalapi.domain.interfaces

import posmoveis.samuelparzianello.trabalhofinalapi.domain.entities.Car

interface ICarRepository {
  suspend fun getAllCars(): Result<List<Car>>
  suspend fun getCar(id: String): Result<Car>
  suspend fun createCar(car: Car): Result<Car>
  suspend fun updateCar(id: String, car: Car): Result<Car>
  suspend fun deleteCar(id: String): Result<Boolean>

}