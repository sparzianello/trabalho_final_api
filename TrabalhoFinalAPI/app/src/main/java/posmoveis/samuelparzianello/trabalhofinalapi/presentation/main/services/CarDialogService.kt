package posmoveis.samuelparzianello.trabalhofinalapi.presentation.main.services

import posmoveis.samuelparzianello.trabalhofinalapi.presentation.main.viewmodels.LocationViewModel
import android.app.Activity
import android.content.Context
import android.graphics.Bitmap
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.squareup.picasso.Picasso
import jp.wasabeef.picasso.transformations.CropCircleTransformation
import posmoveis.samuelparzianello.trabalhofinalapi.R
import posmoveis.samuelparzianello.trabalhofinalapi.core.utils.FirebaseStorageUtils
import posmoveis.samuelparzianello.trabalhofinalapi.databinding.DialogEditCarBinding
import posmoveis.samuelparzianello.trabalhofinalapi.domain.entities.Car
import posmoveis.samuelparzianello.trabalhofinalapi.presentation.main.viewmodels.CarViewModel
import java.io.File
import java.io.FileOutputStream

class CarDialogService(
  private val activity: Activity,
  private val carViewModel: CarViewModel,
  private val locationViewModel: LocationViewModel,
  private val onCameraRequest: () -> Unit,
  private val getBitmap: () -> Bitmap?
) {

  private lateinit var binding: DialogEditCarBinding
  private var currentBitmap: Bitmap? = null

  companion object {
    private const val DEFAULT_CAR_IMAGE_URL = "https://example.com/default_car.jpg"
  }

  fun showDeleteConfirmation(car: Car) {
    MaterialAlertDialogBuilder(activity)
      .setTitle("Excluir Carro")
      .setMessage("Tem certeza que deseja excluir ${car.name}?")
      .setPositiveButton("Excluir") { dialog, _ ->
        if (car.imageUrl.isNotBlank() && car.imageUrl.startsWith("https://firebasestorage")) {
          FirebaseStorageUtils.deleteCarImage(car.imageUrl) { success ->
            if (!success) activity.toast("Erro ao deletar imagem do carro")
            carViewModel.deleteCar(car.id)
            carViewModel.getAllCars()
          }
        } else {
          carViewModel.deleteCar(car.id)
          carViewModel.getAllCars()
        }
        dialog.dismiss()
      }
      .setNegativeButton("Cancelar") { dialog, _ -> dialog.dismiss() }
      .show()
  }

  fun showDialog(carId: String? = null) {
    currentBitmap = null
    binding = DialogEditCarBinding.inflate(activity.layoutInflater)
    val isEditing = carId != null
    val dialog = buildDialog(binding, isEditing)

    binding.ivCarImage.setOnClickListener { onCameraRequest() }

    dialog.setOnShowListener {
      if (isEditing) {
        carViewModel.getCar(carId) { car ->
          if (car != null) {
            populateFields(car)
            setupMap(car.latitude, car.longitude)

            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
              handleSave(car, car.latitude, car.longitude, isEditing = true, dialog)
            }
          } else {
            activity.toast("Erro ao carregar dados do carro")
            dialog.dismiss()
          }
        }
      } else {
        val (lat, lng) = locationViewModel.getCurrentCoordinates()
        setupMap(lat, lng)

        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
          handleSave(null, lat, lng, isEditing = false, dialog)
        }
      }

      dialog.getButton(AlertDialog.BUTTON_NEGATIVE).setOnClickListener {
        dialog.dismiss()
        carViewModel.getAllCars()
      }
    }

    dialog.show()
  }

  private fun buildDialog(binding: DialogEditCarBinding, isEditing: Boolean): AlertDialog {
    return MaterialAlertDialogBuilder(activity)
      .setView(binding.root)
      .setTitle(if (isEditing) "Editar Carro" else "Adicionar Novo Carro")
      .setPositiveButton(if (isEditing) "Salvar" else "Adicionar", null)
      .setNegativeButton("Cancelar", null)
      .create()
  }

  private fun populateFields(car: Car) {
    binding.etName.setText(car.name)
    binding.etLicence.setText(car.licence)
    binding.etYear.setText(car.year)

    if (car.imageUrl.isNotBlank()) {
      Picasso.get()
        .load(car.imageUrl)
        .transform(CropCircleTransformation())
        .error(R.drawable.ic_car)
        .fit()
        .centerCrop()
        .into(binding.ivCarImage)
    }
  }

  private fun setupMap(lat: Double, lng: Double) {
    binding.map.onCreate(null)
    binding.map.getMapAsync { map ->
      val position = LatLng(lat, lng)
      map.moveCamera(CameraUpdateFactory.newLatLngZoom(position, 15f))
      map.addMarker(MarkerOptions().position(position).title("Local do carro"))
    }
    binding.map.onResume()
  }

  private fun handleSave(
    existingCar: Car?,
    lat: Double,
    lng: Double,
    isEditing: Boolean,
    dialog: AlertDialog
  ) {
    val name = binding.etName.text.toString()
    val licence = binding.etLicence.text.toString()
    val year = binding.etYear.text.toString()

    binding.progressBar.visibility = View.VISIBLE

    if (name.isBlank() || licence.isBlank() || year.isBlank()) {
      binding.progressBar.visibility = View.GONE
      activity.toast("Preencha todos os campos")
      return
    }

    val safeBitmap = currentBitmap?.takeIf { !it.isRecycled }?.copy(Bitmap.Config.ARGB_8888, true)
    val carId = existingCar?.id ?: "CAR_${System.currentTimeMillis()}"

    val finalize = { imageUrl: String ->
      val car = Car(
        carId,
        imageUrl.ifBlank { DEFAULT_CAR_IMAGE_URL },
        year,
        name,
        licence,
        lat,
        lng
      )
      if (isEditing) carViewModel.updateCar(car.id, car)
      else carViewModel.createCar(car)

      binding.progressBar.visibility = View.GONE
      dialog.dismiss()
      carViewModel.getAllCars()
    }

    if (safeBitmap != null) {
      FirebaseStorageUtils.uploadCarImage(safeBitmap, carId) { url ->
        finalize(url ?: existingCar?.imageUrl ?: DEFAULT_CAR_IMAGE_URL)
      }
    } else {
      finalize(existingCar?.imageUrl ?: DEFAULT_CAR_IMAGE_URL)
    }
  }

  fun updateImagePreview(bitmap: Bitmap) {
    currentBitmap = bitmap

    val file = File(activity.cacheDir, "preview_${System.currentTimeMillis()}.jpg")
    FileOutputStream(file).use { out ->
      bitmap.compress(Bitmap.CompressFormat.JPEG, 90, out)
    }

    Picasso.get()
      .load(file)
      .transform(CropCircleTransformation())
      .error(R.drawable.ic_car)
      .fit()
      .centerCrop()
      .into(binding.ivCarImage)
  }

  private fun Context.toast(msg: String) {
    Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
  }
}
