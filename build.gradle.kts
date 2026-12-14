// Build script shared by every version subproject (versions/<minecraft version>).
// Stonecutter copies src/ into each subproject with the version comments applied.
plugins {
    id("java-library")
    id("idea")
    id("net.neoforged.moddev") version "2.0.150"
}

repositories { mavenCentral() }

dependencies {
    testImplementation("org.junit.jupiter:junit-jupiter:5.11.4")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.test { useJUnitPlatform() }

val mcVersion: String = stonecutter.current.version
fun prop(name: String): String = property(name).toString()

version = prop("mod_version")
group = prop("mod_group_id")

base {
    archivesName = "${prop("mod_id")}-neoforge-$mcVersion"
}

java {
    toolchain.languageVersion = JavaLanguageVersion.of(prop("java_version").toInt())
    withSourcesJar()
}

neoForge {
    enable {
        version = prop("neo_version")
        isDisableRecompilation = true
    }

    runs {
        register("client") {
            client()
        }
        register("server") {
            server()
            programArgument("--nogui")
        }
    }

    mods {
        register(prop("mod_id")) {
            sourceSet(sourceSets.main.get())
        }
    }
}

val generateModMetadata = tasks.register<ProcessResources>("generateModMetadata") {
    val replaceProperties = mapOf(
        "minecraft_version_range" to prop("minecraft_version_range"),
        "neo_version_range" to prop("neo_version_range"),
        "mod_id" to prop("mod_id"),
        "mod_name" to prop("mod_name"),
        "mod_license" to prop("mod_license"),
        "mod_version" to "${prop("mod_version")}+$mcVersion",
        "mod_authors" to prop("mod_authors"),
        // HumanoidModel.ArmPose got an extra boolean in 1.21.2+, so the constructor differs.
        "armpose_constructor" to prop("armpose_constructor"),
    )
    inputs.properties(replaceProperties)
    // Replace only named placeholders: enum class names also contain literal '$'.
    filteringCharset = "UTF-8"
    filter { line: String ->
        replaceProperties.entries.fold(line) { value, (key, replacement) ->
            value.replace("\${$key}", replacement)
        }
    }
    from(rootProject.file("src/main/templates"))
    into(layout.buildDirectory.dir("generated/sources/modMetadata"))
}
sourceSets.main.get().resources.srcDir(generateModMetadata)
neoForge.ideSyncTask(generateModMetadata)

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.compilerArgs.add("-Xlint:deprecation")
}

// Put every finished jar into build/libs of the root project, so one
// "./gradlew build" leaves all of them in one place.
tasks.named<Jar>("jar") {
    destinationDirectory = rootProject.layout.buildDirectory.dir("libs")
    from(rootProject.file("LICENSE"))
}
tasks.named<Jar>("sourcesJar") { from(rootProject.file("LICENSE")) }
