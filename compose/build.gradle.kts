plugins {
    id("com.android.library")
    id("org.jetbrains.kotlin.plugin.compose")
    id("maven-publish")
}
group = "com.syntholoc"
version = providers.gradleProperty("sdkVersion").getOrElse("0.1.3")
android {
    namespace = "com.syntholoc.ota.compose"
    compileSdk = 35
    defaultConfig { minSdk = 24; testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner" }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
    buildFeatures { compose = true }
    sourceSets.getByName("testDebug").kotlin.directories.add("src/sharedTest/kotlin")
    sourceSets.getByName("androidTest").kotlin.directories.add("src/sharedTest/kotlin")
    testOptions { unitTests.isIncludeAndroidResources = true }
    publishing { singleVariant("release") { withSourcesJar() } }
}
kotlin {
    // Keep published Kotlin metadata readable by applications on Kotlin 2.2.
    compilerOptions {
        languageVersion = org.jetbrains.kotlin.gradle.dsl.KotlinVersion.KOTLIN_2_2
        apiVersion = org.jetbrains.kotlin.gradle.dsl.KotlinVersion.KOTLIN_2_2
    }
}
dependencies {
    implementation("org.jetbrains.kotlin:kotlin-stdlib:2.2.0")
    api(project(":"))
    api("androidx.compose.runtime:runtime:1.6.8")
    implementation("androidx.compose.ui:ui:1.6.8")
    testImplementation("org.robolectric:robolectric:4.17")
    testImplementation("androidx.test:core:1.6.1")
    testImplementation("androidx.test.ext:junit:1.2.1")
    testImplementation("androidx.compose.foundation:foundation:1.6.8")
    testImplementation("androidx.compose.ui:ui-test-junit4:1.6.8")
    androidTestImplementation("androidx.test:core:1.6.1")
    androidTestImplementation("androidx.compose.foundation:foundation:1.6.8")
    androidTestImplementation("androidx.compose.ui:ui-test-junit4:1.6.8")
    androidTestImplementation("androidx.test:runner:1.6.2")
    debugImplementation("androidx.compose.ui:ui-test-manifest:1.6.8")
}
afterEvaluate {
    publishing { publications { create<MavenPublication>("release") { from(components["release"]); artifactId = "ota-compose" } } }
}

publishing {
    repositories {
        maven {
            name = "Sdk"
            url = uri(providers.gradleProperty("sdkRepository").getOrElse(rootProject.layout.buildDirectory.dir("maven").get().asFile.absolutePath))
        }
    }
    publications.withType<MavenPublication>().configureEach {
        pom {
            name.set(project.name)
            description.set("Syntholoc OTA translation delivery SDK")
            url.set("https://github.com/SergiyIva/syntholoc-sdk-android")
            licenses { license { name.set("MIT License"); url.set("https://opensource.org/licenses/MIT") } }
            scm { url.set("https://github.com/SergiyIva/syntholoc-sdk-android") }
        }
    }
}
