@file:OptIn(ExperimentalWasmDsl::class, ExperimentalKotlinGradlePluginApi::class)

import org.jetbrains.kotlin.gradle.ExperimentalKotlinGradlePluginApi
import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl
import org.jetbrains.kotlin.gradle.targets.js.webpack.KotlinWebpackConfig
import org.jetbrains.kotlin.gradle.tasks.IncrementalSyncTask

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.compose)
}

kotlin {
    js {
        outputModuleName = "webApp"
        browser {
            commonWebpackConfig {
                outputFileName = "composeApp.js"
                devServer = (devServer ?: KotlinWebpackConfig.DevServer()).apply {
                    static(project.rootDir.path)
                    static(project.projectDir.path)
                }
            }
        }
        binaries.executable()
        useEsModules()
    }
    wasmJs {
        outputModuleName = "webApp"
        browser {
            commonWebpackConfig {
                outputFileName = "composeApp.js"
                devServer = (devServer ?: KotlinWebpackConfig.DevServer()).apply {
                    static(project.rootDir.path)
                    static(project.projectDir.path)
                }
            }
        }
        binaries.executable()
    }
    dependencies {
        implementation(libs.kotlinx.serialization.json)
        implementation(libs.ktor.http)
    }
    sourceSets {
        commonMain.dependencies {
            implementation(libs.compose.runtime)
            implementation(libs.compose.foundation)
            implementation(libs.compose.material)
            implementation(libs.compose.material3)
            implementation(libs.compose.ui)
            implementation(libs.compose.components.resources)
            implementation(libs.compose.components.uiToolingPreview)
        }
    }
}

compose {
    resources {
        publicResClass = true
        generateResClass = always
    }
}

tasks.named<IncrementalSyncTask>("jsProductionExecutableCompileSync") {
    destinationDirectory.set(destinationDirectory.get().resolveSibling("kotlin-production"))
}

tasks.named("jsBrowserDevelopmentRun") {
    doFirst {
        val devServer = mapOf("allowedHosts" to "all")
        project.extensions.extraProperties["webpack.devServer"] = devServer
    }
}
