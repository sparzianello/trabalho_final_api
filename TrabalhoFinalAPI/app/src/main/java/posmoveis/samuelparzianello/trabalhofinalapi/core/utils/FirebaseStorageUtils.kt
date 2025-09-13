package posmoveis.samuelparzianello.trabalhofinalapi.core.utils

import android.graphics.Bitmap
import com.google.firebase.storage.FirebaseStorage
import java.io.ByteArrayOutputStream

object FirebaseStorageUtils {

  private val storage = FirebaseStorage.getInstance()
  private val storageRef = storage.reference

  fun uploadCarImage(bitmap: Bitmap, carId: String, callback: (String?) -> Unit) {
    val carImagesRef = storageRef.child("car_images/$carId.jpg")

    val baos = ByteArrayOutputStream()
    bitmap.compress(Bitmap.CompressFormat.JPEG, 85, baos)
    val imageData = baos.toByteArray()

    val uploadTask = carImagesRef.putBytes(imageData)

    uploadTask.addOnSuccessListener { taskSnapshot ->
      carImagesRef.downloadUrl.addOnSuccessListener { uri ->
        callback(uri.toString())
      }.addOnFailureListener { exception ->
        callback(null)
      }
    }.addOnFailureListener { exception ->
      callback(null)
    }
  }

  fun deleteCarImage(imageUrl: String, callback: (Boolean) -> Unit) {
    if (imageUrl.isBlank()) {
      callback(true)
      return
    }

    val imageRef = storage.getReferenceFromUrl(imageUrl)
    imageRef.delete()
      .addOnSuccessListener { callback(true) }
      .addOnFailureListener { callback(false) }
  }
}