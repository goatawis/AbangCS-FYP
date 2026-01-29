import org.jetbrains.compose.desktop.application.dsl.TargetFormat
import org.jetbrains.kotlin.gradle.ExperimentalKotlinGradlePluginApi
import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.targets.js.webpack.KotlinWebpackConfig
import java.util.Properties

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.composeHotReload)
    alias(libs.plugins.sqldelight)
    alias(libs.plugins.kotlinSerialization)
    alias(libs.plugins.googleServices)
}

kotlin {
    androidTarget {
        compilations.all {
            kotlinOptions {
                jvmTarget = "11"
            }
        }
    }

    // Disabled iOS targets - Android-only focus
    // listOf(
    //     iosX64(),
    //     iosArm64(),
    //     iosSimulatorArm64()
    // ).forEach { iosTarget ->
    //     iosTarget.binaries.framework {
    //         baseName = "ComposeApp"
    //         isStatic = true
    //     }
    // }

    // Disabled JVM/Desktop target - Android-only focus
    // jvm()

    // Temporarily disabled WASM target due to DevServer configuration issues
    // @OptIn(ExperimentalWasmDsl::class)
    // wasmJs {
    //     moduleName = "composeApp"
    //     browser {
    //         commonWebpackConfig {
    //             outputFileName = "composeApp.js"
    //         }
    //     }
    //     binaries.executable()
    // }

    sourceSets {
        androidMain.dependencies {
            implementation(compose.preview)
            implementation(libs.androidx.activity.compose)
            implementation(libs.sqldelight.android)
            implementation(libs.ktor.client.android)
            implementation(libs.ktor.client.okhttp)
            implementation("androidx.work:work-runtime-ktx:2.10.5")
            // Lifecycle dependencies for ProcessLifecycleOwner
            implementation("androidx.lifecycle:lifecycle-process:2.8.7")
            // Firebase dependencies
            implementation(enforcedPlatform("com.google.firebase:firebase-bom:33.7.0"))
            implementation("com.google.firebase:firebase-auth-ktx")
            implementation("com.google.android.gms:play-services-auth:21.2.0")
            // Market Intelligence dependencies
            implementation(libs.jsoup)
            implementation(libs.generative.ai.google)
            // Vico Charts
            implementation(libs.vico.compose)
            implementation(libs.vico.compose.m3)
            implementation(libs.vico.core)
            // Gmail SMTP for email notifications
            implementation("com.sun.mail:android-mail:1.6.7")
            implementation("com.sun.mail:android-activation:1.6.7")
        }
        commonMain.dependencies {
            // Koog AI Agent Framework
            implementation(libs.koog.agents)
            implementation(compose.runtime)
            implementation(compose.foundation)
            implementation(compose.material3)
            implementation(compose.ui)
            implementation(compose.components.resources)
            implementation(compose.materialIconsExtended)
            implementation(compose.components.uiToolingPreview)
            implementation(libs.androidx.lifecycle.viewmodelCompose)
            implementation(libs.androidx.lifecycle.runtimeCompose)
            implementation("org.jetbrains.kotlinx:kotlinx-datetime:0.5.0")
            implementation(libs.sqldelight.runtime)
            implementation(libs.sqldelight.coroutines)
            // Ktor dependencies for HTTP client
            implementation(libs.ktor.core)
            implementation(libs.ktor.content.negotiation)
            implementation(libs.ktor.serialization.kotlinx.json)
            implementation(libs.ktor.logging)
            // Kotlin serialization
            implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.6.0")
            // Multiplatform Settings for persistence
            implementation(libs.multiplatform.settings)
            implementation(libs.multiplatform.settings.serialization)
            implementation(libs.multiplatform.settings.noarg)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
            // Coroutine testing
            implementation(libs.kotlinx.coroutines.test)
            // Mocking library
            implementation(libs.mockk.common)
            // Flow testing
            implementation(libs.turbine)
            // Ktor mock engine for API testing
            implementation(libs.ktor.client.mock)
            // SQLDelight in-memory driver for database testing
            implementation(libs.sqldelight.jvm)
        }
        // Disabled JVM/Desktop dependencies - Android-only focus
        // jvmMain.dependencies {
        //     implementation(compose.desktop.currentOs)
        //     implementation(libs.kotlinx.coroutinesSwing)
        //     implementation(libs.sqldelight.jvm)
        //     implementation(libs.ktor.client.jvm)
        // }
        // Disabled iOS dependencies - Android-only focus
        // iosMain.dependencies {
        //     implementation(libs.sqldelight.native)
        //     implementation(libs.ktor.client.ios)
        // }
    }
}

android {
    namespace = "org.example.mykmpapp"
    compileSdk = libs.versions.android.compileSdk.get().toInt()

    // Load local.properties for API keys
    val localProperties = Properties()
    val localPropertiesFile = rootProject.file("local.properties")
    if (localPropertiesFile.exists()) {
        localPropertiesFile.inputStream().use { localProperties.load(it) }
    }

    defaultConfig {
        applicationId = "org.example.mykmpapp"
        minSdk = libs.versions.android.minSdk.get().toInt()
        targetSdk = libs.versions.android.targetSdk.get().toInt()
        versionCode = 1
        versionName = "1.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        // Add BuildConfig fields for API keys
        buildConfigField(
            "String",
            "DEEPSEEK_API_KEY",
            "\"${localProperties.getProperty("deepseek.api.key", "")}\""
        )
        buildConfigField(
            "String",
            "GMAIL_SMTP_USERNAME",
            "\"${localProperties.getProperty("gmail.smtp.username", "")}\""
        )
        buildConfigField(
            "String",
            "GMAIL_SMTP_APP_PASSWORD",
            "\"${localProperties.getProperty("gmail.smtp.app.password", "")}\""
        )
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
            excludes += "/META-INF/INDEX.LIST"  // Exclude duplicate netty index files
            excludes += "/META-INF/DEPENDENCIES"  // Exclude duplicate Apache HttpComponents files
            excludes += "/META-INF/NOTICE.md"  // Exclude duplicate JavaMail notice files
            excludes += "/META-INF/LICENSE.md"  // Exclude duplicate JavaMail license files
            // Merge duplicate Netty version files from Koog dependencies
            merges += "META-INF/io.netty.versions.properties"
        }
    }
    buildTypes {
        getByName("release") {
            isMinifyEnabled = false
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        buildConfig = true
    }
}

dependencies {
    debugImplementation(compose.uiTooling)
    // Android UI testing
    androidTestImplementation(libs.androidx.testExt.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.compose.ui.test.junit4)
    debugImplementation(libs.compose.ui.test.manifest)
    implementation(libs.core.splashscreen)
}

// Disabled Desktop configuration - Android-only focus
// compose.desktop {
//     application {
//         mainClass = "org.example.mykmpapp.MainKt"
//
//         nativeDistributions {
//             targetFormats(TargetFormat.Dmg, TargetFormat.Msi, TargetFormat.Deb)
//             packageName = "org.example.mykmpapp"
//             packageVersion = "1.0.0"
//         }
//     }
// }

sqldelight {
    databases {
        create("ChatDatabase") {
            packageName.set("org.example.mykmpapp.database")
            generateAsync.set(false)
        }
    }
}
