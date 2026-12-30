import com.google.gms.googleservices.GoogleServicesPlugin.MissingGoogleServicesStrategy
import java.util.zip.*
import java.io.*

plugins {
  alias(libs.plugins.android.application)
  alias(libs.plugins.kotlin.compose)
  alias(libs.plugins.google.devtools.ksp)
  alias(libs.plugins.roborazzi)
  alias(libs.plugins.secrets)
  alias(libs.plugins.google.services)
}

android {
  namespace = "com.example"
  compileSdk { version = release(36) { minorApiLevel = 1 } }

  defaultConfig {
    applicationId = "com.shahab.shiftneghar.app"
    minSdk = 24
    targetSdk = 36
    versionCode = 109
    versionName = "1.0.8"
    multiDexEnabled = true
    multiDexKeepProguard = file("maindex-rules.pro")

    manifestPlaceholders["marketApplicationId"] = "ir.mservices.market"
    manifestPlaceholders["marketBindAddress"] = "ir.mservices.market.InAppBillingService.BIND"
    manifestPlaceholders["marketPermission"] = "ir.mservices.market.BILLING"

    testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
  }

  flavorDimensions += "store"

  productFlavors {
    create("bazaar") {
      dimension = "store"
    }

    create("myket") {
      dimension = "store"
    }
  }

  signingConfigs {
    create("release") {
      val keystorePath = System.getenv("KEYSTORE_PATH")
      val storePasswordVal = System.getenv("STORE_PASSWORD")
      val keyAliasVal = System.getenv("KEY_ALIAS")
      val keyPasswordVal = System.getenv("KEY_PASSWORD")

      if (!keystorePath.isNullOrBlank() &&
          !storePasswordVal.isNullOrBlank() &&
          !keyAliasVal.isNullOrBlank() &&
          !keyPasswordVal.isNullOrBlank() &&
          file(keystorePath).exists()
      ) {
        storeFile = file(keystorePath)
        storePassword = storePasswordVal
        keyAlias = keyAliasVal
        keyPassword = keyPasswordVal
      }
      // NO FALLBACK TO DEBUG SIGNING OR LOCAL KEYSTORE.
      // Release builds strictly require official release keystore credentials.
    }
  }

  buildTypes {
    release {
      isCrunchPngs = false
      isMinifyEnabled = false
      proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
      signingConfig = signingConfigs.getByName("release")

      buildConfigField("Boolean", "IS_COMMERCIAL_RELEASE", "true")
      buildConfigField("Boolean", "IS_DEVELOPER_DEBUG", "false")
    }
    debug {
      signingConfig = signingConfigs.getByName("debug")

      buildConfigField("Boolean", "IS_COMMERCIAL_RELEASE", "false")
      buildConfigField("Boolean", "IS_DEVELOPER_DEBUG", "true")
    }
  }
  compileOptions {
    sourceCompatibility = JavaVersion.VERSION_11
    targetCompatibility = JavaVersion.VERSION_11
  }
  buildFeatures {
    compose = true
    buildConfig = true
  }
  testOptions { unitTests { isIncludeAndroidResources = true } }
  dependenciesInfo {
    includeInApk = false
    includeInBundle = true
  }
}

// Configure the Secrets Gradle Plugin to use .env and .env.example files
// to match the convention used in Web projects.
secrets {
  propertiesFileName = ".env"
  defaultPropertiesFileName = ".env.example"
  ignoreList.add("FIREBASE_APPCHECK_DEBUG_TOKEN")
}

googleServices { missingGoogleServicesStrategy = MissingGoogleServicesStrategy.WARN }

