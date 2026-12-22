plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
}

android {
    namespace = "io.github.ton06.caderno"
    compileSdk {
        // O Compose BOM 2026.12 exige a API 37.1 ou mais nova.
        version = release(37) { minorApiLevel = 2 }
    }

    defaultConfig {
        applicationId = "io.github.ton06.caderno"
        minSdk = 26
        targetSdk = 37
        // Na publicação, vêm da tag (scripts/versao.sh); no build local, os padrões.
        versionCode = providers.gradleProperty("caderno.codigo").orNull?.toInt() ?: 1
        versionName = providers.gradleProperty("caderno.versao").orNull ?: "0.1.0"
    }

    // Assinatura da publicação (spec 09): só pelo ambiente, nunca no git.
    // Sem as variáveis, o release local sai sem assinatura.
    val chave = providers.environmentVariable("CADERNO_ASSINATURA_ARQUIVO").orNull?.takeIf { it.isNotBlank() }
    signingConfigs {
        if (chave != null) {
            create("publicacao") {
                storeFile = rootProject.file(chave)
                storeType = "pkcs12"
                storePassword = providers.environmentVariable("CADERNO_ASSINATURA_SENHA").get()
                keyAlias = providers.environmentVariable("CADERNO_ASSINATURA_ALIAS").get()
                keyPassword = storePassword // PKCS12: uma senha só
            }
        }
    }

    buildTypes {
        release {
            signingConfig = signingConfigs.findByName("publicacao")
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    testOptions {
        unitTests.isIncludeAndroidResources = true
    }

    lint {
        warningsAsErrors = false
        abortOnError = true
    }
}

ksp {
    arg("room.schemaLocation", "$projectDir/schemas")
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.compose.bom))
    implementation(libs.compose.material3)
    implementation(libs.compose.ui.tooling.preview)
    debugImplementation(libs.compose.ui.tooling)

    implementation(libs.room.runtime)
    implementation(libs.room.ktx)
    ksp(libs.room.compiler)
    implementation(libs.lifecycle.viewmodel.compose)
    implementation(libs.lifecycle.runtime.compose)
    implementation(libs.coroutines.android)
    implementation(libs.work.runtime)
    implementation(libs.okhttp)

    testImplementation(libs.junit)
    testImplementation(libs.coroutines.test)
    testImplementation(libs.org.json)
    testImplementation(libs.work.testing)
    testImplementation(libs.robolectric)
    testImplementation(libs.androidx.test.core)
    testImplementation(platform(libs.compose.bom))
    testImplementation(libs.compose.ui.test.junit4)
    debugImplementation(libs.compose.ui.test.manifest)
}
