package posmoveis.samuelparzianello.trabalhofinalapi.presentation.main.services

import android.app.Activity
import android.graphics.Bitmap
import android.net.Uri
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.core.content.FileProvider
import posmoveis.samuelparzianello.trabalhofinalapi.domain.interfaces.IPermissionRepository
import java.io.File

class CameraService(
  private val activity: Activity,
  private val launcher: ActivityResultLauncher<Uri>,
  private val onImageCaptured: (Bitmap) -> Unit,
  private val permissionRepository: IPermissionRepository
) {
  private var imageUri: Uri? = null
  private var capturedBitmap: Bitmap? = null

  val permissionRepo: IPermissionRepository
    get() = permissionRepository

  fun requestCameraPermissionAndOpen() {
    if (!permissionRepository.hasCameraPermission()) {
      permissionRepository.requestCameraPermission(
        onGranted = { openCamera() },
        onDenied = { Toast.makeText(activity, "Permissão da câmera negada", Toast.LENGTH_SHORT).show() }
      )
    } else {
      openCamera()
    }
  }

  private fun openCamera() {
    val imageFile = File(
      activity.getExternalFilesDir(Environment.DIRECTORY_PICTURES),
      "car_image_${System.currentTimeMillis()}.jpg"
    )
    imageUri = FileProvider.getUriForFile(
      activity,
      "${activity.packageName}.fileprovider",
      imageFile
    )
    launcher.launch(imageUri!!)
  }

  fun handleCaptureResult() {
    imageUri?.let { uri ->
      val bitmap = MediaStore.Images.Media.getBitmap(activity.contentResolver, uri)
      capturedBitmap = bitmap
      onImageCaptured(bitmap)
    }
  }

  fun getBitmap(): Bitmap? {
    return capturedBitmap?.takeIf { !it.isRecycled }?.copy(Bitmap.Config.ARGB_8888, true)
  }
}
