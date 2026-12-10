package bloom.core.mongo

/**
 * Encompasses the name of mongo database collection for the 4 base collections.
 */
data class MongoCollections(
    // core collection
    val userAccount: String,
    val serverObjects: String,

    // domain server collection
    val websiteSession: String,

    // domain collection
    val profiles: String,
    val topic: String,
    val reply: String,
    val likes: String,
    val spaces: String,
    val sections: String,
    val news: String
)

val RuntimeMongoCollections = MongoCollections(
    userAccount = "user_account",
    serverObjects = "server_objects",

    websiteSession = "website_session",

    profiles = "profiles",
    topic = "topic",
    reply = "reply",
    likes = "likes",
    spaces = "spaces",
    sections = "sections",
    news = "news"
)
