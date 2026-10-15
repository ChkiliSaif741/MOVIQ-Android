plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    id("com.google.devtools.ksp")
}

android {
    namespace = "tn.esprit.MOVIQ"
    compileSdk = 36

    defaultConfig {
        applicationId = "tn.esprit.MOVIQ"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        // Portfolio demo build: ./gradlew assembleDebug -Pdemo=true serves bundled mock data instead of the live API.
        val demo = (project.findProperty("demo") as String?) == "true"
        buildConfigField("boolean", "DEMO_MODE", demo.toString())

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
    buildFeatures {
        compose = true
        viewBinding = true
        buildConfig = true
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)

    //Navigation Dependency
    implementation(libs.androidx.navigation.compose)

    //ROOM Dependency
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.ui)
    implementation(libs.androidx.compose.animation.core)
    implementation(libs.androidx.compose.animation)
    implementation(libs.androidx.compose.foundation.layout)
    implementation(libs.androidx.compose.foundation)
    implementation(libs.androidx.foundation)
    implementation(libs.androidx.compose.ui.text)
    implementation(libs.androidx.animation.core)
    implementation(libs.androidx.animation)
    ksp(libs.androidx.room.compiler)
    
    // Fragment KTX for viewModels() delegate
    implementation("androidx.fragment:fragment-ktx:1.8.5")
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.8.7")

    //KTOR Dependency
    implementation(libs.ktor.client.core)
    implementation(libs.ktor.client.cio)
    implementation("io.ktor:ktor-client-mock:3.3.1") // serves bundled JSON in demo builds
    implementation(libs.ktor.client.content.negotiation)
    implementation("io.ktor:ktor-client-auth:3.3.1")
    implementation(libs.ktor.serialization.gson)

    // Socket.IO for real-time AI character chat
    implementation("io.socket:socket.io-client:2.1.0") {
        exclude(group = "org.json", module = "json")
    }

    // Security
    implementation("androidx.security:security-crypto:1.1.0-alpha06")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3")

    testImplementation(libs.junit)
    testImplementation("org.jetbrains.kotlin:kotlin-reflect:2.2.21")
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    implementation("androidx.compose.material:material-icons-extended:1.7.8")

    implementation("com.airbnb.android:lottie-compose:6.3.0")
    
    // Accompanist Pager for IntroOnboarding
    implementation("com.google.accompanist:accompanist-pager:0.34.0")
    implementation("com.google.accompanist:accompanist-pager-indicators:0.34.0")

    implementation("io.ktor:ktor-client-content-negotiation:3.3.1")
    implementation("io.ktor:ktor-serialization-kotlinx-json:3.3.1")


    // Chrome Custom Tabs for OAuth
    implementation("androidx.browser:browser:1.8.0")

    val media3_version = "1.4.0" // You can check for the latest version

    // For media playback using ExoPlayer
    implementation("androidx.media3:media3-exoplayer:$media3_version")

    // For UI components like PlayerView
    implementation("androidx.media3:media3-ui:$media3_version")

    // For DASH playback support (optional)
    implementation("androidx.media3:media3-exoplayer-dash:$media3_version")

    // For HLS playback support (optional)
    implementation("androidx.media3:media3-exoplayer-hls:$media3_version")

    // Coil for image loading
    implementation("io.coil-kt:coil-compose:2.5.0")
    implementation("io.coil-kt:coil-gif:2.5.0")
    
    // Accompanist Pager for swipeable pages
    implementation("com.google.accompanist:accompanist-pager:0.32.0")
    implementation("com.google.accompanist:accompanist-pager-indicators:0.32.0")
    
    // Accompanist FlowLayout for hashtags
    implementation("com.google.accompanist:accompanist-flowlayout:0.32.0")

    // Jetpack Compose Coil integration (for loading network images)
    implementation("io.coil-kt:coil-compose:2.7.0")
    implementation("io.coil-kt:coil-gif:2.7.0")
    
    implementation("com.pierfrancescosoffritti.androidyoutubeplayer:core:13.0.0")
    
    // Material Design Components
    implementation("com.google.android.material:material:1.11.0")
    
    // ConstraintLayout
    implementation("androidx.constraintlayout:constraintlayout:2.1.4")
    
    // MPAndroidChart for graphs
    implementation("com.github.PhilJay:MPAndroidChart:v3.1.0")
    
    // CardView
    implementation("androidx.cardview:cardview:1.0.0")
    
    // RecyclerView
    implementation("androidx.recyclerview:recyclerview:1.3.2")

    // QR Code Scanner (GMS)
    implementation("com.google.android.gms:play-services-code-scanner:16.1.0")
}