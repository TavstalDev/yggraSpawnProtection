val yggraLibVersion = project.property("yggraLibVersion") as String

dependencies {
    compileOnly("com.destroystokyo.paper:paper-api:1.13-R0.1-SNAPSHOT")
    compileOnly("com.sk89q.worldguard:worldguard-bukkit:7.0.21")
    compileOnly("com.github.TavstalDev:yggraLib:v$yggraLibVersion")
    compileOnly(project(":common"))
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(8)
    }
    withJavadocJar()
    withSourcesJar()
}