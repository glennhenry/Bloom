package bloom.core.devtools.commands

import bloom.core.context.ServerContext
import bootstrap.CodecRegistry
import com.mongodb.kotlin.client.coroutine.MongoClient
import encore.EncoreDatabaseConfig
import encore.backstage.command.Command
import encore.backstage.command.types.Argument
import encore.backstage.command.types.ArgumentInputs
import encore.backstage.command.types.CommandRequest
import encore.backstage.command.types.CommandResult
import encore.venue.Venue

/**
 * Command to reset database and re-setup it after.
 *
 * Actions:
 * 1. Drop every existing collection in the currently used database
 *    [EncoreDatabaseConfig.dbName].
 * 2. Re-setup the database after using [SetupDatabaseCommand].
 *
 * **Important: This command will reset your database!**
 * If you want to keep the current database, back it up by changing
 * the database name in `venue.xml`.
 *
 * This is typically used to delete the dummy contents created from
 * [DummyDatabaseCommand].
 *
 * Afterward, it will call database setup action. It does not re-setup
 * every collection of the server, such as the [ServerObjects] collection.
 * For full re-setup, restart the server instead.
 */
class ResetDatabaseCommand(private val mongoClient: MongoClient) : Command {
    override val id: String = "resetdb"
    override val name: String = "Reset DB"
    override val description: String = """
        Command to reset database and re-setup it after.
        
        Actions:
        1. Drop every existing collection in the currently used database
           [EncoreDatabaseConfig.dbName].
        2. Re-setup the database after using [SetupDatabaseCommand].
        
        **Important: This command will reset your database!**
        If you want to keep the current database, back it up by changing
        the database name in `venue.xml`.
        
        This is typically used to delete the dummy contents created from
        [DummyDatabaseCommand].
        
        Afterward, it will call database setup action. It does not re-setup
        every collection of the server, such as the [ServerObjects] collection.
        For full re-setup, restart the server instead.
    """.trimIndent()
    override val arguments: List<Argument> = emptyList()

    override suspend fun execute(
        serverContext: ServerContext,
        args: ArgumentInputs
    ): CommandResult {
        val db = mongoClient.getDatabase(Venue.encore.database.dbName)
            .withCodecRegistry(CodecRegistry)
        db.drop()
        serverContext.subunits.websiteSession.clearAllSessions()
        val res = serverContext.commandDispatcher.handleCommand(
            CommandRequest("setupdb", emptyMap()), serverContext
        )
        return CommandResult.Success(
            "Dropped successfully; setup=${res.message}"
        )
    }
}
