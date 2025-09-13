package posmoveis.samuelparzianello.trabalhofinalapi.infrastructure.remotes.api

import posmoveis.samuelparzianello.trabalhofinalapi.infrastructure.remotes.dtos.CarDto
import posmoveis.samuelparzianello.trabalhofinalapi.infrastructure.remotes.dtos.CarResponseDto
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path

interface ICarApiService {
  @GET("car/{id}")
  suspend fun getCar(@Path("id") id: String): CarResponseDto
  @GET("car")
  suspend fun getAllCars(): List<CarDto>
  @POST("car")
  suspend fun createCar(@Body car: CarDto): CarDto
  @PATCH("car/{id}")
  suspend fun updateCar(@Path("id") id: String, @Body car: CarDto): CarDto
  @DELETE("car/{id}")
  suspend fun deleteCar(@Path("id") id: String): Boolean
}