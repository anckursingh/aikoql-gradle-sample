plugins {
    application
}

group = "com.aikoql.demo"
version = "0.1.0"

repositories {
    mavenCentral()
}

dependencies {
    implementation("com.aikoql:aikoql-client:0.5.2")

    testImplementation("org.junit.jupiter:junit-jupiter:5.11.4")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher:1.11.4")
}

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(17))
    }
}

application {
    mainClass.set("com.aikoql.demo.AikoqlDemo")
}

tasks.test {
    useJUnitPlatform()
}

tasks.withType<JavaCompile>().configureEach {
    options.release.set(17)
}
