import org.gradle.kotlin.dsl.implementation

plugins {
  alias(libs.plugins.android.application)
  alias(libs.plugins.kotlin.android)
  id("com.google.gms.google-services")
}

android {
  namespace = "posmoveis.samuelparzianello.trabalhofinalapi"
  compileSdk = 36

  defaultConfig {
    applicationId = "posmoveis.samuelparzianello.trabalhofinalapi"
    minSdk = 26
    targetSdk = 36
    versionCode = 1
    versionName = "1.0"

    testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
  }

  buildTypes {
    release {
      isMinifyEnabled = false
      proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
    }
  }
  compileOptions {
    sourceCompatibility = JavaVersion.VERSION_11
    targetCompatibility = JavaVersion.VERSION_11
  }
  kotlinOptions {
    jvmTarget = "11"
  }
  buildFeatures {
    viewBinding = true
  }
}

dependencies {

  // KOIN
  implementation(libs.koin.android)

  //FIREBASE ANALYTICS, AUTH E STORAGE
  implementation(platform(libs.firebase.bom))
  implementation(libs.firebase.analytics)
  implementation(libs.firebase.auth)
  implementation("com.google.firebase:firebase-storage:20.0.0")
  implementation("com.google.firebase:firebase-firestore:24.0.0")

  //PICASSO
  implementation(libs.picasso)
  implementation("jp.wasabeef:picasso-transformations:2.4.0")

  //MASKARA
  implementation(libs.maskara)

  //RETROFIT
  implementation("com.squareup.retrofit2:retrofit:2.9.0")
  implementation("com.squareup.retrofit2:converter-gson:2.9.0")
  implementation("com.squareup.okhttp3:logging-interceptor:4.11.0")

  //LOCATION
  implementation("pub.devrel:easypermissions:3.0.0")
  implementation("com.google.android.gms:play-services-location:21.0.1")

  //MAPS
  implementation("com.google.android.gms:play-services-maps:18.2.0")

  implementation("androidx.swiperefreshlayout:swiperefreshlayout:1.1.0")

  implementation(libs.androidx.core.ktx)
  implementation(libs.androidx.appcompat)
  implementation(libs.material)
  implementation(libs.androidx.activity)
  implementation(libs.androidx.constraintlayout)
  testImplementation(libs.junit)
  androidTestImplementation(libs.androidx.junit)
  androidTestImplementation(libs.androidx.espresso.core)
}