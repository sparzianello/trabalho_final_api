package posmoveis.samuelparzianello.trabalhofinalapi.core.configs.di

import posmoveis.samuelparzianello.trabalhofinalapi.presentation.main.viewmodels.LocationViewModel
import android.app.Activity
import android.content.Context
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin
import org.koin.core.module.dsl.viewModel
import org.koin.core.parameter.parametersOf
import org.koin.dsl.module
import posmoveis.samuelparzianello.trabalhofinalapi.core.configs.LocationConfiguration
import posmoveis.samuelparzianello.trabalhofinalapi.core.utils.mapper.CarMapper
import posmoveis.samuelparzianello.trabalhofinalapi.domain.interfaces.IAuthRepository
import posmoveis.samuelparzianello.trabalhofinalapi.domain.interfaces.ICarRepository
import posmoveis.samuelparzianello.trabalhofinalapi.domain.interfaces.IPermissionRepository
import posmoveis.samuelparzianello.trabalhofinalapi.domain.interfaces.IProfileRepository
import posmoveis.samuelparzianello.trabalhofinalapi.domain.interfaces.location.ILocationRepository
import posmoveis.samuelparzianello.trabalhofinalapi.domain.usecases.api.CreateCarUseCase
import posmoveis.samuelparzianello.trabalhofinalapi.domain.usecases.api.DeleteCarUseCase
import posmoveis.samuelparzianello.trabalhofinalapi.domain.usecases.api.GetAllCarsUseCase
import posmoveis.samuelparzianello.trabalhofinalapi.domain.usecases.api.GetCarUseCase
import posmoveis.samuelparzianello.trabalhofinalapi.domain.usecases.api.UpdateCarUseCase
import posmoveis.samuelparzianello.trabalhofinalapi.domain.usecases.auth.GetCurrentUserUseCase
import posmoveis.samuelparzianello.trabalhofinalapi.domain.usecases.auth.LoginWithEmailUseCase
import posmoveis.samuelparzianello.trabalhofinalapi.domain.usecases.auth.RegisterWithEmailUseCase
import posmoveis.samuelparzianello.trabalhofinalapi.domain.usecases.auth.SignInWithPhoneUseCase
import posmoveis.samuelparzianello.trabalhofinalapi.domain.usecases.auth.SignOutUseCase
import posmoveis.samuelparzianello.trabalhofinalapi.domain.usecases.location.GetCurrentLocationUseCase
import posmoveis.samuelparzianello.trabalhofinalapi.domain.usecases.location.TrackLocationUseCase
import posmoveis.samuelparzianello.trabalhofinalapi.domain.usecases.profile.GetProfileUseCase
import posmoveis.samuelparzianello.trabalhofinalapi.domain.usecases.profile.UpdateProfileUseCase
import posmoveis.samuelparzianello.trabalhofinalapi.infrastructure.remotes.api.ICarApiService
import posmoveis.samuelparzianello.trabalhofinalapi.infrastructure.repositories.AuthRepository
import posmoveis.samuelparzianello.trabalhofinalapi.infrastructure.repositories.CarRepository
import posmoveis.samuelparzianello.trabalhofinalapi.infrastructure.repositories.LocationRepository
import posmoveis.samuelparzianello.trabalhofinalapi.infrastructure.repositories.PermissionRepository
import posmoveis.samuelparzianello.trabalhofinalapi.infrastructure.repositories.ProfileRepository
import posmoveis.samuelparzianello.trabalhofinalapi.presentation.login.AuthViewModel
import posmoveis.samuelparzianello.trabalhofinalapi.presentation.main.viewmodels.CarViewModel
import posmoveis.samuelparzianello.trabalhofinalapi.presentation.main.viewmodels.ProfileViewModel
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import kotlin.jvm.java

val locationModule = module {

  single<LocationConfiguration> { LocationConfiguration() }

  single<FusedLocationProviderClient> {
    LocationServices.getFusedLocationProviderClient(androidContext())
  }

  single<ILocationRepository> {
    LocationRepository(
      fusedLocationClient = get(),
      config = get()
    )
  }

  single<GetCurrentLocationUseCase> { GetCurrentLocationUseCase(get()) }
  single<TrackLocationUseCase> { TrackLocationUseCase(get()) }
}

val permissionModule = module {
  factory<IPermissionRepository> { (activity: Activity) -> PermissionRepository(activity) }
}

val firebaseModule = module {
  single<FirebaseAuth> { Firebase.auth }
}

val networkModule = module {
  single { provideOkHttpClient() }
  single { provideRetrofit(get()) }
  single { provideCarApiService(get()) }
}

val repositoryModule = module {
  single<IAuthRepository> { AuthRepository(get()) }
  single<IProfileRepository> { ProfileRepository() }
  single<ICarRepository> { CarRepository(get()) }
}

val useCaseModule = module {
  factory { LoginWithEmailUseCase(get()) }
  factory { RegisterWithEmailUseCase(get()) }
  factory { GetCurrentUserUseCase(get()) }
  factory { SignOutUseCase(get()) }
  factory { SignInWithPhoneUseCase(get()) }

  factory { UpdateProfileUseCase(get()) }
  factory { GetProfileUseCase(get()) }

  factory { GetCarUseCase(get()) }
  factory { GetAllCarsUseCase(get()) }
  factory { CreateCarUseCase(get()) }
  factory { UpdateCarUseCase(get()) }
  factory { DeleteCarUseCase(get()) }
}

val viewModelModule = module {
  viewModel {
    AuthViewModel(
      loginWithEmailUseCase = get(),
      registerWithEmailUseCase = get(),
      getCurrentUserUseCase = get(),
      signOutUseCase = get(),
      signInWithPhoneUseCase = get()
    )
  }

  viewModel {
    ProfileViewModel(
      updateProfileUseCase = get(),
      getProfileUseCase = get()
    )
  }

  viewModel {
    CarViewModel(
      getCarUseCase = get(),
      getAllCarsUseCase = get(),
      createCarUseCase = get(),
      updateCarUseCase = get(),
      deleteCarUseCase = get()
    )
  }

  viewModel { (activity: Activity) ->
    LocationViewModel(
      permissionRepository = get { parametersOf(activity) },
      getCurrentLocationUseCase = get(),
      trackLocationUseCase = get()
    )
  }
}

val mapperModule = module {
  single { CarMapper }
}

val appModule = module {
  includes(
    locationModule,
    permissionModule,
    firebaseModule,
    networkModule,
    repositoryModule,
    useCaseModule,
    viewModelModule,
    mapperModule
  )
}

private const val BASE_URL = "http://10.0.2.2:3000/"

private fun provideOkHttpClient(): OkHttpClient {
  return OkHttpClient.Builder()
    .addInterceptor(HttpLoggingInterceptor().apply {
      level = HttpLoggingInterceptor.Level.BODY
    })
    .connectTimeout(30, TimeUnit.SECONDS)
    .readTimeout(30, TimeUnit.SECONDS)
    .build()
}

private fun provideRetrofit(okHttpClient: OkHttpClient): Retrofit {
  return Retrofit.Builder()
    .baseUrl(BASE_URL)
    .client(okHttpClient)
    .addConverterFactory(GsonConverterFactory.create())
    .build()
}

private fun provideCarApiService(retrofit: Retrofit): ICarApiService {
  return retrofit.create(ICarApiService::class.java)
}

object KoinInitializer {
  fun init(androidContext: Context) {
    startKoin {
      androidContext(androidContext)
      modules(appModule)
    }
  }
}