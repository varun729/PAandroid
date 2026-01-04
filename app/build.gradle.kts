import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
}

val appProps = Properties()
val appPropertiesFile = File(rootProject.rootDir,"paandroid.properties")
if (appPropertiesFile.exists() && appPropertiesFile.isFile) {
    appPropertiesFile.inputStream().use {
        appProps.load(it)
    }
}

android {
    namespace = "net.vagrawal.android.paandroid"
    compileSdk {
        version = release(36)
    }

    defaultConfig {
        applicationId = "net.vagrawal.android.paandroid"
        minSdk = 33
        targetSdk = 36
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
            buildConfigField("String", "OPENROUTER_API_KEY", appProps.getProperty("OPENROUTER_API_KEY"))
        }
        debug {
            buildConfigField("String", "OPENROUTER_API_KEY", appProps.getProperty("OPENROUTER_API_KEY"))
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    kotlinOptions {
        jvmTarget = "11"
    }
    buildFeatures {
        viewBinding = true
        buildConfig = true
    }
    packaging {
        resources {
            excludes += "META-INF/INDEX.LIST"
            excludes += "META-INF/io.netty.versions.properties"
            excludes += "META-INF/DEPENDENCIES"
        }
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.navigation.fragment.ktx)
    implementation(libs.androidx.navigation.ui.ktx)
    implementation(libs.koog.agents)
    // implementation("org.jetbrains.koog:koog-core:0.0.1")
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    // For ActivityScenario in instrumented tests
    androidTestImplementation("androidx.test:core:1.6.1")
    androidTestImplementation("androidx.test:rules:1.6.1")
    testImplementation("org.json:json:20240303")
}