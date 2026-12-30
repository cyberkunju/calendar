import groovy.json.JsonSlurper
import java.util.Properties
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
}

// The apps built from content/editions; written by tools/make_editions.py.
@Suppress("UNCHECKED_CAST")
val editions = JsonSlurper().parse(file("editions.json")) as List<Map<String, String>>

// Upload key for Play, if the owner has put one here. Never committed.
val uploadKeyFile = rootProject.file("keystore.properties")
val uploadKey = Properties().apply { if (uploadKeyFile.exists()) uploadKeyFile.inputStream().use(::load) }

android {
    namespace = "com.bharatcalendar"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.bharatcalendar"
        minSdk = 26
        targetSdk = 36
        versionCode = 11
        versionName = "2.1.3"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        // Where the apps read announcements from (see server/appadmin).
        val newsUrl = providers.gradleProperty("newsUrl")
            .getOrElse("https://thekextimes.com/appadmin/apppush-feed")
        buildConfigField("String", "NEWS_URL", "\"$newsUrl\"")
        androidResources {
            localeFilters += listOf("en", "ml", "gu") + editions.map { it.getValue("uiLocale") }.distinct()
        }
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
            buildConfigField("String", "DATASET_ID", "\"malayalam-2027.5\"")
            buildConfigField("String", "UI_LOCALE", "\"ml\"")
            buildConfigField("String", "ACCENT_HEX", "\"#C4161C\"")
        }
        create("gujarati") {
            dimension = "region"
            applicationId = "com.bharatcalendar.gujarati"
            resValue("string", "app_name", "ગુજરાતી કેલેન્ડર 2027")
            buildConfigField("String", "REGION_ID", "\"gujarati\"")
            buildConfigField("String", "DATASET_ID", "\"gujarati-2027.5\"")
            buildConfigField("String", "UI_LOCALE", "\"gu\"")
            buildConfigField("String", "ACCENT_HEX", "\"#C4161C\"")
        }
        editions.forEach { edition ->
            create(edition.getValue("id")) {
                dimension = "region"
                applicationId = edition.getValue("applicationId")
                buildConfigField("String", "REGION_ID", "\"${edition.getValue("id")}\"")
                buildConfigField("String", "DATASET_ID", "\"${edition.getValue("datasetId")}\"")
                buildConfigField("String", "UI_LOCALE", "\"${edition.getValue("uiLocale")}\"")
                buildConfigField("String", "ACCENT_HEX", "\"#C4161C\"")
            }
        }
    }

    sourceSets.getByName("malayalam").assets.srcDir(
        layout.buildDirectory.dir("generated/calendarAssets/malayalam")
    )
    sourceSets.getByName("gujarati").assets.srcDir(
        layout.buildDirectory.dir("generated/calendarAssets/gujarati")
    )

    editions.forEach { edition ->
        val id = edition.getValue("id")
        sourceSets.maybeCreate(id).assets.srcDir(layout.buildDirectory.dir("generated/calendarAssets/$id"))
    }

    if (uploadKeyFile.exists()) {
        signingConfigs.create("upload") {
            storeFile = rootProject.file(uploadKey.getProperty("storeFile"))
            storePassword = uploadKey.getProperty("storePassword")
            keyAlias = uploadKey.getProperty("keyAlias")
            keyPassword = uploadKey.getProperty("keyPassword")
        }
    }

    buildTypes {
        release {
            if (uploadKeyFile.exists()) signingConfig = signingConfigs.getByName("upload")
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
    from(rootProject.layout.projectDirectory.file("content/datasets/malayalam/calendar-2027.json"))
    into(layout.buildDirectory.dir("generated/calendarAssets/malayalam"))
    rename { "calendar-2027.json" }
    onlyIf { rootProject.file("content/datasets/malayalam/calendar-2027.json").exists() }
}

val syncGujaratiCalendarData by tasks.registering(Copy::class) {
    description = "Copies the generated Gujarati 2027 seed into the app assets."
    from(rootProject.layout.projectDirectory.file("content/datasets/gujarati/calendar-2027.json"))
    into(layout.buildDirectory.dir("generated/calendarAssets/gujarati"))
    rename { "calendar-2027.json" }
    onlyIf { rootProject.file("content/datasets/gujarati/calendar-2027.json").exists() }
}

val syncEditionData = editions.map { edition ->
    val id = edition.getValue("id")
    tasks.register<Copy>("sync${id.replaceFirstChar(Char::uppercase)}CalendarData") {
        description = "Copies the $id 2027 seed into the app assets."
        from(rootProject.layout.projectDirectory.file("content/datasets/$id/calendar-2027.json"))
        into(layout.buildDirectory.dir("generated/calendarAssets/$id"))
    }
}
tasks.matching { it.name == "preBuild" }.configureEach {
    dependsOn(syncMalayalamCalendarData, syncGujaratiCalendarData, syncEditionData)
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
        rootProject.layout.projectDirectory.dir("docs/screenshots").asFile.absolutePath
    )
    doFirst {
        unitTestHome.get().asFile.mkdirs()
        unitTestTemp.get().asFile.mkdirs()
    }
}







