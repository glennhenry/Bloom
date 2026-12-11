package bloom.authoring

import java.io.File

fun String.writeToFile(filename: String, outputDir: String = "assets/init") {
    File(outputDir).mkdirs()
    File(outputDir, filename).writeText(this)
}

fun String.indent(spaces: Int = 4): String = prependIndent(" ".repeat(spaces))

fun <T> Iterable<T>.joinXml(spaces: Int = 4, transform: (T) -> String): String =
    joinToString("\n") { transform(it).trimMargin().indent(spaces) }
