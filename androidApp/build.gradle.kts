import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

val localProperties = Properties().apply {
    val file = rootProject.file("local.properties")
    if (file.exists()) file.inputStream().use { load(it) }
}

fun signingValues(prefix: String) = listOf("STORE_FILE", "STORE_PASSWORD", "KEY_ALIAS", "KEY_PASSWORD")
    .associateWith { localProperties.getProperty("${prefix}_$it")?.trim().orEmpty() }
    .takeIf { values ->
        values.values.all { it.isNotEmpty() } && rootProject.file(values.getValue("STORE_FILE")).exists()
    }

val releaseSigning = signingValues("RELEASE")
val debugSigning = signingValues("DEBUG")

android {
    namespace = "com.bukkubukku"
    compileSdk {
        version = release(libs.versions.android.compileSdk.get().toInt()) {
            minorApiLevel = 1
        }
    }

    defaultConfig {
        applicationId = "com.bukkubukku"
        minSdk = libs.versions.android.minSdk.get().toInt()
        targetSdk = libs.versions.android.targetSdk.get().toInt()
        versionCode = AppVersion.codeOf(
            name = libs.versions.android.versionName.get(),
            build = libs.versions.android.versionBuild.get().toInt(),
        )
        versionName = libs.versions.android.versionName.get()
    }

    signingConfigs {
        releaseSigning?.let { values ->
            create("release") {
                storeFile = rootProject.file(values.getValue("STORE_FILE"))
                storePassword = values.getValue("STORE_PASSWORD")
                keyAlias = values.getValue("KEY_ALIAS")
                keyPassword = values.getValue("KEY_PASSWORD")
            }
        }
        debugSigning?.let { values ->
            getByName("debug") {
                storeFile = rootProject.file(values.getValue("STORE_FILE"))
                storePassword = values.getValue("STORE_PASSWORD")
                keyAlias = values.getValue("KEY_ALIAS")
                keyPassword = values.getValue("KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        debug {
            applicationIdSuffix = ".debug"
        }
        release {
            signingConfig = signingConfigs.findByName("release")
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
        }
    }
    buildFeatures {
        buildConfig = true
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation(projects.shared)
    implementation(libs.androidx.activity.compose)
}
