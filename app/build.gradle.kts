plugins {
    alias(libs.plugins.com.android.application)
    alias(libs.plugins.org.jetbrains.kotlin.android)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.kotlin.parcelize)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.com.google.devtools.ksp)
    alias(libs.plugins.hilt)
}

android {
    namespace =libs.versions.appinfo.packagename.get()
    compileSdk = libs.versions.appinfo.compileSdk.get().toInt()

    defaultConfig {
        applicationId =  libs.versions.appinfo.packagename.get()
        minSdk = libs.versions.appinfo.minSdk.get().toInt()
        targetSdk= libs.versions.appinfo.targetSdk.get().toInt()
        versionCode = libs.versions.appinfo.versionCode.get().toInt()
        versionName = libs.versions.appinfo.versionName.get()
        multiDexEnabled = true
        vectorDrawables {
            useSupportLibrary = true
        }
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
        sourceCompatibility = JavaVersion.toVersion(libs.versions.appinfo.jvm.get())
        targetCompatibility = JavaVersion.toVersion(libs.versions.appinfo.jvm.get())
    }
    kotlinOptions {
        jvmTarget = libs.versions.appinfo.jvm.get()
    }
    buildFeatures {
        buildConfig = true
        compose = true
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}
java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(libs.versions.appinfo.jvm.get().toInt()))
    }
}

dependencies {
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)

    //arch : core/ui
    implementation(libs.androidx.core.ktx)

    //arch compose
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    implementation(libs.haze.android)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.coil.compose)
    implementation(libs.coil.network.okhttp)
    
    //arch : room
    implementation(libs.androidx.room.runtime)
    ksp(libs.androidx.room.compiler)
    implementation(libs.androidx.room.ktx)
    testImplementation(libs.androidx.room.testing)

    // network
    implementation(libs.retrofit)
    implementation(libs.converter.gson)
    implementation(libs.gson)
    implementation(libs.okhttp)
    implementation(libs.logging.interceptor)
    implementation (libs.okhttp.urlconnection)
    implementation(libs.jsoup)
    implementation(libs.glide)
    ksp(libs.com.github.bumptech.glide.compiler)


    //arch : lifecycles
    implementation(libs.androidx.lifecycle.runtime.ktx)

    //arch : hilt
    implementation(libs.hilt.android)
    implementation(libs.androidx.hilt.navigation.compose)
    ksp(libs.hilt.compiler)
    ksp(libs.androidx.hilt.compiler)

    //misc: timber logger, charts ui lib
    implementation(libs.timber)
    implementation(libs.mpandroidchart)

}