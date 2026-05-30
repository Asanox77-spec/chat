// build.gradle (Module: app)
plugins {
    alias(libs.plugins.androidApp)
    alias(libs.plugins.googleServices)
}

android {
    namespace = "com.example.chat"
    compileSdk = 36
    defaultConfig {
        applicationId = "com.example.chatmobile"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"
    }
    buildFeatures {
        viewBinding = true  // Active ViewBinding pour éviter les findViewById
    }
}

dependencies {
    implementation(libs.androidx.activity.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.constraintlayout)
    // Firebase Authentication (connexion/inscription)
    implementation(libs.firebase.auth)
    // Firebase Realtime Database (messages + présence en ligne)
    implementation(libs.firebase.database)
    // UI Material Design
    implementation(libs.material)
    implementation("androidx.recyclerview:recyclerview:1.3.2")
    implementation("androidx.cardview:cardview:1.0.0")
    implementation("de.hdodenhof:circleimageview:3.1.0") // Images circulaires
}
