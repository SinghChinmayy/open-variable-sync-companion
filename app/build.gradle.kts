import java.io.File

plugins { id("com.android.application"); id("org.jetbrains.kotlin.android") }
android {
 namespace = "me.chinmaysingh.companion"
 compileSdk = 36
 val signingHome = File(System.getProperty("user.home"), ".config/open-variable-sync-companion")
 signingConfigs {
  create("release") {
   storeFile = File(signingHome, "release.jks")
   storePassword = File(signingHome, "release-password").takeIf { it.exists() }?.readText()?.trim()
   keyAlias = "release"
   keyPassword = storePassword
  }
 }
 buildTypes { getByName("release") { signingConfig = signingConfigs.getByName("release") } }
 defaultConfig { applicationId = "me.chinmaysingh.openvariablesync"; minSdk = 29; targetSdk = 36; versionCode = 1; versionName = "0.1.0" }
 compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
 kotlinOptions { jvmTarget = "17" }
}
dependencies { implementation(project(":sdk")); implementation("androidx.activity:activity-ktx:1.9.0"); implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7") }