// Some unused dependencies are commented out below instead of being removed.
// This makes it easy to add them back in the future if needed.
dependencies {
  implementation(platform(libs.androidx.compose.bom))
  implementation(platform(libs.firebase.bom))
  // implementation(libs.accompanist.permissions)
  implementation(libs.androidx.activity.compose)
  // implementation(libs.androidx.camera.camera2)
  // implementation(libs.androidx.camera.core)
  // implementation(libs.androidx.camera.lifecycle)
  // implementation(libs.androidx.camera.view)
  implementation(libs.androidx.compose.material.icons.core)
  implementation(libs.androidx.compose.material.icons.extended)
  implementation(libs.androidx.compose.material3)
  implementation(libs.androidx.biometric)
  implementation(libs.androidx.compose.ui)
  implementation(libs.androidx.compose.ui.graphics)
  implementation(libs.androidx.compose.ui.tooling.preview)
  implementation(libs.androidx.core.ktx)
  // implementation(libs.androidx.datastore.preferences)
  implementation(libs.androidx.lifecycle.runtime.compose)
  implementation(libs.androidx.lifecycle.runtime.ktx)
  implementation(libs.androidx.lifecycle.viewmodel.compose)
  implementation(libs.androidx.navigation.compose)
  implementation(libs.androidx.room.ktx)
  implementation(libs.androidx.room.runtime)
  implementation(libs.androidx.glance)
  implementation(libs.androidx.glance.appwidget)
  implementation(libs.androidx.glance.material3)
  implementation(libs.androidx.work.runtime.ktx)
  implementation(libs.coil.compose)
  implementation(libs.converter.moshi)
  implementation(libs.firebase.ai)
  // Uncomment to use Firestore:
  // implementation(libs.firebase.firestore)

  // Uncomment ALL FOUR of the following dependencies together to use Firebase Auth and Google
  // Sign-In via Credential Manager:
  // implementation(libs.firebase.auth)
  // implementation(libs.androidx.credentials)
  // implementation(libs.androidx.credentials.play.services)
  // implementation(libs.googleid)
  implementation(libs.firebase.appcheck.recaptcha)
  implementation(libs.firebase.appcheck.debug)
  implementation(libs.kotlinx.coroutines.android)
  implementation(libs.kotlinx.coroutines.core)
  implementation(libs.logging.interceptor)
  implementation(libs.moshi.kotlin)
  implementation(libs.okhttp)
  // implementation(libs.play.services.location)
  implementation(libs.retrofit)
  "bazaarImplementation"(libs.poolakey)

  val myketCleanJarFile = layout.buildDirectory.file("myket-cleaned/myket-billing-client-cleaned.jar")
  val cleanMyketBillingJar = tasks.register("cleanMyketBillingJar") {
    notCompatibleWithConfigurationCache("Cleans duplicate classes from Myket AAR at build time")
    outputs.file(myketCleanJarFile)
    doLast {
      val myketConfig = configurations.detachedConfiguration(dependencies.create("com.github.myketstore:myket-billing-client:1.19"))
      val aarFile = myketConfig.files.first { it.name.endsWith(".aar") }
      val outFile = myketCleanJarFile.get().asFile
      outFile.parentFile.mkdirs()

      ZipFile(aarFile).use { aarZip ->
        val classesEntry = aarZip.getEntry("classes.jar") ?: error("classes.jar not found in Myket AAR")
        aarZip.getInputStream(classesEntry).use { classesStream ->
          ZipInputStream(classesStream).use { zipIn ->
            ZipOutputStream(FileOutputStream(outFile)).use { zipOut ->
              var entry: ZipEntry? = zipIn.nextEntry
              while (entry != null) {
                val entryName = entry.name
                if (!entryName.startsWith("com/android/vending/billing/")) {
                  zipOut.putNextEntry(ZipEntry(entryName))
                  zipIn.copyTo(zipOut)
                  zipOut.closeEntry()
                }
                entry = zipIn.nextEntry
              }
            }
          }
        }
      }
    }
  }
  "myketImplementation"(libs.myket.billing)
  testImplementation(libs.androidx.compose.ui.test.junit4)
  testImplementation(libs.androidx.core)
  testImplementation(libs.androidx.junit)
  testImplementation(libs.junit)
  testImplementation(libs.kotlinx.coroutines.test)
  testImplementation(libs.robolectric)
  testImplementation(libs.roborazzi)
  testImplementation(libs.roborazzi.compose)
  testImplementation(libs.roborazzi.junit.rule)
  androidTestImplementation(platform(libs.androidx.compose.bom))
  androidTestImplementation(libs.androidx.compose.ui.test.junit4)
  androidTestImplementation(libs.androidx.espresso.core)
  androidTestImplementation(libs.androidx.junit)
  androidTestImplementation(libs.androidx.runner)
  debugImplementation(libs.androidx.compose.ui.test.manifest)
  debugImplementation(libs.androidx.compose.ui.tooling)
  "ksp"(libs.androidx.room.compiler)
  "ksp"(libs.moshi.kotlin.codegen)
}

gradle.taskGraph.whenReady {
  val isReleaseBuildRequested = allTasks.any { task ->
    task.name.equals("assembleRelease", ignoreCase = true) ||
    task.name.equals("bundleRelease", ignoreCase = true) ||
    task.name.equals("packageRelease", ignoreCase = true) ||
    task.name.equals("packageReleaseBundle", ignoreCase = true)
  }
  if (isReleaseBuildRequested) {
    val keystorePath = System.getenv("KEYSTORE_PATH")
    val storePasswordVal = System.getenv("STORE_PASSWORD")
    val keyAliasVal = System.getenv("KEY_ALIAS")
    val keyPasswordVal = System.getenv("KEY_PASSWORD")

    if (keystorePath.isNullOrBlank() ||
        storePasswordVal.isNullOrBlank() ||
        keyAliasVal.isNullOrBlank() ||
        keyPasswordVal.isNullOrBlank() ||
        !file(keystorePath).exists()
    ) {
      throw GradleException(
        "RELEASE BUILD FAILED: Official Release Keystore configuration is missing or invalid.\n" +
        "Release builds MUST be signed with the official Shift Man Release Keystore.\n" +
        "Required Environment Variables:\n" +
        "- KEYSTORE_PATH (valid file exists: ${!keystorePath.isNullOrBlank() && file(keystorePath).exists()})\n" +
        "- STORE_PASSWORD (set: ${!storePasswordVal.isNullOrBlank()})\n" +
        "- KEY_ALIAS (set: ${!keyAliasVal.isNullOrBlank()})\n" +
        "- KEY_PASSWORD (set: ${!keyPasswordVal.isNullOrBlank()})\n" +
        "Fallback to debug signing or default keystore is strictly prohibited."
      )
    }
  }
}

tasks.register<Copy>("syncBuildOutputsApk") {
  val bazaarApk = layout.buildDirectory.file("outputs/apk/bazaar/debug/app-bazaar-debug.apk")
  from(bazaarApk)
  into(rootProject.file(".build-outputs"))
  rename { "app-debug.apk" }
}

tasks.matching { it.name in listOf("assembleBazaarDebug", "assembleDebug", "assemble") }.configureEach {
  finalizedBy("syncBuildOutputsApk")
}
