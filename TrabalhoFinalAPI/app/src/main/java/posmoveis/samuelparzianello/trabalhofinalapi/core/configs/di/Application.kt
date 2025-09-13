package posmoveis.samuelparzianello.trabalhofinalapi.core.configs.di

import android.app.Application

class Application : Application() {
  override fun onCreate() {
    super.onCreate()
    KoinInitializer.init(this)
  }
}