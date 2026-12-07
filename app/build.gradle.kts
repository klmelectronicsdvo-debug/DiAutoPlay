plugins {
    alias(libs.plugins.android.application)
}

val appId: String = providers.gradleProperty("appId").getOrElse("app.diautoplay")

// Optional local-only input (same mechanism DiPlay uses): a folder holding offline-mfi/identity.pk8
// and offline-mfi/certificate.p7b. Ordinary source/CI builds contain no accessory identity.
val localAuthenticationAssets = providers.environmentVariable("DIPLAY_AUTH_ASSETS_DIR")
    .orNull?.let { file(it).canonicalFile }

android {
    namespace = "app.diautoplay"
    compileSdk { version = release(37) }

    defaultConfig {
        applicationId = appId
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"
        ndk {
            abiFilters += listOf("arm64-v8a", "armeabi-v7a")
        }
    }

    localAuthenticationAssets?.let { sourceSets.getByName("main").assets.srcDir(it) }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    packaging {
        resources {
            excludes += listOf(
                "META-INF/DEPENDENCIES", "META-INF/INDEX.LIST", "META-INF/LICENSE", "META-INF/LICENSE.txt",
                "META-INF/license.txt", "META-INF/NOTICE", "META-INF/NOTICE.txt", "META-INF/notice.txt",
                "META-INF/ASL2.0", "META-INF/AL2.0", "META-INF/LGPL2.1",
                "META-INF/versions/9/OSGI-INF/MANIFEST.MF",
            )
        }
    }
}

dependencies {
    implementation(project(":diauto"))
    implementation(project(":mobile"))
}
