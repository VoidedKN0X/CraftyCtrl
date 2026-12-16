import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
}

// Release signing. On GitHub Actions the build job has no signing key at all: it sets
// UNSIGNED_RELEASE=true and gets app-release-unsigned.apk, which a separate job signs with apksigner
// (see .github/workflows/build.yml). An unsigned APK cannot be installed, so nothing unsigned can ship.
// A key from environment variables (CRAFTY_KEYSTORE_PATH, CRAFTY_KEYSTORE_PASSWORD, CRAFTY_KEY_ALIAS,
// CRAFTY_KEY_PASSWORD) or keystore.properties (local) still works. Without either, local release
// builds fall back to the debug key so they still install; on CI a build that has neither a key nor
// UNSIGNED_RELEASE=true fails instead of publishing a debug-signed APK.
val keystoreProps = Properties().apply {
    val f = rootProject.file("keystore.properties")
    if (f.exists()) f.inputStream().use { load(it) }
}

fun signingValue(env: String, prop: String): String? =
    System.getenv(env)?.takeIf { it.isNotBlank() } ?: keystoreProps.getProperty(prop)

val releaseStorePath = signingValue("CRAFTY_KEYSTORE_PATH", "storeFile")
val onCi = System.getenv("CI") == "true" || System.getenv("GITHUB_ACTIONS") == "true"
// Set by the CodeQL and verification-metadata workflows, which build but never publish.
val allowDebugSigning = System.getenv("CRAFTY_ALLOW_DEBUG_SIGNING") == "true"
val unsignedRelease = System.getenv("UNSIGNED_RELEASE") == "true"

android {
    namespace = "com.vknxworks.craftyctrl"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.vknxworks.craftyctrl"
        minSdk = 35
        targetSdk = 36
        versionCode = 82
        versionName = "2.22.2"
        // 64-bit ARM phones only (arm64-v8a), like every Ctrl app.
        ndk { abiFilters += listOf("arm64-v8a") }
    }

    signingConfigs {
        create("release") {
            releaseStorePath?.let { path ->
                storeFile = file(path)
                storePassword = signingValue("CRAFTY_KEYSTORE_PASSWORD", "storePassword")
                keyAlias = signingValue("CRAFTY_KEY_ALIAS", "keyAlias")
                keyPassword = signingValue("CRAFTY_KEY_PASSWORD", "keyPassword")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
            signingConfig = if (unsignedRelease) {
                // Asked for explicitly: no signing here at all, the output is app-release-unsigned.apk.
                null
            } else if (releaseStorePath != null) {
                signingConfigs.getByName("release")
            } else if (onCi && !allowDebugSigning) {
                throw GradleException(
                    "Release signing key is missing on CI (CRAFTY_KEYSTORE_PATH) and UNSIGNED_RELEASE=true " +
                        "is not set. Refusing to sign the release with the debug key.",
                )
            } else {
                signingConfigs.getByName("debug")
            }
        }
        // Debug builds install next to the released app (for testing on a phone that has it); release is unchanged.
        debug {
            applicationIdSuffix = ".debug"
            versionNameSuffix = "-debug"
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }

    // F-Droid: no dependency-info block in the APK.
    dependenciesInfo {
        includeInApk = false
        includeInBundle = false
    }
}

kotlin {
    jvmToolchain(17)
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2026.09.00")
    implementation(composeBom)

    implementation("androidx.core:core-ktx:1.18.0")
    implementation("androidx.activity:activity-compose:1.13.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.10.0")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.10.0")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.10.0")
    implementation("androidx.navigation:navigation-compose:2.9.8")
    implementation("androidx.fragment:fragment-ktx:1.8.6")
    implementation("androidx.biometric:biometric:1.2.0-alpha05")

    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended:1.7.8")
    debugImplementation("androidx.compose.ui:ui-tooling")

    // Backdrop blur behind the floating tab bar, as in the other Ctrl apps.
    implementation("dev.chrisbanes.haze:haze:1.6.0")

    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.13.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.11.0")
}
