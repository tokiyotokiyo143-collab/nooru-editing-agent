plugins {
  alias(libs.plugins.android.application)
}

android {
  namespace = "com.nooru.editingagent"
  compileSdk { version = release(36) { minorApiLevel = 1 } }

  defaultConfig {
    applicationId = "com.nooru.editingagent"
    minSdk = 26
    targetSdk = 35
    versionCode = (project.findProperty("appVersionCode") as String?)?.toInt() ?: 1
    versionName = (project.findProperty("appVersionName") as String?) ?: "1.0"
  }

  signingConfigs {
    if (System.getenv("RELEASE_KEYSTORE_PATH") != null) {
      create("releaseConfig") {
        storeFile = file(System.getenv("RELEASE_KEYSTORE_PATH"))
        storePassword = System.getenv("RELEASE_STORE_PASSWORD")
        keyAlias = System.getenv("RELEASE_KEY_ALIAS")
        keyPassword = System.getenv("RELEASE_KEY_PASSWORD")
      }
    }
  }

  buildTypes {
    release {
      isMinifyEnabled = false
      signingConfigs.findByName("releaseConfig")?.let { signingConfig = it }
    }
  }

  compileOptions {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
  }

  testOptions {
    unitTests {
      isIncludeAndroidResources = true
    }
  }
}

dependencies {
  implementation(libs.androidx.core)
  implementation(libs.androidx.appcompat)
  implementation(libs.material)
  implementation(libs.androidx.recyclerview)

  testImplementation(libs.junit)
  testImplementation(libs.robolectric)
  testImplementation(libs.androidx.test.core)
}
