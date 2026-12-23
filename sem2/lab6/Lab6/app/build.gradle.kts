plugins {
    id("com.android.application")
}

android {
    buildFeatures { buildConfig = true }
    flavorDimensions += "device"
    productFlavors {
        create("phone") {
            dimension = "device"
            buildConfigField("String", "BASE_URL", "\"http://192.168.1.100:8085/\"")
        }
        create("emulator") {
            dimension = "device"
            buildConfigField("String", "BASE_URL", "\"http://10.0.2.2:8085/\"")
        }
    }
    namespace = "com.example.lab6"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.example.lab6"
        minSdk = 27
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("com.google.android.material:material:1.12.0")
    implementation("androidx.recyclerview:recyclerview:1.3.2")
    implementation("com.squareup.retrofit2:retrofit:2.9.0")
    implementation("com.squareup.retrofit2:converter-gson:2.9.0")
}

