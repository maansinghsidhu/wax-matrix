plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.kotlin.serialization) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.google.services) apply false
    alias(libs.plugins.detekt)
    alias(libs.plugins.spotless)
}

detekt {
    buildUponDefaultConfig = true
    allRules = false
    config.setFrom(files("$rootDir/config/detekt/detekt.yml"))
    source.setFrom(
        files(
            "app/src/main/java",
            "app/src/test/java",
        ),
    )
}

spotless {
    kotlin {
        target("app/src/**/*.kt")
        targetExclude("**/build/**/*.kt")
        ktlint("1.3.1")
    }
    kotlinGradle {
        target("*.kts", "app/*.kts")
        targetExclude("**/build/**/*.kts")
        ktlint("1.3.1")
    }
}
