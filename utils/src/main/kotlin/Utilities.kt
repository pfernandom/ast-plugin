package org.example.utils

import kotlinx.datetime.*
import kotlinx.serialization.Serializable
import kotlinx.coroutines.*

import org.gradle.tooling.GradleConnector
import org.gradle.tooling.model.GradleProject
import org.gradle.tooling.model.build.BuildEnvironment
import org.gradle.tooling.model.eclipse.EclipseProject
import spoon.Launcher
import java.io.File
import java.nio.file.Files
import java.nio.file.Path
import kotlin.apply
import kotlin.io.path.Path
import kotlin.io.path.isDirectory

fun astProject() {
    val projectLocation = "/Users/pedro/Code/Java/authoring-tutorial"
//    val projectLocation = "/Users/pedro/Code/Projects/ast-plugin"
    val projectDir = File(projectLocation)

    val rootProject = GradleConnector.newConnector()
        .forProjectDirectory(projectDir)
        .connect()

//    val subprojects = rootProject.getModel(GradleProject::class.java)
//        .children
//        .flatMap {
//            buildSet {
//                addAll(it.children)
//                add(it)
//            }
//        }
//        .mapNotNull {
//            Files.find(it.path, 25, {
//                it.name.contains(".java")
//            })
//                .filter {  }
//        }

    val sources = resolveSourceDirs(
        rootProject.getModel(EclipseProject::class.java)
    ) { sourceDir ->
        sourceDir.toString().let {
            it.contains("java") || it.contains("kotlin")
        }
    }


    val model = Launcher().apply {
//            addInputResource(File(projectDir, "src/main/java").absolutePath)
        sources.forEach { projectSource ->
            addInputResource(projectSource.toString())
        }
        environment.complianceLevel = 17
        environment.sourceClasspath = rootProject
            .use { connection ->
                connection.getModel(EclipseProject::class.java)
                    .classpath
                    .mapNotNull { it.file }
                    .map { it.absolutePath }
                    .distinct()
                    .toTypedArray()
            }
    }.buildModel()

    model.allModules.forEach {
        println("Module: ${it.simpleName}")
    }

    model.allTypes.forEach {
        println("type: ${it.simpleName}")
    }

}


fun resolveSourceDirs(child: EclipseProject, isSourceDir: (Path) -> Boolean): List<Path> =
    child.sourceDirectories.mapNotNull {
        val sourcePath = Path(child.projectDirectory.resolve(it.path).path)
        if (isSourceDir(sourcePath)) sourcePath else null
    } + buildList {
        child.children.forEach {
            addAll(resolveSourceDirs(it, isSourceDir))
        }
    }


@Serializable
class Printer(val message: String) {
    fun printMessage() = runBlocking {
        val now: Instant = Clock.System.now()
        launch {
            delay(1000L)
            println(now.toString())
        }
        println(message)
    }
}
