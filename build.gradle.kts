import org.jetbrains.gradle.ext.settings
import org.jetbrains.gradle.ext.taskTriggers
import com.matyrobbrt.registrationutils.gradle.RegistrationUtilsExtension.SubProject.Type

plugins {
    alias(libs.plugins.moddevgradle) apply false
    alias(libs.plugins.loom) apply false

    alias(libs.plugins.minotaur) apply false
    alias(libs.plugins.curseforgegradle) apply false
    alias(libs.plugins.ideaext)
    alias(libs.plugins.spotless)

    id("com.matyrobbrt.mc.registrationutils") version "1.21.0-0.2.2"

    id("project-setup") apply false
    id("setup-refactoring")
}

registrationUtils {
    // Relocate away from project group net.id so packages are not shared with the mod module.
    group("net.id.paradise_lost.registration")
    // Avoid putting the joined GAMELIBRARY jar on runtimeClasspath (module clash with shaded jar).
    // Loader projects manually call reg.configureJarTask(jar) to shade instead.
    addDependencies(false)
    projects {
        register("fabric") { type.set(Type.FABRIC) }
        register("neoforge") { type.set(Type.NEOFORGE) }
        register("common") { type.set(Type.COMMON) }
    }
}

idea.project.settings.taskTriggers.beforeSync(tasks.getByName("refactorOnInitialSetup"))

repositories {
    mavenCentral()
}

spotless {
    java {
        target(
            "common/src/*/java/**/*.java",
            "fabric/src/*/java/**/*.java",
            "neoforge/src/*/java/**/*.java"
        )
        toggleOffOn()
        removeUnusedImports()
        importOrder("", "javax|java", "\\#")
        eclipse("4.41").configFile(rootProject.file("config/spotless/eclipse-formatter.xml"))
        // a bit of custom formatting. I hate regex
        replaceRegex(
            "StreamCodec.composite pairs",
            "(StreamCodec\\.(?:<[^\\n;()]+>)?composite\\(|(?!\\A)\\G)(\\n( +)(?! )(?:(?!/[/*])[^\\n])+,)\\n\\3((?:[\\w.]+::\\w+|\\w+ -> \\w+(?:\\.\\w+(?:\\(\\))?)*),)(?=\\n)",
            "$1$2 $4"
        )
        trimTrailingWhitespace()
        endWithNewline()
    }
}
