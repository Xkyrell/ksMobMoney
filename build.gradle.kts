import com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar

plugins {
    id("java")
    id("net.minecrell.plugin-yml.bukkit") version "0.6.0"
    id("com.github.johnrengelman.shadow") version "8.0.0"
}

group = "me.xkyrell"
version = "1.0"

repositories {
    maven("https://repo.papermc.io/repository/maven-public/")
    maven("https://repo.rosewooddev.io/repository/public/")
    maven("https://jitpack.io")
    mavenCentral()
}

dependencies {
    compileOnly("io.papermc.paper:paper-api:1.21.4-R0.1-SNAPSHOT")
    compileOnly("org.spongepowered:configurate-yaml:4.2.0");

    compileOnly("com.github.MilkBowl:VaultAPI:1.7.1")
    compileOnly("org.black_ixx:playerpoints:3.3.3")

    compileOnly("org.projectlombok:lombok:1.18.34")
    annotationProcessor("org.projectlombok:lombok:1.18.34")
}

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(21))
    }
}

tasks {
    withType<ShadowJar> {
        archiveFileName.set("${rootProject.name}-${rootProject.version}.jar")

        exclude("META-INF/**")
        exclude("colors.bin")
    }

    withType<JavaCompile> {
        options.encoding = "UTF-8"
    }
}

bukkit {
    name = rootProject.name
    author = "Xkyrell"
    version = project.version.toString()
    main = "me.xkyrell.ksmobmoney.MobMoneyPlugin"
    apiVersion = "1.21"
    softDepend = listOf("Vault", "PlayerPoints")
    libraries = listOf(
        "org.spongepowered:configurate-yaml:4.2.0"
    )
}