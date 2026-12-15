plugins {
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.jetbrainsKotlinAndroid)
}

android {
    namespace = "me.hirarkipratama.starter"
    compileSdk = 37

    defaultConfig {
        applicationId = "me.hirarkipratama.starter"
        minSdk = 34
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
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
            applicationIdSuffix = ""
            versionNameSuffix = ""
        }
        create("uat") {
            dimension = "starterkitAndroid"
            applicationIdSuffix = ".uat"
            versionNameSuffix = "-UAT"
        }
        create("bvt") {
            dimension = "starterkitAndroid"
            applicationIdSuffix = ".bvt"
            versionNameSuffix = "-BVT"
        }
    }

}

dependencies {
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    api(project(":shared"))
    api(project(":feature:movies"))

}