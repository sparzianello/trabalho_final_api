package posmoveis.samuelparzianello.trabalhofinalapi.presentation.main.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.squareup.picasso.Picasso
import jp.wasabeef.picasso.transformations.CropCircleTransformation
import posmoveis.samuelparzianello.trabalhofinalapi.R
import posmoveis.samuelparzianello.trabalhofinalapi.databinding.ItemCarBinding
import posmoveis.samuelparzianello.trabalhofinalapi.domain.entities.Car

class CarAdapter(
  private var cars: List<Car>,
  private val onItemClick: (Car) -> Unit = {},
  private val onItemLongClick: (Car) -> Unit = {}
) : RecyclerView.Adapter<CarAdapter.CarViewHolder>() {

  override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CarViewHolder {
    val binding = ItemCarBinding.inflate(
      LayoutInflater.from(parent.context),
      parent,
      false
    )
    return CarViewHolder(binding, onItemClick, onItemLongClick)
  }

  override fun onBindViewHolder(holder: CarViewHolder, position: Int) {
    holder.bind(cars[position])
  }

  override fun getItemCount() = cars.size

  fun updateCars(newCars: List<Car>) {
    cars = newCars
    notifyDataSetChanged()
  }

  class CarViewHolder(
    private val binding: ItemCarBinding,
    private val onItemClick: (Car) -> Unit,
    private val onItemLongClick: (Car) -> Unit
  ) : RecyclerView.ViewHolder(binding.root) {

    fun bind(car: Car) {
      binding.textCarName.text = car.name
      binding.textCarLicence.text = "Placa: ${car.licence}"
      binding.textCarYear.text = "Ano: ${car.year}"

      loadCarImage(car.imageUrl)

      binding.root.setOnClickListener {
        onItemClick(car)
      }

      binding.root.setOnLongClickListener {
        onItemLongClick(car)
        true
      }
    }

    private fun loadCarImage(imageUrl: String) {
      if (imageUrl.isNotBlank()) {
        Picasso.get()
          .load(imageUrl)
          .transform(CropCircleTransformation())
          .error(R.drawable.ic_common_car)
          .fit()
          .centerCrop()
          .into(binding.imageCarPhoto)
      }
    }
  }
}