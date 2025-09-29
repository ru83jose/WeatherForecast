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

rootProject.name = "WeatherForecast"

include(":app")
include(":core:model")
include(":core:common")
include(":core:network")
include(":core:datastore")
include(":domain")
include(":feature:forecast")
include(":feature:cities")