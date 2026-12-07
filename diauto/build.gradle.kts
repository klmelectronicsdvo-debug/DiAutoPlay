// DiAuto (Open Headunit fork) turned into a library so it can live inside the merged app.
plugins {
    id("com.android.library")
}

val appId: String = providers.gradleProperty("appId").getOrElse("app.diautoplay")

android {
    namespace = "com.andrerinas.openheadunit"
    compileSdk { version = release(37) }
    ndkVersion = "28.2.13676358"

    buildFeatures {
        buildConfig = true
        aidl = true // needed for shizuku
    }

    externalNativeBuild {
        cmake {
            path = file("src/main/cpp/CMakeLists.txt")
            version = "3.22.1"
        }
    }

    defaultConfig {
        minSdk = 24
        // These used to be generated for the app module; DiAuto code reads them.
        buildConfigField("String", "APPLICATION_ID", "\"$appId\"")
        buildConfigField("int", "VERSION_CODE", "112")
        buildConfigField("String", "VERSION_NAME", "\"0.3.12\"")
        buildConfigField("String", "AVAILABLE_LOCALES", "\"ar,cs,de,es,es-rES,hu,it,ja,ka,ko,nl,pl,pt-rBR,ro,ru,tr,uk,vi,zh-rCN,zh-rTW\"")
        consumerProguardFiles("consumer-rules.pro")
        externalNativeBuild {
            cmake {
                cppFlags("")
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation(project(":contract"))

    implementation("org.conscrypt:conscrypt-android:2.6.1")
    implementation("com.google.protobuf:protobuf-java:3.25.1")
    implementation("androidx.activity:activity-ktx:1.8.2")
    implementation("androidx.fragment:fragment-ktx:1.6.2")
    implementation("androidx.media:media:1.6.0")
    implementation("androidx.recyclerview:recyclerview:1.3.2")
    implementation("com.google.android.material:material:1.10.0")
    implementation("androidx.appcompat:appcompat:1.6.1")
    implementation("androidx.startup:startup-runtime:1.1.1")
    implementation("com.google.android.gms:play-services-nearby:19.3.0")
    implementation("androidx.lifecycle:lifecycle-extensions:2.2.0")
    implementation("androidx.core:core-ktx:1.12.0")
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.6.2")
    implementation("androidx.multidex:multidex:2.0.1")
    implementation("androidx.navigation:navigation-fragment-ktx:2.3.5")
    implementation("androidx.navigation:navigation-ui-ktx:2.3.5")
    implementation("com.linkedin.dexmaker:dexmaker:2.28.3")
    implementation("com.github.bumptech.glide:glide:4.16.0")
    implementation("com.google.zxing:core:3.5.3")
    implementation("dev.rikka.shizuku:api:13.1.5")
    implementation("dev.rikka.shizuku:provider:13.1.5")
    implementation("com.github.topjohnwu.libsu:core:6.0.0")
}
