plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.mark.pocketcounter"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.mark.pocketcounter"
        minSdk = 23
        targetSdk = 35
        versionCode = 4
        versionName = "1.3"
    }

    signingConfigs {
        create("stable") {
            val keystorePath = System.getenv("ANDROID_SIGNING_KEYSTORE_PATH")
                ?: throw GradleException("ANDROID_SIGNING_KEYSTORE_PATH is not set")
            val keystorePassword = System.getenv("ANDROID_SIGNING_STORE_PASSWORD")
                ?: throw GradleException("ANDROID_SIGNING_STORE_PASSWORD is not set")

            storeFile = file(keystorePath)
            storePassword = keystorePassword
            keyAlias = "pocketcounter"
            keyPassword = keystorePassword
            storeType = "JKS"
        }
    }

    buildTypes {
        getByName("debug") {
            signingConfig = signingConfigs.getByName("stable")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }
}
