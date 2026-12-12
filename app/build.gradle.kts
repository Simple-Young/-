plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.atlantz.debugassist"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.atlantz.debugassist"
        minSdk = 24
        targetSdk = 34
        versionCode = 1
        versionName = "0.1.0"
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
        isCoreLibraryDesugaringEnabled = true
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        compose = true
    }

    packaging {
        resources {
            // netty / sshj / bouncycastle bring meta-inf entries that clash
            excludes += setOf(
                "META-INF/INDEX.LIST",
                "META-INF/DEPENDENCIES",
                "META-INF/LICENSE*",
                "META-INF/NOTICE*",
                "META-INF/AL2.0",
                "META-INF/LGPL2.1",
                "META-INF/versions/9/OSGI-INF/MANIFEST.MF",
                // every netty module ships identical copies of these
                "META-INF/io.netty.versions.properties",
                "META-INF/io.netty.versions",
            )
        }
    }

    lint {
        checkReleaseBuilds = false
        abortOnError = false
    }
}

dependencies {
    coreLibraryDesugaring(libs.desugar.jdk.libs)

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.navigation.compose)

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons)
    debugImplementation(libs.androidx.compose.ui.tooling)

    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.androidx.datastore.preferences)

    // SSH
    implementation(libs.sshj)
    implementation(libs.eddsa)
    implementation(libs.bouncycastle)

    // Telnet + TFTP
    implementation(libs.commons.net)

    // HTTP server
    implementation(libs.nanohttpd)

    // MQTT client + broker
    implementation(libs.paho.mqtt)
    implementation(libs.moquette.broker) {
        // Moquette drags in extra slf4j bindings that clash with slf4j-android
        // (duplicate org.slf4j.impl.Static*Binder). We want exactly one binding.
        exclude(group = "org.slf4j", module = "slf4j-reload4j")
        exclude(group = "org.slf4j", module = "slf4j-log4j12")
        exclude(group = "org.slf4j", module = "slf4j-simple")
        exclude(group = "org.slf4j", module = "logback-classic")
        exclude(group = "ch.qos.reload4j", module = "reload4j")
        exclude(group = "log4j", module = "log4j")
    }

    // Logging (must be the only slf4j binding in the dependency tree)
    implementation(libs.slf4j.android)
}
