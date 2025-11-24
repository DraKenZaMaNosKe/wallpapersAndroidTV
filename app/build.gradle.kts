plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.blackhole.glowtv"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.blackhole.glowtv"
        minSdk = 24
        targetSdk = 35
        versionCode = 1
        versionName = "1.0.0"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

configurations.all {
    resolutionStrategy {
        // Forzar versión única de Kotlin stdlib
        force("org.jetbrains.kotlin:kotlin-stdlib:1.9.22")
        force("org.jetbrains.kotlin:kotlin-stdlib-jdk7:1.9.22")
        force("org.jetbrains.kotlin:kotlin-stdlib-jdk8:1.9.22")
    }
}

dependencies {
    implementation(libs.androidx.leanback)
    implementation(libs.androidx.appcompat)
    // Removido core-ktx para evitar conflictos de Kotlin en proyecto Java puro
}
