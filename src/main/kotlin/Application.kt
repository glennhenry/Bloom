import bloom.ProjectIdentity
import bloom.activity.ActivityReceiver
import bloom.auth.AuthApiRoutes
import bloom.auth.AuthPageRoutes
import bloom.core.context.RealContextFactory
import bloom.core.context.ServerContext
import bloom.core.definition.XmlDataSource
import bloom.core.devtools.commands.*
import bloom.core.devtools.commands.DummyDatabaseCommand
import bloom.core.mongo.RuntimeMongoCollections
import bloom.core.web.SiteRoutes
import bloom.core.web.fileRoutes
import bloom.internet.news.NewsRoutes
import bloom.kpop.cafe.CafeRoutes
import bloom.lobby.LobbyRoutes
import bloom.lobby.activityFeed.FeedStringsLoader
import bloom.profile.ProfileRoutes
import bootstrap.*
import com.mongodb.ConnectionString
import com.mongodb.MongoClientSettings
import com.mongodb.kotlin.client.coroutine.MongoClient
import com.mongodb.kotlin.client.coroutine.MongoDatabase
import encore.EncoreIdentity
import encore.EncoreIdentity.celebrate
import encore.backstage.BackstageRoutes
import encore.backstage.command.ExampleCommand
import encore.backstage.command.core.*
import encore.definition.DataReference
import encore.fancam.Fancam
import encore.fancam.Tags
import encore.fancam.formatter.colorizeSegmentFg
import encore.fancam.impl.OfficialFancam
import encore.route.guard.DefaultSecurity
import encore.subunit.scope.ServerScope
import encore.time.TimeCenter
import encore.time.source.SystemTimeSource
import encore.venue.Venue
import io.ktor.server.engine.*
import io.ktor.server.netty.*
import io.ktor.server.routing.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.modules.SerializersModule
import org.bson.Document
import java.time.LocalDate
import java.time.ZoneId
import java.util.concurrent.ConcurrentHashMap

var runningSince: Long = 0
val SystemTimezone: ZoneId = ZoneId.systemDefault()

/**
 * Application entry point, includes Ktor and framework
 * configuration, startup, and other setup.
 */
fun main() = runBlocking {
    // read ENV and variables
    Venue.prepare()

    // override Ktor dev mode with the framework custom config
    System.setProperty("io.ktor.development", Venue.encore.devMode.toString())

    // install system time
    TimeCenter.update(source = SystemTimeSource())

    // configure fancam (logger)
    val fancam = OfficialFancam(Venue.encore.fancam)
    Fancam.initialize(fancam)
    if (Venue.encore.devMode) {
        Fancam.info(Tags.Startup) {
            "Running server on ${colorizeSegmentFg(33, "development mode")} (developmentMode=true)"
        }
    } else {
        Fancam.info(Tags.Startup) {
            "Running server on ${colorizeSegmentFg(130, "production mode")} (developmentMode=false)"
        }
    }

    // configure security
    val bannedAddresses = mutableSetOf<String>()
    val security = DefaultSecurity(bannedAddresses, TimeCenter.source)
    val (mongoc, mongoDatabase) = configureDatabase()

    // creates a coroutine scope for the app
    val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    val serverSubunitScope = ServerScope

    // create server context
    val serverContext = RealContextFactory(RuntimeMongoCollections, mongoDatabase)
        .serverContext(appScope, serverSubunitScope)

    // ephemeral token storage for /backstage entry
    val backstageToken = ConcurrentHashMap<String, Long>()

    // launch Ktor web server
    embeddedServer(
        factory = Netty,
        host = Venue.encore.server.host,
        port = Venue.encore.server.port,
        watchPaths = listOf("classes")
    ) {
        setupKtor(
            module = SerializersModule { },
            security = security
        )

        // install routes
        routing {
            fileRoutes()
            with(BackstageRoutes(serverContext, backstageToken)) { install() }
            with(SiteRoutes(serverContext)) { install() }
            with(LobbyRoutes(serverContext)) { install() }
            with(AuthPageRoutes(serverContext)) { install() }
            with(AuthApiRoutes(serverContext)) { install() }
            with(CafeRoutes(serverContext)) { install() }
            with(ProfileRoutes(serverContext)) { install() }
            with(NewsRoutes(serverContext)) { install() }
        }
    }.start()

    // initialize fancam's ws manager
    fancam.wsManager = serverContext.webSocketManager

    // register handlers for WebSocket
    websocketHandlers(serverContext)

    // register commands
    commandHandlers(fancam, serverContext, mongoc, mongoDatabase)

    // register activity receivers
    activityReceivers(serverContext)

    // register data definitions
    dataReference()

    // log startup
    logStartupInformation()

    // starts accepting terminal input
    acceptsTerminalInput(appScope, backstageToken)

    // prints encore banner
    println(EncoreIdentity.banner(ProjectIdentity))
    celebrate(LocalDate.now(SystemTimezone))
    runningSince = TimeCenter.now()

    // install shutdown hook
    shutdownHook(appScope, serverSubunitScope, serverContext.subunits)
}

suspend fun configureDatabase(): Pair<MongoClient, MongoDatabase> {
    val mongoc = MongoClient.create(
        MongoClientSettings.builder()
            .applyConnectionString(ConnectionString(Venue.encore.database.dbUrl))
            .codecRegistry(CodecRegistry)
            .build()
    )
    val testDb = mongoc.getDatabase("admin")
    val commandResult = testDb.runCommand(Document("ping", 1))
    Fancam.info(Tags.Startup) { "MongoDB connection successful: $commandResult" }
    val db = mongoc.getDatabase(Venue.encore.database.dbName)
        .withCodecRegistry(CodecRegistry)
    return mongoc to db
}

fun websocketHandlers(serverContext: ServerContext) {
    with(serverContext.webSocketManager) {
        // registerHandler()
    }
}

fun commandHandlers(fancam: OfficialFancam, serverContext: ServerContext, mongoc: MongoClient, db: MongoDatabase) {
    with(serverContext.commandDispatcher) {
        register(ExampleCommand())
        register(GetLogsCommand(fancam))
        register(GetRuntimeInfoCommand())
        register(MemoryStatsCommand())
        register(ShutdownCommand())
        register(GetVenueCommand())
        register(ServerTimeCommand())
        register(ListSessionCommand())
        register(VerifySessionCommand())
        register(ListWebSocketClientCommand())
        register(ListActsCommand())
        register(GetActsCommand())
        register(StopActsCommand())
        register(GetEasyStorageItemCommand())
        register(PeekEasyStorageCommand())
        register(ClearSessionCommand())
        // project
        register(DummyDatabaseCommand(db))
        register(SetupDatabaseCommand(mongoc))
        register(ResetDatabaseCommand(mongoc))
        register(ClearWebSessionCommand())
        register(ListWebSessionCommand())
        register(GetWebSessionCommand())
    }
}

fun activityReceivers(serverContext: ServerContext) {
    with(serverContext.subunits.activity) {
        serverContext.subunits.all().forEach {
            if (it is ActivityReceiver) {
                register(it)
            }
        }
        // add other subunits here...
    }
}

fun dataReference() {
    DataReference.initialize {
        add(XmlDataSource("assets/feed-strings.xml"), FeedStringsLoader())
    }
}
