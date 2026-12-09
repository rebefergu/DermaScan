import org.jetbrains.compose.desktop.application.dsl.TargetFormat
import java.util.zip.ZipEntry
import java.util.zip.ZipFile
import java.util.zip.ZipOutputStream

plugins {
    alias(libs.plugins.kotlinJvm)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
}

/*
 * Arreglo para escritorio: la librería firebase-java-sdk (la que usa Firebase en escritorio)
 * trae dentro una copia antigua de las clases "androidx.savedstate". Esa copia choca con la
 * versión que necesita Compose y la ventana se cerraba con un NoSuchFieldError.
 * Esta transformación quita esas clases del jar de Firebase, para que se use solo la buena.
 */
abstract class QuitarSavedStateDeFirebase : TransformAction<TransformParameters.None> {
    @get:InputArtifact
    abstract val inputArtifact: Provider<FileSystemLocation>

    override fun transform(outputs: TransformOutputs) {
        val entrada = inputArtifact.get().asFile
        if (!entrada.name.startsWith("firebase-java-sdk")) {
            outputs.file(inputArtifact)
            return
        }
        val salida = outputs.file(entrada.nameWithoutExtension + "-sin-savedstate.jar")
        ZipFile(entrada).use { zip ->
            ZipOutputStream(salida.outputStream()).use { out ->
                zip.entries().asSequence()
                    .filterNot { it.name.startsWith("androidx/savedstate/") }
                    .forEach { e ->
                        out.putNextEntry(ZipEntry(e.name))
                        if (!e.isDirectory) zip.getInputStream(e).use { it.copyTo(out) }
                        out.closeEntry()
                    }
            }
        }
    }
}

val sinSavedState = Attribute.of("dermascan.sinSavedState", Boolean::class.javaObjectType)

dependencies {
    attributesSchema { attribute(sinSavedState) }
    artifactTypes.getByName("jar") { attributes.attribute(sinSavedState, false) }
    registerTransform(QuitarSavedStateDeFirebase::class) {
        from.attribute(sinSavedState, false).attribute(ArtifactTypeDefinition.ARTIFACT_TYPE_ATTRIBUTE, "jar")
        to.attribute(sinSavedState, true).attribute(ArtifactTypeDefinition.ARTIFACT_TYPE_ATTRIBUTE, "jar")
    }

    implementation(project(":shared"))

    implementation(compose.desktop.currentOs)
    implementation(libs.kotlinx.coroutinesSwing)

    implementation(libs.compose.uiToolingPreview)
}

// Se aplica a todos los classpath que se resuelven: el de "run" normal y también
// los que usa el botón Play con Hot Reload ("desktopApp [hot]").
configurations.configureEach {
    if (isCanBeResolved) attributes.attribute(sinSavedState, true)
}

compose.desktop {
    application {
        mainClass = "es.uam.esalud.dermascan.MainKt"

        nativeDistributions {
            targetFormats(TargetFormat.Dmg, TargetFormat.Msi, TargetFormat.Deb)
            packageName = "es.uam.esalud.dermascan"
            packageVersion = "1.0.0"
        }
    }
}
