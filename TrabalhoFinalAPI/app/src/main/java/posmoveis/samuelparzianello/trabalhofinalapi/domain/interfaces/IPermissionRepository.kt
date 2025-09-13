package posmoveis.samuelparzianello.trabalhofinalapi.domain.interfaces

interface IPermissionRepository {
  fun requestLocationPermission(
    onGranted: () -> Unit,
    onDenied: () -> Unit
  )

  fun hasCameraPermission(): Boolean

  fun hasLocationPermission(): Boolean

  fun requestCameraPermission(
    onGranted: () -> Unit,
    onDenied: () -> Unit
  )

  fun handleOnRequestPermissionsResult(
    requestCode: Int,
    permissions: Array<out String>,
    grantResults: IntArray
  )
}