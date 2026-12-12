package encoreTest.definition

import encore.definition.DataDefinition
import encore.definition.DataReference
import encore.definition.FileDataLoader
import encore.definition.FileDataSource
import testUtils.assertDoesNotFail
import java.io.File
import java.io.InputStream
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * Aggregate tests for [DataReference] and examples of
 * - [FileDataSource]
 * - [FileDataLoader]
 * - [DataDefinition]
 *
 * Test points:
 * - [DataReference.initialize]
 * - [DataReference.get]
 * - DataReference's definition lookup
 *
 * Tests for data source or loader should be made separate.
 */
class DataReferenceTest {
    @Test
    fun `initialize and lookup data definitions works correctly`() {
        val tempResFile = File.createTempFile("test", ".ini").also { it.deleteOnExit() }
        tempResFile.writeText(
            """
            hello=1
            world=2
            kotlin=3
            ktor=4
        """.trimIndent()
        )

        val source = IniDataSource(tempResFile.path)
        val loader = IniDataLoader()

        DataReference.initialize {
            add(source, loader)
        }

        assertDoesNotFail {
            // uninitialized registry would throw error
            DataReference.registry.size
        }

        assertDoesNotFail {
            val definition = DataReference.get<PlainTextDefinition>()

            assertEquals(1, definition.get("hello"))
            assertEquals(2, definition.get("world"))
            assertEquals(3, definition.get("kotlin"))
            assertEquals(4, definition.get("ktor"))
            assertEquals(null, definition.get("asdf"))
        }
    }
}

/**
 * Example implementation of [FileDataSource] format.
 *
 * This file extension is ".ini" and it simply reads
 * the text without additional decoding.
 *
 * Generally, content retrieval goes through [readText].
 */
class IniDataSource(override val path: String) : FileDataSource {
    override fun readText(): String {
        return File(path).readText()
    }

    override fun readBytes(): ByteArray {
        return File(path).readBytes()
    }

    override fun asFile(): File {
        TODO("Not yet implemented")
    }

    override fun asInputStream(): InputStream {
        TODO("Not yet implemented")
    }
}

/**
 * Example loader for the [IniDataSource] data resources.
 *
 * The `.ini` format is just "<property>=<number>".
 *
 * This loader only produces a single definition which is [PlainTextDefinition].
 */
class IniDataLoader : FileDataLoader {
    private val map = mutableMapOf<String, Int>()

    override fun produce(source: FileDataSource): List<DataDefinition> {
        val text = source.readText()
        for (line in text.lines()) {
            val group = line.split("=")
            if (group.size != 2) continue
            map[group[0]] = group[1].toInt()
        }
        return listOf(PlainTextDefinition(map))
    }
}

/**
 * Example implementation of [DataDefinition].
 *
 * In this case, the definition provides a lookup of value.
 */
class PlainTextDefinition(private val input: Map<String, Int>) : DataDefinition {
    fun get(key: String): Int? {
        return input[key]
    }
}
