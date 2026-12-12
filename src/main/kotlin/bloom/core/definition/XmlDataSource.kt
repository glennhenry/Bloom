package bloom.core.definition

import encore.definition.FileDataSource
import java.io.File
import java.io.InputStream

/**
 * Data source for `.xml` files.
 * - Load file located at [filePath] as-is.
 * - [readText] simply reads the file as UTF-8 string.
 */
class XmlDataSource(private val filePath: String) : FileDataSource {
    override val path: String = filePath

    override fun readText(): String {
        val file = File(filePath)
        if (!file.exists()) {
            error("File doesn't exist: '$filePath'")
        }
        return file.readText()
    }

    override fun readBytes(): ByteArray {
        error("Use readText() :)")
    }

    override fun asFile(): File {
        TODO("Not yet implemented")
    }

    override fun asInputStream(): InputStream {
        TODO("Not yet implemented")
    }
}
