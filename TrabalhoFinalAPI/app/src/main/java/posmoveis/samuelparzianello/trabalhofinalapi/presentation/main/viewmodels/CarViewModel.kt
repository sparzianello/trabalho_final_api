package posmoveis.samuelparzianello.trabalhofinalapi.presentation.main.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import posmoveis.samuelparzianello.trabalhofinalapi.domain.entities.Car
import posmoveis.samuelparzianello.trabalhofinalapi.domain.usecases.api.CreateCarUseCase
import posmoveis.samuelparzianello.trabalhofinalapi.domain.usecases.api.DeleteCarUseCase
import posmoveis.samuelparzianello.trabalhofinalapi.domain.usecases.api.GetAllCarsUseCase
import posmoveis.samuelparzianello.trabalhofinalapi.domain.usecases.api.GetCarUseCase
import posmoveis.samuelparzianello.trabalhofinalapi.domain.usecases.api.UpdateCarUseCase

class CarViewModel(
  private val getCarUseCase: GetCarUseCase,
  private val getAllCarsUseCase: GetAllCarsUseCase,
  private val createCarUseCase: CreateCarUseCase,
  private val updateCarUseCase: UpdateCarUseCase,
  private val deleteCarUseCase: DeleteCarUseCase
) : ViewModel() {

  //#region States
  private val _carsState = MutableStateFlow<CarsState>(CarsState.Idle)
  val carsState: StateFlow<CarsState> = _carsState

  private val _createCarState = MutableStateFlow<CreateCarState>(CreateCarState.Idle)
  private val _updateCarState = MutableStateFlow<UpdateCarState>(UpdateCarState.Idle)
  private val _deleteCarState = MutableStateFlow<DeleteCarState>(DeleteCarState.Idle)
  //#endregion

  //#region Get Car
  fun getCar(id: String, onResult: (Car?) -> Unit) {
    viewModelScope.launch {
      try {
        val result = getCarUseCase(id)
        if (result.isSuccess) {
          onResult(result.getOrNull())
        } else {
          onResult(null)
        }
      } catch (e: Exception) {
        onResult(null)
      }
    }
  }
  //#endregion

  //#region Get All Cars
  fun getAllCars() {
    viewModelScope.launch {
      _carsState.value = CarsState.Loading

      try {
        val result = getAllCarsUseCase()
        if (result.isSuccess) {
          _carsState.value = CarsState.Success(result.getOrNull() ?: emptyList())
        } else {
          _carsState.value = CarsState.Error(
            result.exceptionOrNull()?.message ?: "Erro desconhecido"
          )
        }
      } catch (e: Exception) {
        _carsState.value = CarsState.Error(e.message ?: "Erro inesperado")
      }
    }
  }
  //#endregion

  //#region Create Car
  fun createCar(car: Car) {
    viewModelScope.launch {
      _createCarState.value = CreateCarState.Loading

      try {
        val result = createCarUseCase(car)
        if (result.isSuccess) {
          _createCarState.value = CreateCarState.Success(result.getOrNull()!!)
        } else {
          _createCarState.value = CreateCarState.Error(
            result.exceptionOrNull()?.message ?: "Erro ao criar carro"
          )
        }
      } catch (e: Exception) {
        _createCarState.value = CreateCarState.Error(e.message ?: "Erro inesperado")
      }
    }
  }
  //#endregion

  //#region Update Car
  fun updateCar(id: String, car: Car) {
    viewModelScope.launch {
      _updateCarState.value = UpdateCarState.Loading

      try {
        val result = updateCarUseCase(id, car)
        if (result.isSuccess) {
          _updateCarState.value = UpdateCarState.Success(result.getOrNull()!!)
        } else {
          _updateCarState.value = UpdateCarState.Error(
            result.exceptionOrNull()?.message ?: "Erro ao atualizar carro"
          )
        }
      } catch (e: Exception) {
        _updateCarState.value = UpdateCarState.Error(e.message ?: "Erro inesperado")
      }
    }
  }
  //#endregion

  //#region Delete Car
  fun deleteCar(id: String) {
    viewModelScope.launch {
      _deleteCarState.value = DeleteCarState.Loading

      try {
        val result = deleteCarUseCase(id)
        if (result.isSuccess) {
          _deleteCarState.value = DeleteCarState.Success(result.getOrNull()!!)
        } else {
          _deleteCarState.value = DeleteCarState.Error(
            result.exceptionOrNull()?.message ?: "Erro ao deletar carro"
          )
        }
      } catch (e: Exception) {
        _deleteCarState.value = DeleteCarState.Error(e.message ?: "Erro inesperado")
      }
    }
  }
  //#endregion

  //#region CarsState
  sealed class CarsState {
    object Idle : CarsState()
    object Loading : CarsState()
    data class Success(val cars: List<Car>) : CarsState()
    data class Error(val message: String) : CarsState()
  }
//#endregion

  //#region CreateCarState
  sealed class CreateCarState {
    object Idle : CreateCarState()
    object Loading : CreateCarState()
    data class Success(val car: Car) : CreateCarState()
    data class Error(val message: String) : CreateCarState()
  }
//#endregion

  //#region UpdateCarState
  sealed class UpdateCarState {
    object Idle : UpdateCarState()
    object Loading : UpdateCarState()
    data class Success(val car: Car) : UpdateCarState()
    data class Error(val message: String) : UpdateCarState()
  }
//#endregion

  //#region DeleteCarState
  sealed class DeleteCarState {
    object Idle : DeleteCarState()
    object Loading : DeleteCarState()
    data class Success(val deleted: Boolean) : DeleteCarState()
    data class Error(val message: String) : DeleteCarState()
  }
//#endregion
}