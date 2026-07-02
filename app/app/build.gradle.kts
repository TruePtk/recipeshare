// ============================================================
// app/build.gradle.kts — Dependências e configurações do app
// ============================================================

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
}

android {
    namespace = "com.example.recipeshare"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.example.recipeshare"
        minSdk = 24
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    kotlinOptions {
        jvmTarget = "11"
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.constraintlayout)

    // RecyclerView — lista de receitas
    implementation("androidx.recyclerview:recyclerview:1.3.2")

    // CardView — card de cada receita
    implementation("androidx.cardview:cardview:1.0.0")

    // Retrofit — cliente HTTP para consumir a API REST
    implementation("com.squareup.retrofit2:retrofit:2.9.0")

    // Converter Jackson — converte JSON para objetos Kotlin (igual ao professor)
    implementation("com.squareup.retrofit2:converter-jackson:2.9.0")
}
