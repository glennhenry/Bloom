package bloom.core.devtools.commands

import bloom.core.context.ServerContext
import bloom.core.mongo.RuntimeMongoCollections
import bloom.kpop.cafe.collection.Section
import bloom.kpop.cafe.collection.Space
import bootstrap.CodecRegistry
import com.mongodb.kotlin.client.coroutine.MongoClient
import encore.EncoreDatabaseConfig
import encore.backstage.command.Command
import encore.backstage.command.types.Argument
import encore.backstage.command.types.ArgumentInputs
import encore.backstage.command.types.CommandResult
import encore.utils.types.onFail
import encore.utils.xml.XmlNode
import encore.venue.Venue
import kotlinx.coroutines.flow.toList
import java.io.File

/**
 * Command used to setup database for Bloom.
 *
 * The setup for database includes:
 * 1. Creating the database if not already exist (uses [EncoreDatabaseConfig.dbName]).
 * 2. Preparing two collections of `spaces` and `sections` for cafe.
 *
 * This command won't do anything if both `spaces` and `sections`
 * collection already exists.
 */
class SetupDatabaseCommand(private val mongoClient: MongoClient) : Command {
    override val id: String = "setupdb"
    override val name: String = "Setup DB"
    override val description: String = """
        Command used to setup database for Bloom.
        
        The setup for database includes:
        1. Creating the database if not already exist (uses [EncoreDatabaseConfig.dbName]).
        2. Preparing two collections of `spaces` and `sections` for cafe.
        
        This command won't do anything if both `spaces` and `sections`
        collection already exists.
    """.trimIndent()
    override val arguments: List<Argument> = emptyList()

    override suspend fun execute(
        serverContext: ServerContext,
        args: ArgumentInputs
    ): CommandResult {
        val db = mongoClient.getDatabase(Venue.encore.database.dbName)
            .withCodecRegistry(CodecRegistry)

        val spaceCollection = db.getCollection<Space>(RuntimeMongoCollections.spaces)
        if (spaceCollection.find().toList().isEmpty()) {
            // setup spaces
            val spaceFile = File("assets/init/spaces.xml").also {
                if (!it.exists()) {
                    return CommandResult.ExecutionFailure("assets/spaces.xml does not exist")
                }
            }
            val spaces = readSpacesXml(spaceFile)
            spaceCollection.insertMany(spaces)
        }

        val sectionCollection = db.getCollection<Section>(RuntimeMongoCollections.sections)
        if (sectionCollection.find().toList().isEmpty()) {
            // setup sections
            val sectionFile = File("assets/init/sections.xml").also {
                if (!it.exists()) {
                    return CommandResult.ExecutionFailure("assets/sections.xml does not exist")
                }
            }
            val sections = readSectionsXml(sectionFile)
            sectionCollection.insertMany(sections)
        }

        // refresh collection subunit
        serverContext.subunits.collection.refreshCollection()
            .onFail { error("Error during call to CollectionSubunit.refreshCollection") }

        return CommandResult.Success("Inserted space and sections successfully")
    }

    private fun readSpacesXml(file: File): List<Space> {
        val spaces = XmlNode.fromFile(file)
        val result = mutableListOf<Space>()

        for (space in spaces.children()) {
            result.add(
                Space(
                    id = space.attr("id"),
                    name = space.value(),
                    order = space.attr("order").toInt()
                )
            )
        }

        return result
    }

    private fun readSectionsXml(file: File): List<Section> {
        val sections = XmlNode.fromFile(file)
        val result = mutableListOf<Section>()

        for (section in sections.children()) {
            result.add(
                Section(
                    id = section.attr("id"),
                    spaceId = section.attr("spaceId"),
                    name = section["name"].value(),
                    description = section["description"].value(),
                    order = section.attr("order").toInt(),
                    topicCounts = 0,
                    latestPost = null
                )
            )
        }

        return result
    }
}
