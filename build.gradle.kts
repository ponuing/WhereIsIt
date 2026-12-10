@file:Suppress("UnstableApiUsage", "RedundantNullableReturnType")

import com.github.breadmoirai.githubreleaseplugin.GithubReleaseTask
import me.modmuss50.mpp.ReleaseType
import org.gradle.jvm.tasks.Jar
import org.ajoberstar.grgit.Grgit
import red.jackf.GenerateChangelogTask
import red.jackf.UpdateDependenciesTask

plugins {
    id("maven-publish")
    id("net.fabricmc.fabric-loom") version "1.19-SNAPSHOT"
    id("com.github.breadmoirai.github-release") version "2.4.1"
    id("org.ajoberstar.grgit") version "5.2.1"
    id("me.modmuss50.mod-publish-plugin") version "0.8.3"
}

val grgit: Grgit? = project.grgit
var canPublish = grgit != null && System.getenv("RELEASE") != null

fun getVersionSuffix(): String {
    return grgit?.branch?.current()?.name ?: "nogit+${properties["minecraft_version"]}"
}

group = properties["maven_group"]!!

if (System.getenv().containsKey("NEW_TAG")) {
    version = System.getenv("NEW_TAG").substring(1)
} else {
    val versionStr = "${properties["mod_version"]}+${properties["minecraft_version"]!!}"
    canPublish = false
    version = if (grgit != null) {
        "$versionStr+dev-${grgit.log()[0].abbreviatedId}"
    } else {
        "$versionStr+dev-nogit"
    }
}

repositories {

    // Parchment Mappings
    maven {
        name = "ParchmentMC"
        url = uri("https://maven.parchmentmc.org")
        content {
            includeGroup("org.parchmentmc.data")
        }
    }

    // Mod Menu, EMI
    maven {
        name = "TerraformersMC"
        url = uri("https://maven.terraformersmc.com/releases/")
        content {
            includeGroup("com.terraformersmc")
            includeGroup("dev.emi")
        }
    }

    // PB4 / Placeholder API
    maven {
        name = "Nucleoid"
        url = uri("https://maven.nucleoid.xyz/")
        content {
            includeGroup("eu.pb4")
            includeGroup("xyz.nucleoid")
        }
    }

    // JEI
    maven {
        name = "Jared"
        url = uri("https://maven.blamejared.com/")
        content {
            includeGroup("mezz.jei")
            includeGroupAndSubgroups("net.mezzdev")
        }
    }

    // REI
    maven {
        name = "Shedaniel"
        url = uri("https://maven.shedaniel.me")
        content {
            includeGroupAndSubgroups("me.shedaniel")
            includeGroup("dev.architectury")
        }
    }

    // YACL
    maven {
        name = "Xander Maven"
        url = uri("https://maven.isxander.dev/releases")
        content {
            includeGroupAndSubgroups("dev.isxander")
            includeGroupAndSubgroups("org.quiltmc")
        }
    }

    // YACL Snapshots
    maven {
        name = "Xander Snapshot Maven"
        url = uri("https://maven.isxander.dev/snapshots")
        content {
            includeGroup("dev.isxander")
            includeGroupAndSubgroups("org.quiltmc")
        }
    }

    // JEI
    maven {
        name = "Modrinth"
        url = uri("https://api.modrinth.com/maven")
        content {
            includeGroup("maven.modrinth")
        }
    }

    exclusiveContent {
        forRepository {
            ivy {
                name = "JackFredLibReleases"
                url = uri("https://github.com/ponuing/JackFredLib/releases/download")
                patternLayout { artifact("v${providers.gradleProperty("jackfredlib_version").get()}/[artifact]-[revision](-[classifier]).[ext]") }
                metadataSources { artifact() }
            }
        }
        filter { includeGroup("red.jackf.jackfredlib") }
    }
}

java {
    withSourcesJar()
}

tasks.withType<JavaCompile> {
    options.release.set(25)
}

loom {
    splitEnvironmentSourceSets()

    sourceSets["client"].java.exclude("red/jackf/whereisit/client/compat/recipeviewers/WhereIsItREIPlugin.java")

    mods {
        create("whereisit") {
            sourceSet(sourceSets["main"])
            sourceSet(sourceSets["client"])
        }
    }

    log4jConfigs.from(file("log4j2.xml"))

    runs.named("client") {
        programArgs("--username", "JackFred")
    }

    accessWidenerPath.set(file("src/main/resources/whereisit.accesswidener"))
}

