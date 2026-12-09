plugins {
    id("com.gradle.develocity") version "4.6.2"
}

develocity {
    buildScan {
        termsOfUseUrl.set("https://gradle.com/help/legal-terms-of-use")
        termsOfUseAgree.set("yes")
    }
}

rootProject.name = "aikoql-gradle-build-scan"
