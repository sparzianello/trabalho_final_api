package posmoveis.samuelparzianello.trabalhofinalapi.presentation.main

import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import kotlinx.coroutines.launch
import org.koin.android.ext.android.inject
import org.koin.androidx.viewmodel.ext.android.viewModel
import org.koin.core.parameter.parametersOf
import posmoveis.samuelparzianello.trabalhofinalapi.databinding.ActivityMainBinding
import posmoveis.samuelparzianello.trabalhofinalapi.domain.interfaces.IPermissionRepository
import posmoveis.samuelparzianello.trabalhofinalapi.presentation.login.AuthViewModel
import posmoveis.samuelparzianello.trabalhofinalapi.presentation.main.adapters.CarAdapter
import posmoveis.samuelparzianello.trabalhofinalapi.presentation.main.bottomsheets.OptionsBottomSheet
import posmoveis.samuelparzianello.trabalhofinalapi.presentation.main.services.CameraService
import posmoveis.samuelparzianello.trabalhofinalapi.presentation.main.services.CarDialogService
import posmoveis.samuelparzianello.trabalhofinalapi.presentation.main.services.ProfileService
import posmoveis.samuelparzianello.trabalhofinalapi.presentation.main.states.LocationState
import posmoveis.samuelparzianello.trabalhofinalapi.presentation.main.states.UiState
import posmoveis.samuelparzianello.trabalhofinalapi.presentation.main.viewmodels.CarViewModel
import posmoveis.samuelparzianello.trabalhofinalapi.presentation.main.viewmodels.LocationViewModel
import posmoveis.samuelparzianello.trabalhofinalapi.presentation.main.viewmodels.ProfileViewModel

class MainActivity : AppCompatActivity() {

  //#region ViewModels & DI
  private val carViewModel: CarViewModel by viewModel()
  private val authViewModel: AuthViewModel by viewModel()
  private val profileViewModel: ProfileViewModel by viewModel()
  private val locationViewModel: LocationViewModel by viewModel { parametersOf(this) }
  val permissionRepository: IPermissionRepository by inject { parametersOf(this) }
  //#endregion

  //#region UI Components & Services
  private lateinit var binding: ActivityMainBinding
  private lateinit var carAdapter: CarAdapter
  private lateinit var profileService: ProfileService
  private lateinit var carDialogService: CarDialogService
  private lateinit var uiState: UiState
  private lateinit var cameraService: CameraService
  //#endregion

  //#region Camera Launcher
  private val cameraLauncher = registerForActivityResult(ActivityResultContracts.TakePicture()) { success ->
    if (success) {
      cameraService.handleCaptureResult()
    }
  }
  //#endregion

  //#region Ciclo de vida
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    binding = ActivityMainBinding.inflate(layoutInflater)
    setContentView(binding.root)

    setupRecyclerView()
    setupServices()
    setupObservers()
    setupClickListeners()

    locationViewModel.startTracking()
    carViewModel.getAllCars()
  }

  override fun onResume() {
    super.onResume()
    locationViewModel.startTracking()
  }

  override fun onPause() {
    super.onPause()
    locationViewModel.stopTracking()
  }

  override fun onDestroy() {
    super.onDestroy()
    locationViewModel.stopTracking()
  }

  override fun onRequestPermissionsResult(
    requestCode: Int,
    permissions: Array<out String>,
    grantResults: IntArray
  ) {
    super.onRequestPermissionsResult(requestCode, permissions, grantResults)

    locationViewModel.permissionRepo.handleOnRequestPermissionsResult(
      requestCode,
      permissions,
      grantResults
    )

    cameraService.permissionRepo.handleOnRequestPermissionsResult(
      requestCode,
      permissions,
      grantResults
    )
  }
  //#endregion

  //#region Setups da aplicação
  private fun setupServices() {
    carDialogService = CarDialogService(
      activity = this,
      carViewModel = carViewModel,
      locationViewModel = locationViewModel,
      onCameraRequest = { cameraService.requestCameraPermissionAndOpen() },
      getBitmap = { cameraService.getBitmap() },
    )

    cameraService = CameraService(
      activity = this,
      launcher = cameraLauncher,
      onImageCaptured = { bitmap ->
        carDialogService.updateImagePreview(bitmap)
      },
      permissionRepository
    )

    profileService = ProfileService(this, binding, profileViewModel, authViewModel)
    uiState = UiState(binding, carAdapter)
  }

  private fun setupRecyclerView() {
    carAdapter = CarAdapter(
      emptyList(),
      onItemClick = { car ->
        locationViewModel.requestLocationAndExecute { carDialogService.showDialog(car.id) }
      },
      onItemLongClick = { car -> carDialogService.showDeleteConfirmation(car) }
    )

    binding.recyclerViewCars.apply {
      layoutManager = LinearLayoutManager(this@MainActivity)
      adapter = carAdapter
      setHasFixedSize(true)
    }
  }

  private fun setupClickListeners() {
    binding.fabAddCar.setOnClickListener {
      locationViewModel.requestLocationAndExecute { carDialogService.showDialog() }
    }
    binding.customToolbar.btnMenu.setOnClickListener {
      OptionsBottomSheet(
        this,
        onEditProfile = { profileService.showEditProfileBottomSheet() },
        onLogout = { profileService.showLogoutConfirmation() }
      ).show()
    }
    binding.swipeRefreshLayout.setOnRefreshListener {
      carViewModel.getAllCars()
    }
  }

  private fun setupObservers() {
    observeProfile()
    observeCarsState()
    observeLocationState()
  }
  //#endregion

  //#region Observers
  private fun observeProfile() {
    lifecycleScope.launch {
      repeatOnLifecycle(Lifecycle.State.STARTED) {
        launch {
          profileViewModel.currentUser.collect { user ->
            profileService.updateUserHeader(user)
          }
        }
      }
    }
  }

  private fun observeCarsState() {
    lifecycleScope.launch {
      repeatOnLifecycle(Lifecycle.State.STARTED) {
        carViewModel.carsState.collect { state ->
          binding.swipeRefreshLayout.isRefreshing = false

          when (state) {
            is CarViewModel.CarsState.Loading -> uiState.showLoading()
            is CarViewModel.CarsState.Success -> {
              uiState.hideError()
              uiState.showCars(state.cars)
            }
            is CarViewModel.CarsState.Error -> uiState.showError()
            else -> uiState.hideLoading()
          }
        }
      }
    }
  }

  private fun observeLocationState() {
    lifecycleScope.launch {
      repeatOnLifecycle(Lifecycle.State.STARTED) {
        locationViewModel.locationState.collect { state ->
          when (state) {
            is LocationState.Loading -> uiState.showLoading()
            is LocationState.Success -> uiState.hideLoading()
            is LocationState.Fallback -> {
              uiState.hideLoading()
              Toast.makeText(this@MainActivity, "Usando localização padrão", Toast.LENGTH_SHORT).show()
            }
            is LocationState.Error -> {
              uiState.hideLoading()
              Toast.makeText(this@MainActivity, state.message, Toast.LENGTH_SHORT).show()
            }
            else -> Unit
          }
        }
      }
    }
  }
  //#endregion
}