dependencies {
    // To change the versions see the gradle.properties file
    minecraft("com.mojang:minecraft:${properties["minecraft_version"]}")
    implementation("net.fabricmc:fabric-loader:${properties["loader_version"]}")

    // JackFredLib is a jar-in-jar; compile classpath needs the published modules.
    api("red.jackf.jackfredlib:jackfredlib-base:1.4.1+${properties["minecraft_version"]}")
    api("red.jackf.jackfredlib:jackfredlib-colour:1.1.1+${properties["minecraft_version"]}")
    api("red.jackf.jackfredlib:jackfredlib-extracommandsourcedata:1.1.1+${properties["minecraft_version"]}")
    api("red.jackf.jackfredlib:jackfredlib-gps:1.0.7+${properties["minecraft_version"]}")
    api("red.jackf.jackfredlib:jackfredlib-lying:0.5.9+${properties["minecraft_version"]}")
    api("red.jackf.jackfredlib:jackfredlib-toasts:1.1.1+${properties["minecraft_version"]}")
    include(api("red.jackf.jackfredlib:jackfredlib:${properties["jackfredlib_version"]}")!!)

    implementation("net.fabricmc.fabric-api:fabric-api:${properties["fabric-api_version"]}")

    // Config
    implementation("dev.isxander:yet-another-config-lib:${properties["yacl_version"]}") {
        exclude(group = "com.terraformersmc", module = "modmenu")
    }

    // COMPATIBILITY
    compileOnly("com.terraformersmc:modmenu:${properties["modmenu_version"]}")
    localRuntime("com.terraformersmc:modmenu:${properties["modmenu_version"]}")

    // Recipe Viewer APIs
    // https://github.com/mezz/JustEnoughItems/issues/2891
    compileOnly("mezz.jei:jei-${properties["minecraft_version"]}-common-api:${properties["jei_version"]}")
    compileOnly("mezz.jei:jei-${properties["minecraft_version"]}-fabric-api:${properties["jei_version"]}")
    localRuntime("maven.modrinth:jei:${properties["jei_modrinth_id"]}")
    localRuntime("maven.modrinth:mezzconfig:2jLYB6UC") // 0.7.3 for Fabric 26.4
    //compileOnly("dev.architectury:architectury-fabric:21.0.2")

    // REI has no 26.3 build yet - disabled for this port
    //compileOnly("me.shedaniel:RoughlyEnoughItems-api-fabric:${properties["rei_version"]}")
    //compileOnly("me.shedaniel:RoughlyEnoughItems-default-plugin-fabric:${properties["rei_version"]}")
    //compileOnly("me.shedaniel:RoughlyEnoughItems-fabric:${properties["rei_version"]}")

    //compileOnly("dev.emi:emi-fabric:${properties["emi_version"]}:api")
    // compileOnly("dev.emi:emi-fabric:${properties["emi_version"]}")

    // Recipe Viewer Runtimes
    //localRuntime("me.shedaniel:RoughlyEnoughItems-fabric:${properties["rei_version"]}") {
    //    exclude(group = "net.fabricmc.fabric-api", module = "fabric-api")
    //}
    //modLocalRuntime("dev.emi:emi-fabric:${properties["emi_version"]}")
}

tasks.withType<ProcessResources>().configureEach {
    inputs.property("version", version)

    filesMatching("fabric.mod.json") {
        expand(inputs.properties)
    }
}

tasks.withType<JavaCompile>().configureEach {
    options.release.set(25)
    options.encoding = "UTF-8"
    options.compilerArgs.addAll(listOf(
        "-Xmaxerrs", "1000"
    ))

}

tasks.named<Jar>("sourcesJar") {
    dependsOn(tasks.classes)
    archiveClassifier.set("sources")
    from(sourceSets.main.get().allSource)
}

tasks.jar {
    from("LICENSE") {
        rename { "${it}_${properties["archivesBaseName"]}"}
    }
}

// configure the maven publication
publishing {
    publications {
        create<MavenPublication>("mavenJava") {
            from(components["java"])

            pom {
                name.set(project.properties["mod_name"].toString())
                description.set("Search for items in nearby inventories")
                url.set("https://github.com/ponuing/WhereIsIt")
                licenses {
                    license {
                        name.set("LGPL-3.0")
                        url.set("https://opensource.org/license/lgpl-3-0/")
                    }
                }
                developers {
                    developer {
                        name.set("ponuing")
                        url.set("https://github.com/ponuing")
                    }
                }
                scm {
                    connection.set("scm:git:git://github.com/ponuing/WhereIsIt.git")
                    developerConnection.set("scm:git:git://github.com/ponuing/WhereIsIt.git")
                    url.set("https://github.com/ponuing/WhereIsIt")
                }
            }
        }
    }

    repositories {
        // if not in CI we publish to maven local
        if (!System.getenv().containsKey("CI")) mavenLocal()

        if (canPublish) {
            maven {
                name = "GitHubPackages"
                url = uri("https://maven.pkg.github.com/ponuing/WhereIsIt")
                credentials {
                    username = System.getenv("GITHUB_ACTOR")
                    password = System.getenv("GITHUB_TOKEN")
                }
            }
        }
    }
}

