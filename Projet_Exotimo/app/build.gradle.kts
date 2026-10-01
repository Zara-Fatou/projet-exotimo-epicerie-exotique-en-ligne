plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.exotimo.app"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.exotimo.app"
        minSdk = 24
        targetSdk = 35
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
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    buildFeatures {
        viewBinding = true
    }
}

tasks.register("removeBom") {
    doFirst {
        fileTree("src").forEach { file ->
            if (file.isFile && file.extension == "java") {
                val text = file.readText(Charsets.UTF_8)
                if (text.startsWith("\uFEFF")) {
                    file.writeText(text.removePrefix("\uFEFF"), Charsets.UTF_8)
                }
            }
        }
    }
}

project.afterEvaluate {
    tasks.findByName("preBuild")?.dependsOn("removeBom")
}

dependencies {
    implementation(libs.activity.ktx)
    implementation(libs.appcompat)
    implementation(libs.constraintlayout)
    implementation(libs.material)
    implementation("androidx.recyclerview:recyclerview:1.3.2")
    testImplementation(libs.junit)
    androidTestImplementation(libs.espresso.core)
    androidTestImplementation(libs.ext.junit)
}
