plugins {
        alias(libs.plugins.android.application)
        alias(libs.plugins.kotlin.android)
        id("com.google.gms.google-services")

}

android {
    namespace = "com.blockdenotas.notebites"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.blockdenotas.notebites"
        minSdk = 23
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

    // Si usas el sistema de versiones 'libs', usa solo esta línea:
    implementation(libs.androidx.preference.ktx)
    implementation(libs.androidx.preference)

    // Si quieres especificar la versión directamente (alternativa):
    // implementation "androidx.preference:preference-ktx:1.2.1"

    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    implementation(platform("com.google.firebase:firebase-bom:32.7.0"))

    // 2. Firebase Authentication (Para Login y Registro)
    implementation("com.google.firebase:firebase-auth-ktx")

    // 3. Firebase Realtime Database (Para guardar Notas y Recetas)
    implementation("com.google.firebase:firebase-database-ktx")

    // Retrofit (Cliente HTTP)
    implementation("com.squareup.retrofit2:retrofit:2.9.0")

    // Convertidor Gson (Para convertir JSON a objetos Kotlin)
    implementation("com.squareup.retrofit2:converter-gson:2.9.0")

    // Corrutinas (Necesario para hacer llamadas asíncronas con Retrofit)
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3")
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.7.0")

    // **AÑADE ESTA LÍNEA** si no existe
    implementation("org.jetbrains.kotlin:kotlin-reflect")

    // Verifica que Retrofit y Gson están presentes:
    implementation("com.squareup.retrofit2:retrofit:2.9.0")
    implementation("com.squareup.retrofit2:converter-gson:2.9.0")
}