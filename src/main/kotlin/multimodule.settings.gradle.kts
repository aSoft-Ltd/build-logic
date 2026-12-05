import org.gradle.kotlin.dsl.maven
import java.io.File

pluginManagement {
    enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")
    repositories {
        google()
        gradlePluginPortal()
        mavenCentral()
        maven("https://packages.jetbrains.team/maven/p/cmp/dev")
    }
}

dependencyResolutionManagement {
    versionCatalogs {
        File(rootDir.parentFile, "versions/gradle/versions").listFiles().map {
            it.nameWithoutExtension to it.absolutePath
        }.forEach { (name, path) ->
            create(name) { from(files(path)) }
        }
    }
}

includeBuild("../able")