// Aliyun mirrors first: much faster/more stable than google/central in China.
// GitHub Actions runs overseas, where the official repositories are the faster choice.
// (pluginManagement {} is evaluated too early to see top-level script properties, hence the duplication)
val useCnMirror = System.getenv("GITHUB_ACTIONS") != "true"

pluginManagement {
    val useCnMirror = System.getenv("GITHUB_ACTIONS") != "true"
    repositories {
        if (useCnMirror) {
            maven("https://maven.aliyun.com/repository/google")
            maven("https://maven.aliyun.com/repository/public")
            maven("https://maven.aliyun.com/repository/gradle-plugin")
        }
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

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        if (useCnMirror) {
            maven("https://maven.aliyun.com/repository/google")
            maven("https://maven.aliyun.com/repository/public")
        }
        google()
        mavenCentral()
    }
}

rootProject.name = "debug_assist"
include(":app")
