import java.io.File

pluginManagement {
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}
plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

// Keep the ignored machine-local config populated from safe defaults without replacing local secrets.
val localPropertiesFile = File(rootDir, "local.properties")
val localPropertiesTemplate = File(rootDir, "local.properties.example")
if (localPropertiesTemplate.exists()) {
    val sdkPath = System.getenv("ANDROID_HOME") ?: System.getenv("ANDROID_SDK_ROOT")
    val templateText = localPropertiesTemplate.readText()
    if (!localPropertiesFile.exists()) {
        val withSdkPath = if (sdkPath.isNullOrBlank()) templateText else
            templateText + "\nsdk.dir=" + sdkPath.replace("\\", "/") + "\n"
        localPropertiesFile.writeText(withSdkPath)
        println("Created local.properties from local.properties.example. Add your own optional API keys there.")
    } else {
        val existingKeys = localPropertiesFile.readLines()
            .mapNotNull { Regex("^\\s*([^#!\\s][^=:\\s]*)\\s*[=:].*$").find(it)?.groupValues?.get(1) }
            .toSet()
        val missingDefaults = templateText.lineSequence().filter { line ->
            val key = Regex("^\\s*([^#!\\s][^=:\\s]*)\\s*[=:].*$").find(line)?.groupValues?.get(1)
            key != null && key !in existingKeys
        }.toList()
        if (missingDefaults.isNotEmpty()) {
            localPropertiesFile.appendText("\n${missingDefaults.joinToString("\n")}\n")
            println("Added missing default API properties to local.properties; existing values were kept.")
        }
    }
}

rootProject.name = "TicketSave"
include(":app")
