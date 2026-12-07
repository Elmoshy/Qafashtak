import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

val versionProps = Properties().apply {
    val file = rootProject.file("version.properties")
    if (file.exists()) file.inputStream().use { load(it) }
}

android {
    namespace = "com.qafashtak"
    compileSdk = 34
    defaultConfig {
        applicationId = "com.qafashtak"
        minSdk = 24
        targetSdk = 34
        versionCode = (versionProps.getProperty("VERSION_CODE") ?: "14").toInt()
        versionName = versionProps.getProperty("VERSION_NAME") ?: "1.0.14"
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    // The release key never lives in the repo. GitHub Actions decodes it from
    // QAFASHTAK_KEYSTORE_B64 into a temp file and passes the path + passwords in
    // through environment variables. A release build with no key fails on purpose
    // so we never publish a debug-signed APK again.
    signingConfigs {
        create("release") {
            val path = System.getenv("QAFASHTAK_KEYSTORE")
            if (path != null && file(path).exists()) {
                storeFile = file(path)
                storePassword = System.getenv("QAFASHTAK_STORE_PASSWORD")
                keyAlias = System.getenv("QAFASHTAK_KEY_ALIAS")
                keyPassword = System.getenv("QAFASHTAK_KEY_PASSWORD")
            }
        }
    }
    buildTypes {
        release {
            val release = signingConfigs.getByName("release")
            val isReleaseTask = gradle.startParameter.taskNames.any { it.contains("Release", ignoreCase = true) }
            signingConfig = if (release.storeFile != null) {
                release
            } else if (isReleaseTask) {
                throw GradleException(
                    "Release signing key is not configured. Set QAFASHTAK_KEYSTORE, " +
                        "QAFASHTAK_STORE_PASSWORD, QAFASHTAK_KEY_ALIAS and QAFASHTAK_KEY_PASSWORD."
                )
            } else {
                signingConfigs.getByName("debug")
            }
        }
    }
    kotlinOptions { jvmTarget = "17" }
    buildFeatures { compose = true }
    composeOptions { kotlinCompilerExtensionVersion = "1.5.14" }
}
dependencies {
    implementation(platform("androidx.compose:compose-bom:2024.06.00"))
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.activity:activity-compose:1.9.0")
    implementation("androidx.core:core-ktx:1.13.1")
}
