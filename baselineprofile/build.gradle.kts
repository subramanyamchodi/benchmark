import com.android.build.api.dsl.ManagedVirtualDevice

plugins {
    id("kotlin-android")
    alias(libs.plugins.android.test)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.baselineprofile)
}

android {
    namespace = "com.example.baselineprofile"
    compileSdk = 36

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    kotlinOptions {
        jvmTarget = "11"
    }

    defaultConfig {
        minSdk = 29
        targetSdk = 36

        testInstrumentationRunnerArguments["androidx.benchmark.suppressErrors"] = "EMULATOR"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    testOptions.managedDevices.devices {
        create<ManagedVirtualDevice>("MediumPhoneAPI36.0") {
            device = "Pixel 7"
            apiLevel = 36
            systemImageSource = "aosp"
        }
    }

    targetProjectPath = ":app"


    experimentalProperties["android.experimental.self-instrumenting"] = true

}

// This is the configuration block for the Baseline Profile plugin.
// You can specify to run the generators on a managed devices or connected devices.
baselineProfile {
    useConnectedDevices = false
    managedDevices += "MediumPhoneAPI36.0"
}

dependencies {
    implementation(libs.androidx.junit)
    implementation(libs.androidx.espresso.core)
    implementation(libs.androidx.uiautomator)
    implementation(libs.androidx.benchmark.macro.junit4)
}

androidComponents {
    onVariants { v ->
        val artifactsLoader = v.artifacts.getBuiltArtifactsLoader()
        v.instrumentationRunnerArguments.put(
            "targetAppId",
            v.testedApks.map { artifactsLoader.load(it)?.applicationId }
        )
    }
}