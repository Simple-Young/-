import java.io.ByteArrayOutputStream
import java.io.File
import java.util.Properties
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}

// release 签名：密钥库与口令不进仓库。属性文件（storeFile/storePassword/keyAlias/keyPassword）
// 的路径取环境变量 DEBUG_ASSIST_SIGNING，未设置时用
// ~/.config/debug-assist/signing/release-signing.properties；文件不存在则输出未签名包。
val releaseSigningFile = System.getenv("DEBUG_ASSIST_SIGNING")?.takeIf { it.isNotBlank() }?.let { File(it) }
    ?: File(System.getProperty("user.home"), ".config/debug-assist/signing/release-signing.properties")

android {
    namespace = "com.atlantz.debugassist"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.atlantz.debugassist"
        minSdk = 24
        targetSdk = 34
        versionCode = 4
        versionName = "0.2.2"

        // 构建时写入 git commit 短哈希（关于页显示 + 检查更新比对）
        val gitHash = try {
            val out = ByteArrayOutputStream()
            exec {
                commandLine("git", "rev-parse", "--short", "HEAD")
                standardOutput = out
            }
            out.toString().trim()
        } catch (e: Exception) { "unknown" }
        buildConfigField("String", "GIT_HASH", "\"$gitHash\"")
    }

    signingConfigs {
        if (releaseSigningFile.exists()) {
            create("release") {
                val props = Properties().apply { releaseSigningFile.inputStream().use { load(it) } }
                storeFile = File(props.getProperty("storeFile"))
                storePassword = props.getProperty("storePassword")
                keyAlias = props.getProperty("keyAlias")
                keyPassword = props.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            signingConfig = signingConfigs.findByName("release")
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
        buildConfig = true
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

    // MQTT client
    implementation(libs.paho.mqtt)

    // Logging (must be the only slf4j binding in the dependency tree)
    implementation(libs.slf4j.android)

    // JVM 单元测试：android.jar 里的 org.json 只是桩，需要真实实现
    testImplementation(libs.junit)
    testImplementation(libs.org.json)
}
