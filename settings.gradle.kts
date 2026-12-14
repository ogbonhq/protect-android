import java.util.Properties

pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

val localProps = Properties().apply {
    val f = file("local.properties")
    if (f.isFile) f.inputStream().use { load(it) }
}

val ogbonPkgToken: String = providers.gradleProperty("ogbonPkgToken")
    .orElse(providers.environmentVariable("OGBON_PKG_TOKEN"))
    .orNull
    ?: localProps.getProperty("ogbonPkgToken", "")

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        maven {
            name = "OgbonPkg"
            url = uri("https://pkg.ogbon.com/maven")
            credentials {
                username = "ogbon"
                password = ogbonPkgToken
            }
        }
    }
}

rootProject.name = "ogbon-protect-android-sample"
include(":sample-app")
