pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "EsiDraw"

include(":app")

/*
 * The EsiApps libraries come from their own repositories, as Git submodules pinned to a commit (vendor/), built from
 * source by Gradle's composite build. Their project names match the Maven coordinates, and the substitutions below
 * make that explicit. Never edit vendor/ here: shared changes go to the library's repository (CLAUDE.md).
 *
 * Without the submodules (a ZIP unpacked next to the libraries), -Pesiapps.libs=../ points at sibling folders
 * ../EsiApps-UI and ../EsiApps-UILab instead.
 */
val libsRoot = providers.gradleProperty("esiapps.libs").orNull ?: "vendor/"
fun library(name: String): File {
    val dir = file("$libsRoot$name")
    require(dir.resolve("settings.gradle.kts").exists()) {
        "EsiApps library $name not found in $dir. Run: git submodule update --init --recursive (docs/REPOSITORY_SETUP.md)"
    }
    return dir
}

includeBuild(library("EsiApps-UI")) {
    dependencySubstitution {
        substitute(module("io.github.victoresidoro.esiapps:ui-core")).using(project(":ui-core"))
        substitute(module("io.github.victoresidoro.esiapps:ui-glass")).using(project(":ui-glass"))
    }
}
includeBuild(library("EsiApps-UILab")) {
    dependencySubstitution {
        substitute(module("io.github.victoresidoro.esiapps:uilab")).using(project(":uilab"))
    }
}
