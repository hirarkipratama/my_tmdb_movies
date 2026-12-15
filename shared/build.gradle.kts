plugins {
    alias(libs.plugins.androidLibrary)
    alias(libs.plugins.jetbrainsKotlinAndroid)
}

android {
    namespace = "me.hirarkipratama.starter.shared"
    compileSdk = 37

    defaultConfig {
        minSdk = 34

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        consumerProguardFiles("consumer-rules.pro")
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
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }
    kotlinOptions {
        jvmTarget = "1.8"
    }

    buildFeatures {
        buildConfig = true
    }

    flavorDimensions += "starterkitAndroid"

    productFlavors {
        create("production") {
            dimension = "starterkitAndroid"
            buildConfigField("String", "BASE_URL", "\"https://ur_base_url\"")
        }

        create("uat") {
            dimension = "starterkitAndroid"
            buildConfigField("String", "BASE_URL", "\"https://ur_base_url\"")
        }

        create("bvt") {
            dimension = "starterkitAndroid"
            buildConfigField("String", "BASE_URL", "\"https://ur_base_url\"")
        }
    }
}

dependencies {
    testImplementation(libs.junit)
    debugImplementation(libs.chucker)
    releaseImplementation(libs.chuckerNoOp)
    api(project(":core"))
}