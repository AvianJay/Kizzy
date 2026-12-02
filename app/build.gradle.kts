@file:Suppress("UnstableApiUsage")

import java.util.zip.ZipFile

plugins {
    id("kizzy.android.application")
    id("kizzy.android.application.compose")
    id("kizzy.android.hilt")
}

val discordSdk = file("libs/discord_partner_sdk.aar")
val hasDiscordSdk = discordSdk.isFile
if (!hasDiscordSdk && providers.gradleProperty("requireDiscordSdk").orNull == "true") {
    error("Discord Social SDK is required. Put discord_partner_sdk.aar in app/libs.")
}
val discordAbis = if (hasDiscordSdk) ZipFile(discordSdk).use { aar ->
    val abiDirectory = Regex("prefab/modules/discord_partner_sdk/libs/android\\.([^/]+)/abi\\.json")
    aar.entries().asSequence().mapNotNull { abiDirectory.matchEntire(it.name)?.groupValues?.get(1) }.toSet()
        .also { require(it.isNotEmpty()) { "The Discord AAR has no discord_partner_sdk Prefab ABI metadata." } }
} else emptySet()

android {
    namespace = "com.my.kizzy"

    defaultConfig {
        applicationId = "com.my.kizzy"
        versionCode = libs.versions.version.code.get().toInt()
        versionName = libs.versions.version.name.get()
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables {
            useSupportLibrary = true
        }
    }
    sourceSets.getByName("main").java.srcDir(if (hasDiscordSdk) "src/discordSdk/kotlin" else "src/noDiscordSdk/kotlin")
    if (hasDiscordSdk) {
        buildFeatures.prefab = true
        ndkVersion = "28.2.13676358"
        defaultConfig {
            ndk.abiFilters.addAll(discordAbis)
            externalNativeBuild.cmake.arguments.add("-DANDROID_STL=c++_shared")
        }
        externalNativeBuild.cmake {
            path = file("src/discordSdk/cpp/CMakeLists.txt")
            version = "3.22.1"
        }
        packaging.jniLibs.pickFirsts.add("**/libc++_shared.so")
    }
    buildTypes {
        release {
            isShrinkResources = true
            isMinifyEnabled = true
        }
    }

    packagingOptions.resources.excludes.add("/META-INF/{AL2.0,LGPL2.1}")

    // Disables dependency metadata when building APKs.
    dependenciesInfo {
        // Disables dependency metadata when building APKs.
        // This is for the signed .apk that we post to GitHub releases
        includeInApk = false
        // Disables dependency metadata when building Android App Bundles.
        // This is for the Google Play Store if we ever decide to publish there
        includeInBundle = true
    }
}
dependencies {
    if (hasDiscordSdk) implementation(files(discordSdk))
    implementation (projects.domain)
    implementation (projects.theme)
    implementation (projects.featureStartup)
    implementation (projects.featureCrashHandler)
    implementation (projects.data)
    implementation (projects.common.resources)
    implementation (projects.common.components)
    implementation (projects.featureAbout)
    implementation (projects.featureSettings)
    implementation (projects.featureLogs)
    implementation (projects.featureRpcBase)
    implementation (projects.featureAppsRpc)
    implementation (projects.featureMediaRpc)
    implementation (projects.featureConsoleRpc)
    implementation (projects.featureCustomRpc)
    implementation (projects.featureExperimentalRpc)
    implementation (projects.featureHome)
    implementation (projects.common.preference)
    implementation (projects.common.navigation)

    // Extras
    implementation (libs.app.compat)
    implementation (libs.accompanist.navigation.animation)
    implementation (libs.kotlinx.serialization.json)


    // Material
    implementation (libs.material3)
    implementation (libs.androidx.material)
    implementation (libs.material3.windows.size)
}