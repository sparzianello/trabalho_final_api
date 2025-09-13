package posmoveis.samuelparzianello.trabalhofinalapi.infrastructure.repositories

import android.Manifest
import android.app.Activity
import android.widget.Toast
import pub.devrel.easypermissions.EasyPermissions
import pub.devrel.easypermissions.AppSettingsDialog
import posmoveis.samuelparzianello.trabalhofinalapi.domain.interfaces.IPermissionRepository

class PermissionRepository (private val activity: Activity) :
  IPermissionRepository, EasyPermissions.PermissionCallbacks {

  private var locationGranted: (() -> Unit)? = null
  private var locationDenied: (() -> Unit)? = null
  private var cameraGranted: (() -> Unit)? = null
  private var cameraDenied: (() -> Unit)? = null

  override fun requestLocationPermission(onGranted: () -> Unit, onDenied: () -> Unit) {
    locationGranted = onGranted
    locationDenied = onDenied

    val perms = arrayOf(
      Manifest.permission.ACCESS_FINE_LOCATION,
      Manifest.permission.ACCESS_COARSE_LOCATION
    )

    if (EasyPermissions.hasPermissions(activity, *perms)) {
      onGranted()
    } else {
      EasyPermissions.requestPermissions(
        activity,
        "Precisamos da sua localização para cadastrar e editar carros",
        LOCATION_REQUEST_CODE,
        *perms
      )
    }
  }

  override fun hasLocationPermission(): Boolean {
    val perms = arrayOf(
      Manifest.permission.ACCESS_FINE_LOCATION,
      Manifest.permission.ACCESS_COARSE_LOCATION
    )
    return EasyPermissions.hasPermissions(activity, *perms)
  }

  override fun hasCameraPermission(): Boolean {
    val perms = arrayOf(Manifest.permission.CAMERA)
    return EasyPermissions.hasPermissions(activity, *perms)
  }

  override fun requestCameraPermission(onGranted: () -> Unit, onDenied: () -> Unit) {
    cameraGranted = onGranted
    cameraDenied = onDenied

    val perms = arrayOf(Manifest.permission.CAMERA)

    if (EasyPermissions.hasPermissions(activity, *perms)) {
      onGranted()
    } else {
      EasyPermissions.requestPermissions(
        activity,
        "Precisamos da permissão da câmera para tirar fotos",
        CAMERA_REQUEST_CODE,
        *perms
      )
    }
  }

  override fun onPermissionsGranted(requestCode: Int, perms: MutableList<String>) {
    when (requestCode) {
      LOCATION_REQUEST_CODE -> locationGranted?.invoke()
      CAMERA_REQUEST_CODE -> cameraGranted?.invoke()
    }
  }

  override fun onPermissionsDenied(requestCode: Int, perms: MutableList<String>) {
    when (requestCode) {
      LOCATION_REQUEST_CODE -> {
        if (EasyPermissions.somePermissionPermanentlyDenied(activity, perms)) {
          AppSettingsDialog.Builder(activity).build().show()
        } else {
          Toast.makeText(activity, "Permissão de localização negada", Toast.LENGTH_LONG).show()
        }
        locationDenied?.invoke()
      }
      CAMERA_REQUEST_CODE -> {
        if (EasyPermissions.somePermissionPermanentlyDenied(activity, perms)) {
          AppSettingsDialog.Builder(activity).build().show()
        } else {
          Toast.makeText(activity, "Permissão da câmera negada", Toast.LENGTH_LONG).show()
        }
        cameraDenied?.invoke()
      }
    }
  }

  override fun handleOnRequestPermissionsResult(
    requestCode: Int,
    permissions: Array<out String>,
    grantResults: IntArray
  ) {
    EasyPermissions.onRequestPermissionsResult(requestCode, permissions, grantResults, this)
  }

  // só pra IDE parar de aziar pro meu lado
  override fun onRequestPermissionsResult(
    requestCode: Int,
    permissions: Array<out String?>,
    grantResults: IntArray
  ) {
  }

  companion object {
    private const val LOCATION_REQUEST_CODE = 1001
    private const val CAMERA_REQUEST_CODE = 1004
  }
}