package posmoveis.samuelparzianello.trabalhofinalapi.presentation.main.states

import android.view.View
import posmoveis.samuelparzianello.trabalhofinalapi.R
import posmoveis.samuelparzianello.trabalhofinalapi.databinding.ActivityMainBinding
import posmoveis.samuelparzianello.trabalhofinalapi.domain.entities.Car
import posmoveis.samuelparzianello.trabalhofinalapi.presentation.main.adapters.CarAdapter

class UiState(
  private val binding: ActivityMainBinding,
  private val carAdapter: CarAdapter
) {

  fun showLoading() {
    binding.swipeRefreshLayout.isRefreshing = true
    binding.recyclerViewCars.visibility = View.GONE
    binding.imgError.visibility = View.GONE
  }

  fun hideLoading() {
    binding.swipeRefreshLayout.isRefreshing = false
    binding.recyclerViewCars.visibility = View.VISIBLE
    binding.imgError.visibility = View.GONE
  }

  fun showError() {
    binding.swipeRefreshLayout.isRefreshing = false
    binding.recyclerViewCars.visibility = View.GONE
    binding.imgError.apply {
      setImageResource(R.drawable.ic_connection_error)
      visibility = View.VISIBLE
    }
  }

  fun showCars(cars: List<Car>) {
    binding.swipeRefreshLayout.isRefreshing = false

    if (cars.isEmpty()) {
      binding.recyclerViewCars.visibility = View.GONE
      binding.imgError.apply {
        setImageResource(R.drawable.ic_no_cars)
        visibility = View.VISIBLE
      }
    } else {
      binding.imgError.visibility = View.GONE
      binding.recyclerViewCars.visibility = View.VISIBLE
      carAdapter.updateCars(cars)
    }
  }

  fun hideError() {
    binding.imgError.visibility = View.GONE
    binding.recyclerViewCars.visibility = View.VISIBLE
  }
}