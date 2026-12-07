package configuration

import org.gradle.api.DefaultTask
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.provider.Property
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.OutputFile
import org.gradle.api.tasks.TaskAction

abstract class ClientRunnerTask : DefaultTask() {
    @get:OutputFile
    internal abstract val src: RegularFileProperty

    @get:OutputFile
    internal abstract val dst: RegularFileProperty

    @get:Input
    internal abstract val pkg: Property<String>

    @get:Input
    internal abstract val version: Property<String>

    @TaskAction
    fun generate() {
        val raw = src.get().asFile.readText()
        dst.get().asFile.writeText(content(raw))
    }

    /**
     * import kotlinx.serialization.json.Json
     * import majestic.config.ClientConfig
     *
     *
     * fun configuration(): ClientConfig = serializer.decodeFromString(ClientConfig.serializer(), json)
     */
    private fun content(raw: String) = buildString {
        appendLine("package ${pkg.get()}")
        appendLine()
        appendLine("import kotlinx.serialization.json.Json")
        appendLine("import majestic.config.ClientConfig")
        appendLine()
        appendLine(
            """       
            fun configuration(codec: Json): ClientConfig = codec.decodeFromString(
                deserializer = ClientConfig.serializer(),
                string = ${raw.split("\n").joinToString(prefix = "\"\"\"", separator = " ", postfix = "\"\"\"") { it.trim() }}
            )
            
            val ClientConfig.version: String get() = "${version.get()}"
        """.trimIndent()
        )
    }
}