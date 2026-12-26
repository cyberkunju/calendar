import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
}

android {
    namespace = "com.bharatcalendar"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.bharatcalendar"
        minSdk = 26
        targetSdk = 36
        versionCode = 10
        versionName = "2.1.2"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        resourceConfigurations += listOf("en", "ml", "gu")
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlin {
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_17)
            freeCompilerArgs.addAll("-opt-in=kotlin.RequiresOptIn")
        }
    }

    flavorDimensions += "region"
    productFlavors {
        create("malayalam") {
            dimension = "region"
            applicationId = "com.bharatcalendar.malayalam"
            resValue("string", "app_name", "മലയാളം കലണ്ടർ 2027")
            buildConfigField("String", "REGION_ID", "\"malayalam\"")
            buildConfigField("String", "DATASET_ID", "\"malayalam-2027.3\"")
            buildConfigField("String", "UI_LOCALE", "\"ml\"")
            buildConfigField("String", "ACCENT_HEX", "\"#B3261E\"")
            buildConfigField("String", "ACCENT_SECONDARY_HEX", "\"#B7791F\"")
        }
        create("gujarati") {
            dimension = "region"
            applicationId = "com.bharatcalendar.gujarati"
            resValue("string", "app_name", "ગુજરાતી કેલેન્ડર 2027")
            buildConfigField("String", "REGION_ID", "\"gujarati\"")
            buildConfigField("String", "DATASET_ID", "\"gujarati-2027.3\"")
            buildConfigField("String", "UI_LOCALE", "\"gu\"")
            buildConfigField("String", "ACCENT_HEX", "\"#A63A1B\"")
            buildConfigField("String", "ACCENT_SECONDARY_HEX", "\"#C18A2E\"")
        }
    }

    sourceSets.getByName("malayalam").assets.srcDir(
        layout.buildDirectory.dir("generated/calendarAssets/malayalam")
    )
    sourceSets.getByName("gujarati").assets.srcDir(
        layout.buildDirectory.dir("generated/calendarAssets/gujarati")
    )

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
        debug {
            applicationIdSuffix = ".debug"
            versionNameSuffix = "-debug"
        }
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
            excludes += "/META-INF/LICENSE*"
            excludes += "/META-INF/NOTICE*"
        }
    }

    testOptions {
        unitTests.isIncludeAndroidResources = true
    }

    lint {
        // Lint errors must fail the build (the previous config let them pass).
        abortOnError = true
        checkReleaseBuilds = true
        warningsAsErrors = false
    }
}

ksp {
    arg("room.schemaLocation", "$projectDir/schemas")
    arg("room.generateKotlin", "true")
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.navigation.compose)

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.extended)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)

    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)

    implementation(libs.androidx.datastore.preferences)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.kotlinx.coroutines.android)

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.androidx.test.ext.junit)
    testImplementation(libs.robolectric)
    testImplementation(platform(libs.androidx.compose.bom))
    testImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.test.ext.junit)
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.androidx.test.rules)
    androidTestImplementation(libs.androidx.test.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
}

val syncMalayalamCalendarData by tasks.registering(Copy::class) {
    description = "Copies the generated Malayalam 2027 seed into the app assets."
    from(rootProject.layout.projectDirectory.file("content/malayalam/calendar-2027.json"))
    into(layout.buildDirectory.dir("generated/calendarAssets/malayalam"))
    rename { "calendar-2027.json" }
    onlyIf { rootProject.file("content/malayalam/calendar-2027.json").exists() }
}

val syncGujaratiCalendarData by tasks.registering(Copy::class) {
    description = "Copies the generated Gujarati 2027 seed into the app assets."
    from(rootProject.layout.projectDirectory.file("content/gujarati/calendar-2027.json"))
    into(layout.buildDirectory.dir("generated/calendarAssets/gujarati"))
    rename { "calendar-2027.json" }
    onlyIf { rootProject.file("content/gujarati/calendar-2027.json").exists() }
}

tasks.matching { it.name == "preBuild" }.configureEach {
    dependsOn(syncMalayalamCalendarData, syncGujaratiCalendarData)
}

// Robolectric writes its download lock and Maven artifacts under user.home. The
// normal user profile is not writable in this sandboxed dev box, so keep test
// tooling inside the build directory (still outside the shipped app).
val unitTestHome = layout.buildDirectory.dir("robolectric-home")
val unitTestTemp = layout.buildDirectory.dir("robolectric-tmp")
tasks.withType<Test>().configureEach {
    systemProperty("user.home", unitTestHome.get().asFile.absolutePath)
    systemProperty("java.io.tmpdir", unitTestTemp.get().asFile.absolutePath)
    systemProperty(
        "screenshot.dir",
        rootProject.layout.projectDirectory.dir("screenshots").asFile.absolutePath
    )
    doFirst {
        unitTestHome.get().asFile.mkdirs()
        unitTestTemp.get().asFile.mkdirs()
    }
}







