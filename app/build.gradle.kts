plugins {
    id("com.android.application")
}

val appId = "com.mangoloads.assistvol"

// VERSIONING
val appVersionName = "1.0.0"
val appVersionCode = 1

// Extract versions from appVersionName
val versionParts = appVersionName.split(".")
val versionMajor = versionParts.getOrNull(0)?.toIntOrNull() ?: 0
val versionMinor = versionParts.getOrNull(1)?.toIntOrNull() ?: 0
val versionPatch = versionParts.getOrNull(2)?.toIntOrNull() ?: 0

// Build number from environment
val versionBuild = System.getenv("GITHUB_RUN_NUMBER")?.toIntOrNull() ?: 1

// SIGNING - Optional (only if available)
val keystorePassword =
    System.getenv("KEYSTORE_PASSWORD") ?: ""

val keyAliasEnv =
    System.getenv("KEY_ALIAS") ?: ""

val keyPasswordEnv =
    System.getenv("KEY_PASSWORD") ?: ""

val hasReleaseSigning =
    keystorePassword.isNotBlank() &&
    keyAliasEnv.isNotBlank() &&
    keyPasswordEnv.isNotBlank()

// TASK - Print app info for CI/CD
tasks.register("printAppInfo") {
    doLast {
        println(
            """
            {
              "applicationId": "$appId",
              "versionMajor": $versionMajor,
              "versionMinor": $versionMinor,
              "versionPatch": $versionPatch,
              "versionBuild": $versionBuild,
              "version": "$appVersionName",
              "versionCode": $appVersionCode
            }
            """.trimIndent()
        )
    }
}

// ANDROID CONFIG
android {

    namespace = appId
    compileSdk = 37
    compileSdkMinor = 2
    ndkVersion = "30.0.16248370"

    defaultConfig {

        applicationId = appId

        minSdk = 29
        targetSdk = 37

        versionCode = appVersionCode
        versionName = appVersionName
    }

    sourceSets {
        getByName("main") {
            res.srcDirs(mutableSetOf("src/main/res", "src/main/res/overlay"))
        }
    }

    dependenciesInfo {
        includeInApk = false
        includeInBundle = false
    }

    signingConfigs {

        create("release") {

            storeFile = file("release.jks")

            storePassword = keystorePassword
            keyAlias = keyAliasEnv
            keyPassword = keyPasswordEnv
        }
    }

    buildTypes {

        debug {

            applicationIdSuffix = ".debug"
            versionNameSuffix = ".$versionBuild-debug"

            resValue(
                "string",
                "app_name",
                "AssistVol Debug"
            )
        }

        release {

            isMinifyEnabled = true
            isShrinkResources = true
            isDebuggable = false
            // Apply signing config only if keystore is available
            if (hasReleaseSigning) {
                signingConfig =
                    signingConfigs.getByName("release")
            } // Else: unsigned release APK without keystore
            proguardFiles(
                getDefaultProguardFile(
                    "proguard-android-optimize.txt"
                ),
                "proguard-rules.pro"
            )
        }
    }

    androidComponents {
        onVariants(selector().withBuildType("release")) { variant ->
            variant.outputs.forEach { output ->
                output.outputFileName.set("AssistVol.apk")
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }
    


    lint {
        abortOnError = true
        disable += setOf("MissingTranslation")
    }


    androidResources {
        generateLocaleConfig = true
    }

    buildFeatures {
        viewBinding = true
        resValues = true
    }

    packaging {
        resources {

            excludes += setOf(
                "/META-INF/{AL2.0,LGPL2.1}",
                "META-INF/gradle/**"
            )
        }
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_21)

    }
}

// DEPENDENCIES
dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.recyclerview)
    implementation(libs.androidx.viewpager2)
    implementation(libs.androidx.preference.ktx)
    implementation(libs.androidx.activity.ktx)
    implementation(libs.androidx.fragment.ktx)
}
