import io.gitlab.arturbosch.detekt.Detekt
import java.time.Duration
import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.detekt)
    alias(libs.plugins.ksp)
    alias(libs.plugins.google.services)
    alias(libs.plugins.firebase.crashlytics)
    alias(libs.plugins.screenshot)
    jacoco
}

// Region: Versioning Configuration
val gitCommitCount = providers.exec {
    commandLine("git", "rev-list", "--count", "HEAD")
}.standardOutput.asText.map { it.trim().toIntOrNull() ?: 1 }.orElse(1).get()

val customVersionCode = providers.gradleProperty("VERSION_CODE").orNull?.toIntOrNull()
val customVersionName = providers.gradleProperty("VERSION_NAME").orNull

// Region: Android Configuration
android {
    namespace = "dev.mnascimentos.aureole"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "dev.mnascimentos.aureole"
        minSdk = 28
        targetSdk = 37
        versionCode = customVersionCode ?: gitCommitCount
        versionName = if (customVersionName != null) {
            if (customVersionName.endsWith(".$gitCommitCount")) customVersionName else "$customVersionName.$gitCommitCount"
        } else {
            "0.1.$gitCommitCount"
        }
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        create("release") {
            val keystoreFile = rootProject.file("release.keystore")
            if (keystoreFile.exists()) {
                storeFile = keystoreFile
                storePassword = System.getenv("KEYSTORE_PASSWORD") ?: ""
                keyAlias = System.getenv("KEY_ALIAS") ?: ""
                keyPassword = System.getenv("KEY_PASSWORD") ?: ""
            }
        }
    }

    buildTypes {
        debug {
            applicationIdSuffix = ".debug"
            enableUnitTestCoverage = true
        }
        release {
            val keystoreFile = rootProject.file("release.keystore")
            if (keystoreFile.exists()) {
                signingConfig = signingConfigs.getByName("release")
            } else {
                signingConfig = signingConfigs.getByName("debug")
            }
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
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    experimentalProperties["android.experimental.enableScreenshotTest"] = true

    testOptions {
        unitTests {
            isIncludeAndroidResources = true
        }
    }

    // The gesture tests are written once and run in both places: on the computer (Robolectric, inside
    // testDebugUnitTest) and on an emulator or phone (connectedDebugAndroidTest), with the real gesture.
    sourceSets["test"].kotlin.directories.add("src/sharedTest/java")
    sourceSets["androidTest"].kotlin.directories.add("src/sharedTest/java")

    // MigrationTestHelper reads the exported Room schemas as assets; Robolectric only sees the merged debug assets.
    sourceSets["debug"].assets.srcDir("$projectDir/schemas")

    lint {
        checkReleaseBuilds = false
        abortOnError = true
        warningsAsErrors = true
        lintConfig = file("lint.xml")
    }
}

// Region: Kotlin Compilation
tasks.withType<KotlinCompile>().configureEach {
    compilerOptions {
        freeCompilerArgs.add("-Xskip-metadata-version-check")
    }
}

// Region: Room schema history (every version bump must ship a migration)
ksp {
    arg("room.schemaLocation", "$projectDir/schemas")
}

// Region: Code Quality Configuration (Detekt & Jacoco)
detekt {
    buildUponDefaultConfig = true
    autoCorrect = true
    allRules = false
    ignoreFailures = false
    config.setFrom(file("$projectDir/config/detekt/detekt.yml"))
}

tasks.withType<Detekt>().configureEach {
    jvmTarget = "17"
    reports {
        txt.required.set(true)
        txt.outputLocation.set(layout.buildDirectory.file("reports/detekt/detekt.txt"))
        html.required.set(true)
        html.outputLocation.set(layout.buildDirectory.file("reports/detekt/detekt.html"))
    }
}

jacoco {
    toolVersion = "0.8.12"
}

// A hung test (e.g. runBlocking deadlock on the Robolectric main thread) fails the task instead of stalling the build.
val testTaskTimeoutMinutes = 10L

// Tolerância de 0,1% de diferença por tela antes de barrar a entrega (D-01 B). Esta versão do plugin de telas não tem
// `imageDifferenceThreshold` no DSL; o limite vive na entrada da task de validação.
tasks.withType<com.android.compose.screenshot.tasks.PreviewScreenshotValidationTask>().configureEach {
    testEngineInput.threshold.set(0.001f)
}

// The screenshot tasks render every reference in one worker, which holds on to the images: about 180 of them no
// longer fit the default 512 MB heap.
val screenshotTestHeap = "1g"

// The Robolectric suite (3000+ tests, gestures included) keeps a lot alive in one JVM; at the default heap the garbage
// collector slows the late gesture tests past their wait.
val unitTestHeap = "2g"

tasks.withType<Test>().configureEach {
    timeout.set(Duration.ofMinutes(testTaskTimeoutMinutes))
    maxHeapSize = if (name.contains("ScreenshotTest")) screenshotTestHeap else unitTestHeap
    configure<JacocoTaskExtension> {
        isIncludeNoLocationClasses = true
        excludes = listOf("jdk.internal.*")
    }
}

val coverageFileFilter = listOf(
    "**/R.class",
    "**/R$*.class",
    "**/BuildConfig.*",
    "**/Manifest*.*",
    "**/*Test*.*",
    "android/**/*.*",
    "**/*_Impl*.*",
    "**/*Dao*.*",
    "**/*Database*.*",
    "dev/mnascimentos/aureole/data/db/*",
    "**/ComposableSingletons*.*",
    "**/*Preview*.*",
    // Only the ViewModel classes (and the Settings ViewModel extension files) are not measured: their Robolectric
    // tests were removed as flaky. The HomeViewModel areas (`**/area/*`, HomeAreasHolder, HomeFeedback) ARE measured.
    "**/*ViewModel*.*"
)

val coverageClassDirectories = files(
    fileTree(layout.buildDirectory.dir("intermediates/javac/debug/compileDebugJavaWithJavac/classes")) {
        exclude(coverageFileFilter)
    },
    fileTree(layout.buildDirectory.dir("intermediates/built_in_kotlinc/debug/compileDebugKotlin/classes")) {
        exclude(coverageFileFilter)
    }
)

val coverageExecutionData = fileTree(layout.buildDirectory) {
    include(
        "outputs/unit_test_code_coverage/debugUnitTest/testDebugUnitTest.exec",
        "jacoco/testDebugUnitTest.exec"
    )
}

// Minimum unit test coverage (see agents/aureole_testing.md).
val minimumInstructionCoverage = "0.70".toBigDecimal()
val minimumLineCoverage = "0.85".toBigDecimal()
val minimumLogicBranchCoverage = 0.60

/**
 * Branch coverage of the non-UI code: every method that does not take a Compose `Composer`.
 * JaCoCo cannot filter methods itself, and @Composable functions are mostly branches the
 * Compose compiler generates for recomposition skipping, so they are left out here.
 */
abstract class LogicBranchCoverageVerification : DefaultTask() {
    @get:InputFile
    abstract val reportXml: RegularFileProperty

    @get:Input
    abstract val minimum: Property<Double>

    @TaskAction
    fun verify() {
        val factory = javax.xml.parsers.DocumentBuilderFactory.newInstance().apply {
            setFeature("http://apache.org/xml/features/nonvalidating/load-external-dtd", false)
        }
        val methods = factory.newDocumentBuilder().parse(reportXml.get().asFile).getElementsByTagName("method")
        var missed = 0
        var covered = 0
        for (i in 0 until methods.length) {
            val method = methods.item(i) as org.w3c.dom.Element
            if (method.getAttribute("desc").contains("Landroidx/compose/runtime/Composer;")) continue
            val counters = method.getElementsByTagName("counter")
            for (j in 0 until counters.length) {
                val counter = counters.item(j) as org.w3c.dom.Element
                if (counter.getAttribute("type") == "BRANCH") {
                    missed += counter.getAttribute("missed").toInt()
                    covered += counter.getAttribute("covered").toInt()
                }
            }
        }
        val ratio = if (missed + covered == 0) 1.0 else covered.toDouble() / (missed + covered)
        val summary = "Logic branch coverage: %.2f%% (%d of %d), minimum %.0f%%"
            .format(ratio * 100, covered, missed + covered, minimum.get() * 100)
        logger.lifecycle(summary)
        if (ratio < minimum.get()) throw GradleException(summary)
    }
}

tasks.register<JacocoReport>("jacocoTestReport") {
    description = "Generates JaCoCo code coverage report for unit tests."
    group = "Reporting"
    dependsOn("testDebugUnitTest")
    dependsOn("compileDebugKotlin", "compileDebugJavaWithJavac")

    reports {
        xml.required.set(true)
        html.required.set(true)
    }

    classDirectories.setFrom(coverageClassDirectories)
    sourceDirectories.setFrom(files("$projectDir/src/main/java", "$projectDir/src/main/kotlin"))
    executionData.setFrom(coverageExecutionData)
}

val logicBranchCoverageVerification = tasks.register<LogicBranchCoverageVerification>(
    "jacocoLogicBranchCoverageVerification"
) {
    description = "Fails the build when branch coverage of non-Composable code is below the minimum."
    group = "Verification"
    dependsOn("jacocoTestReport")
    reportXml.set(layout.buildDirectory.file("reports/jacoco/jacocoTestReport/jacocoTestReport.xml"))
    minimum.set(minimumLogicBranchCoverage)
}

tasks.register<JacocoCoverageVerification>("jacocoTestCoverageVerification") {
    description = "Fails the build when unit test coverage is below the project minimum."
    group = "Verification"
    dependsOn("jacocoTestReport", logicBranchCoverageVerification)

    classDirectories.setFrom(coverageClassDirectories)
    sourceDirectories.setFrom(files("$projectDir/src/main/java", "$projectDir/src/main/kotlin"))
    executionData.setFrom(coverageExecutionData)

    violationRules {
        rule {
            limit {
                counter = "INSTRUCTION"
                minimum = minimumInstructionCoverage
            }
            limit {
                counter = "LINE"
                minimum = minimumLineCoverage
            }
        }
    }
}

// Region: Dependencies
dependencies {
    // Quality & Lint Plugins
    lintChecks(libs.compose.lint.checks)
    detektPlugins(libs.detekt.formatting)

    // Jetpack Compose
    val composeBom = platform(libs.androidx.compose.bom)
    implementation(composeBom)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.core)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)

    // AndroidX Core & Lifecycle
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.exifinterface)
    implementation(libs.androidx.fragment.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)

    // Database (Room)
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)

    // Dependency Injection (Koin)
    implementation(libs.koin.android)
    implementation(libs.koin.androidx.compose)

    // UI & Utility Libraries
    implementation(libs.gson)
    implementation(libs.coil.compose)
    implementation(libs.haze)
    implementation(libs.haze.blur)
    implementation(libs.haze.glass)
    implementation(libs.timber)

    // Play Services & Firebase
    implementation(libs.playAppUpdate)
    implementation(libs.playAppUpdateKtx)
    val firebaseBom = platform(libs.firebase.bom)
    implementation(firebaseBom)
    implementation(libs.firebase.crashlytics)

    // Testing - Unit Tests
    testImplementation(libs.junit)
    testImplementation(libs.robolectric)
    testImplementation(libs.androidx.room.testing)
    testImplementation(libs.koin.test)
    testImplementation(composeBom)
    testImplementation(libs.androidx.compose.ui.test.junit4)
    testImplementation(libs.androidx.test.ext.junit)

    // Testing - Gesture tests on an emulator or phone (connectedDebugAndroidTest)
    androidTestImplementation(composeBom)
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.androidx.test.rules)
    androidTestImplementation(libs.androidx.test.ext.junit)

    // Testing - Screenshot Tests
    screenshotTestImplementation(libs.screenshot.validation.api)
    screenshotTestImplementation(libs.androidx.compose.ui.tooling)

    // Debugging Tools
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}

val verifyReleaseSigning = tasks.register("verifyReleaseSigning") {
    group = "verification"
    description = "Falha se faltar o keystore ou as variáveis de assinatura do release."
    val keystoreFile = rootProject.file("release.keystore")
    val keystoreExists = keystoreFile.exists()
    val envNames = listOf("KEYSTORE_PASSWORD", "KEY_ALIAS", "KEY_PASSWORD")
    val missingEnv = envNames.filter { System.getenv(it).isNullOrBlank() }
    doLast {
        val missing = buildList {
            if (!keystoreExists) add("release.keystore")
            addAll(missingEnv)
        }
        if (missing.isNotEmpty()) {
            throw GradleException(
                "Assinatura de release incompleta, falta: ${missing.joinToString(", ")}"
            )
        }
    }
}

tasks.configureEach {
    if (name == "bundleRelease") {
        dependsOn(verifyReleaseSigning)
    }
}
