import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl
import java.security.MessageDigest

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.compose.compiler)
}

kotlin {
    @OptIn(ExperimentalWasmDsl::class)
    wasmJs {
        outputModuleName.set("marketlist")
        browser {
            commonWebpackConfig { outputFileName = "marketlist.js" }
        }
        binaries.executable()
    }

    sourceSets {
        wasmJsMain.dependencies {
            implementation(project(":shared"))
        }
    }
}

// Escribe en sw.js la lista de archivos que se guardan en el móvil y una versión que cambia con su contenido.
tasks.named("wasmJsBrowserDistribution") {
    val carpeta = layout.buildDirectory.dir("dist/wasmJs/productionExecutable")
    doLast {
        val raiz = carpeta.get().asFile
        val archivos = raiz.walkTopDown()
            .filter { it.isFile && it.name != "sw.js" && it.extension !in setOf("map", "txt") }
            .sortedBy { it.relativeTo(raiz).invariantSeparatorsPath }
            .toList()
        val resumen = MessageDigest.getInstance("SHA-256")
        archivos.forEach {
            resumen.update(it.relativeTo(raiz).invariantSeparatorsPath.encodeToByteArray())
            resumen.update(it.readBytes())
        }
        val version = resumen.digest().take(6).joinToString("") { "%02x".format(it) }
        val rutas = listOf("./") + archivos.map { it.relativeTo(raiz).invariantSeparatorsPath }
        val sw = raiz.resolve("sw.js")
        sw.writeText(
            sw.readText()
                .replace("__VERSION__", version)
                .replace("'__ARCHIVOS__'", rutas.joinToString(", ") { "'$it'" }),
        )
    }
}