if (canPublish) {
    val lastTag = if (System.getenv("PREVIOUS_TAG") == "NONE") null else System.getenv("PREVIOUS_TAG")
    val newTag = "v$version"

    var generateChangelogTask: TaskProvider<GenerateChangelogTask>? = null

    // Changelog Generation
    if (lastTag != null) {
        val changelogHeader = if (properties.containsKey("changelogHeaderAddon")) {
            val addonProp: String = properties["changelogHeaderAddon"]!!.toString()

            if (addonProp.isNotBlank()) {
                addonProp + "\n\n"
            } else {
                ""
            }
        } else {
            ""
        }

        generateChangelogTask = tasks.register<GenerateChangelogTask>("generateChangelog") {
            this.lastTag.set(lastTag)
            this.newTag.set(newTag)
            githubUrl.set(properties["github_url"]!!.toString())
            prefixFilters.set(properties["changelog_filter"]!!.toString().split(","))

            // Add a bundled block for each module version
            prologue.set(changelogHeader + """
				|Bundled:
				|  - JackFredLib: ${properties["jackfredlib_version"]}
				|  """.trimMargin())
        }
    }

    val changelogTextProvider = if (generateChangelogTask != null) {
        provider {
            generateChangelogTask.get().changelogFile.get().asFile.readText()
        }
    } else {
        provider {
            "No Changelog Generated"
        }
    }

    tasks.named<GithubReleaseTask>("githubRelease") {
        generateChangelogTask?.let { dependsOn(it) }

        authorization = System.getenv("GITHUB_TOKEN")?.let { "Bearer $it" }
        owner = properties["github_owner"]!!.toString()
        repo = properties["github_repo"]!!.toString()
        tagName = newTag
        releaseName = "${properties["mod_name"]} $newTag"
        targetCommitish = grgit!!.branch.current().name
        releaseAssets.from(
            tasks["jar"].outputs.files,
            tasks["sourcesJar"].outputs.files,
        )
        subprojects.forEach {
            releaseAssets.from(
                it.tasks["jar"].outputs.files,
                it.tasks["sourcesJar"].outputs.files,
            )
        }

        body = changelogTextProvider
    }

    // Mod Platforms
    if (listOf("CURSEFORGE_TOKEN", "MODRINTH_TOKEN").any { System.getenv().containsKey(it) }) {
        publishMods {
            changelog.set(changelogTextProvider)
            type.set(when(properties["release_type"]) {
                "release" -> ReleaseType.STABLE
                "beta" -> ReleaseType.BETA
                else -> ReleaseType.ALPHA
            })
            modLoaders.add("fabric")
            modLoaders.add("quilt")
            file.set(tasks.named<Jar>("jar").get().archiveFile)

            if (System.getenv().containsKey("CURSEFORGE_TOKEN") || dryRun.get()) {
                curseforge {
                    projectId.set("1368907")
                    accessToken.set(System.getenv("CURSEFORGE_TOKEN"))
                    properties["game_versions_curse"]!!.toString().split(",").forEach {
                        minecraftVersions.add(it)
                    }
                    displayName.set("${properties["prefix"]!!} ${properties["mod_name"]!!} ${version.get()}")
                    listOf("fabric-api", "yacl").forEach {
                        requires {
                            slug.set(it)
                        }
                    }
                    listOf("jei", "roughly-enough-items", "modmenu").forEach {
                        optional {
                            slug.set(it)
                        }
                    }
                    clientRequired = true
                    serverRequired = true
                }
            }
            if (System.getenv().containsKey("MODRINTH_TOKEN") || dryRun.get()) {
                modrinth {
                    accessToken.set(System.getenv("MODRINTH_TOKEN"))
                    projectId.set("Kaux9SLz")
                    properties["game_versions_mr"]!!.toString().split(",").forEach {
                        minecraftVersions.add(it)
                    }
                    displayName.set("${properties["mod_name"]!!} ${version.get()}")
                    listOf("fabric-api", "yacl").forEach {
                        requires {
                            slug.set(it)
                        }
                    }
                    listOf("jei", "rei", "modmenu").forEach {
                        optional {
                            slug.set(it)
                        }
                    }
                }
            }
        }
    }
}

tasks.register<UpdateDependenciesTask>("updateModDependencies") {
    mcVersion.set(properties["minecraft_version"]!!.toString())
    loader.set("fabric")
}
