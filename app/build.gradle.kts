import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
}

// URL del backend desplegado (HTTPS): `api.url` de gradle.properties, que sí se sube a Git.
// Para probar contra tu backend local, en local.properties (no se sube a Git):
//   api.use.local=true
//   api.host.device=192.168.137.32   (IP del equipo; el emulador usa 10.0.2.2)
//   api.port=3000                    (opcional, por defecto 3000)
// Sin `api.use.local=true` el debug usa la URL desplegada. El release siempre la usa.
val localProps = Properties().apply {
    rootProject.file("local.properties").takeIf { it.exists() }?.inputStream()?.use(::load)
}
fun String.normalizedBaseUrl() = trim().trimEnd('/') + "/"
val remoteUrl: String = (providers.gradleProperty("api.url").orNull ?: "").normalizedBaseUrl()
val useLocal: Boolean = localProps.getProperty("api.use.local")?.trim().equals("true", ignoreCase = true)
val emulatorHost = "10.0.2.2"
val deviceHost: String = localProps.getProperty("api.host.device")?.trim().orEmpty().ifEmpty { emulatorHost }
val apiPort: String = localProps.getProperty("api.port")?.trim().orEmpty().ifEmpty { "3000" }

/** Genera network_security_config.xml (solo debug) con HTTP permitido únicamente hacia los hosts del backend local. */
abstract class GenerateDebugNetworkConfig : DefaultTask() {
    @get:Input
    abstract val hosts: ListProperty<String>

    @get:OutputDirectory
    abstract val outputDir: DirectoryProperty

    @TaskAction
    fun generate() {
        val xmlDir = outputDir.get().asFile.resolve("xml").apply { mkdirs() }
        val domains = hosts.get().distinct().joinToString(separator = System.lineSeparator()) {
            "        <domain includeSubdomains=\"false\">$it</domain>"
        }
        val domainConfig = if (domains.isEmpty()) "" else """    <domain-config cleartextTrafficPermitted="true">
$domains
    </domain-config>
"""
        xmlDir.resolve("network_security_config.xml").writeText(
            """<?xml version="1.0" encoding="utf-8"?>
<network-security-config>
    <base-config cleartextTrafficPermitted="false" />
$domainConfig</network-security-config>
""",
        )
    }
}

androidComponents {
    onVariants(selector().withBuildType("debug")) { variant ->
        val task = tasks.register<GenerateDebugNetworkConfig>("generate${variant.name.replaceFirstChar { it.uppercase() }}NetworkConfig") {
            hosts.set(if (useLocal) listOf(emulatorHost, deviceHost) else emptyList())
        }
        variant.sources.res?.addGeneratedSourceDirectory(task, GenerateDebugNetworkConfig::outputDir)
    }
}

android {
    namespace = "com.agrosoft.app"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.agrosoft.app"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        debug {
            // Con api.use.local=true la app elige en ejecución emulador (10.0.2.2) o celular (ver core/network/ApiBaseUrl.kt).
            val emulatorUrl = if (useLocal) "http://$emulatorHost:$apiPort/" else remoteUrl
            val deviceUrl = if (useLocal) "http://$deviceHost:$apiPort/" else remoteUrl
            buildConfigField("String", "API_BASE_URL_EMULATOR", "\"$emulatorUrl\"")
            buildConfigField("String", "API_BASE_URL_DEVICE", "\"$deviceUrl\"")
        }
        release {
            buildConfigField("String", "API_BASE_URL_EMULATOR", "\"$remoteUrl\"")
            buildConfigField("String", "API_BASE_URL_DEVICE", "\"$remoteUrl\"")
            optimization {
                enable = true
                packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)
    implementation(libs.androidx.work.runtime.ktx)
    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.serialization)
    implementation(libs.okhttp)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.kotlinx.coroutines.android)
    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.okhttp.mockwebserver)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}