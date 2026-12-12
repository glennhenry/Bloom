package bloom.core.devtools.commands

import bloom.core.context.ServerContext
import bloom.core.mongo.RuntimeMongoCollections
import bloom.core.mongo.collection.UserAccount
import bloom.internet.news.News
import bloom.kpop.cafe.collection.LatestSectionPostInfo
import bloom.kpop.cafe.collection.Section
import bloom.kpop.cafe.collection.Space
import bloom.kpop.cafe.likes.Likes
import bloom.kpop.cafe.reply.Comment
import bloom.kpop.cafe.reply.Reply
import bloom.kpop.cafe.topic.LatestPostInfo
import bloom.kpop.cafe.topic.PostInfoType
import bloom.kpop.cafe.topic.Topic
import bloom.profile.model.*
import com.mongodb.kotlin.client.coroutine.MongoDatabase
import encore.EncoreDatabaseConfig
import encore.backstage.command.Command
import encore.backstage.command.types.Argument
import encore.backstage.command.types.ArgumentInputs
import encore.backstage.command.types.CommandResult
import encore.fancam.Fancam
import encore.utils.types.onFail
import encore.utils.xml.XmlNode
import java.io.File

/**
 * Command used to setup the website with a dummy database using dummy contents.
 *
 * Actions:
 * 1. Drop every existing collection in the currently used database
 *    [EncoreDatabaseConfig.dbName].
 * 2. Setup the database by inserting dummy data.
 *
 * **Important: This command will reset your database!**
 * If you want to keep the current database, back it up by changing
 * the database name in `venue.xml`.
 *
 * To avoid duplicate unique ID and keys, it reset the database and restarts
 * it from scratch.
 *
 * This is used for testing purpose to fill up the website with dummy data.
 * It includes fake accounts, topics, replies, comments, and other
 * activity in the website.
 *
 * The dummy data came from `assets/init` which may be generated
 * from `Tools.kt`, utilizing various DSL builder in `bloom.authoring` packaage.
 */
class DummyDatabaseCommand(private val db: MongoDatabase) : Command {
    override val id: String = "dummy-setup"
    override val name: String = "Dummy setup"
    override val description: String = """
        Command used to setup the website with a dummy database using dummy contents.
        
        Actions:
        1. Drop every existing collection in the currently used database
           [EncoreDatabaseConfig.dbName].
        2. Setup the database by inserting dummy data.
        
        **Important: This command will reset your database!**
        If you want to keep the current database, back it up by changing
        the database name in `venue.xml`.
        
        To avoid duplicate unique ID and keys, it reset the database and restarts
        it from scratch.
        
        This is used for testing purpose to fill up the website with dummy data.
        It includes fake accounts, topics, replies, comments, and other
        activity in the website.
        
        The dummy data came from `assets/init` which may be generated
        from `Tools.kt`, utilizing various DSL builder in `bloom.authoring` packaage.
    """.trimIndent()
    override val arguments: List<Argument> = emptyList()

    override suspend fun execute(
        serverContext: ServerContext,
        args: ArgumentInputs
    ): CommandResult {
        db.drop()
        serverContext.subunits.websiteSession.clearAllSessions()

        insertAccounts()

        insertSpaces()

        // insert cafe, then update section's latest post
        val [topics, replies] = insertCafe()
        val sections = readSections()
        val updatedSections = updateSections(topics, replies, sections)
        insertSections(updatedSections)

        // refresh collection subunit
        serverContext.subunits.collection.refreshCollection()
            .onFail { error("Error during call to CollectionSubunit.refreshCollection") }

        insertNews()

        Fancam.info { "Dummy setup completed." }
        return CommandResult.Success("Dummy setup completed.")
    }

    private suspend fun insertAccounts() {
        val accountsXml = XmlNode.fromFile(File("assets/init/accounts.xml"))

        val accounts = mutableListOf<UserAccount>()
        val profiles = mutableListOf<Profile>()

        for (item in accountsXml.children()) {
            val account = UserAccount(
                userId = item.attr("userId"),
                username = item["username"].value(),
                displayName = item["displayName"].value(),
                email = item["email"].value(),
                hashedPassword = item["password"].value(),
                registeredAt = item["activity"].attr("registeredAt").toLong(),
                lastActiveAt = item["activity"].attr("lastActiveAt").toLong(),
                extra = emptyMap()
            )
            val pf = item["profile"]
            val fp = pf["fan"]
            val gp = pf["gameProfile"]
            val level = gp["level"].value().split(",")
            val us = pf["stats"]
            val profile = Profile(
                userId = account.userId,
                username = account.username,
                displayName = account.displayName,
                avatarUrl = pf["avatarUrl"].value(),
                country = pf["country"].value(),
                birthday = pf["birthday"].value(),
                bio = pf["bio"].value(),
                fanProfile = FanProfile(
                    startedStan = fp["startedStan"].value(),
                    favoriteSong = fp["favoriteSong"].value(),
                    favoriteEra = fp["favoriteEra"].value(),
                    bias = fp["bias"].value().split(","),
                    story = fp["story"].value()
                ),
                gameProfile = GameProfile(
                    level = UserLevel(level[0].toInt(), level[1].toInt()),
                    coins = gp["coins"].value().toInt(),
                    badges = emptyList(),
                    achievements = emptyList()
                ),
                blockedUsers = emptyList(),
                stats = UsersStats(
                    numTopics = us.attr("numTopics").toInt(),
                    numReplies = us.attr("numReplies").toInt()
                )
            )
            accounts.add(account)
            profiles.add(profile)
        }

        // insert directly to collection
        // downside: any runtime side effect will not be reflected.
        db.getCollection<UserAccount>(RuntimeMongoCollections.userAccount)
            .insertMany(accounts)
        db.getCollection<Profile>(RuntimeMongoCollections.profiles)
            .insertMany(profiles)
    }

    private suspend fun insertCafe(): Pair<List<Topic>, List<Reply>> {
        val cafeXml = XmlNode.fromFile(File("assets/init/cafe.xml"))

        val topics = mutableListOf<Topic>()
        val replies = mutableListOf<Reply>()
        val likes = mutableListOf<Likes>()

        for (topic in cafeXml.children()) {
            val latest = topic["latestPost"]
            val topicId = topic.attr("topicId")

            // topic
            topics.add(
                Topic(
                    topicId = topicId,
                    sectionId = topic.attr("sectionId"),
                    title = topic["title"].value(),
                    authorId = topic["authorId"].value(),
                    content = topic["content"].value(),
                    likes = topic["stats"].attr("likes").toInt(),
                    replies = topic["stats"].attr("replies").toInt(),
                    postedDate = topic["stats"].attr("postedDate").toLong(),
                    latestPost = if (latest.hasChildren() && latest.hasAttributes()) {
                        LatestPostInfo(
                            postType = latest["postType"].value(),
                            postId = latest.attr("postId"),
                            authorId = latest["authorId"].value(),
                            postedDate = latest["postedDate"].value().toLong()
                        )
                    } else {
                        null
                    }
                )
            )

            // topic's like
            for (like in topic["likes"].children()) {
                likes.add(
                    Likes(
                        userId = like.attr("userId"),
                        postId = topicId,
                        castedAt = like.attr("castedAt").toLong()
                    )
                )
            }

            // replies
            for (reply in topic["replies"].children()) {
                val replyId = reply.attr("replyId")
                val comments = mutableListOf<Comment>()

                // reply's comments
                for (comment in reply["comments"].children()) {
                    comments.add(
                        Comment(
                            commentId = comment.attr("commentId"),
                            authorId = comment["authorId"].value(),
                            content = comment["content"].value(),
                            postedDate = comment["postedDate"].value().toLong()
                        )
                    )
                }

                replies.add(
                    Reply(
                        replyId = replyId,
                        topicId = topicId,
                        authorId = reply["authorId"].value(),
                        content = reply["content"].value(),
                        likes = reply["stats"].attr("likes").toInt(),
                        postedDate = reply["stats"].attr("postedDate").toLong(),
                        comments = comments
                    )
                )

                // reply's like
                for (like in reply["likes"].children()) {
                    likes.add(
                        Likes(
                            userId = like.attr("userId"),
                            postId = replyId,
                            castedAt = like.attr("castedAt").toLong()
                        )
                    )
                }
            }
        }

        // insert directly to collection
        // downside: any runtime side effect will not be reflected.
        //           e.g., account stats, server ranking, events
        db.getCollection<Topic>(RuntimeMongoCollections.topic)
            .insertMany(topics)
        db.getCollection<Reply>(RuntimeMongoCollections.reply)
            .insertMany(replies)
        db.getCollection<Likes>(RuntimeMongoCollections.likes)
            .insertMany(likes)

        return topics to replies
    }

    private suspend fun insertSpaces() {
        val spaceFile = File("assets/init/spaces.xml")

        val spaces = XmlNode.fromFile(spaceFile)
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

        db.getCollection<Space>(RuntimeMongoCollections.spaces)
            .insertMany(result)
    }

    private fun readSections(): List<Section> {
        val sectionFile = File("assets/init/sections.xml")

        val sections = XmlNode.fromFile(sectionFile)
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

    private fun updateSections(
        topics: List<Topic>,
        replies: List<Reply>,
        sections: List<Section>
    ): List<Section> {
        // Count topics per section
        val topicCounts = topics.groupingBy { it.sectionId }
            .eachCount()

        // Map topic ID to its section ID for reply's section lookup
        val topicSectionMap = topics.associate { it.topicId to it.sectionId }

        val latestPosts = mutableMapOf<String, LatestSectionPostInfo>()

        // Find latest post per section (topics)
        topics.forEach { topic ->
            val current = latestPosts[topic.sectionId]

            if (current == null || topic.postedDate > current.postedDate) {
                latestPosts[topic.sectionId] = LatestSectionPostInfo(
                    postType = PostInfoType.Topic,
                    topicId = topic.topicId,
                    replyId = null,
                    authorId = topic.authorId,
                    postedDate = topic.postedDate
                )
            }
        }

        // Find latest post per section (replies)
        replies.forEach { reply ->
            val sectionId = topicSectionMap[reply.topicId] ?: return@forEach
            val current = latestPosts[sectionId]

            if (current == null || reply.postedDate > current.postedDate) {
                latestPosts[sectionId] = LatestSectionPostInfo(
                    postType = PostInfoType.Reply,
                    topicId = reply.topicId,
                    replyId = reply.replyId,
                    authorId = reply.authorId,
                    postedDate = reply.postedDate
                )
            }
        }

        return sections.map { section ->
            section.copy(
                topicCounts = topicCounts[section.id] ?: 0,
                latestPost = latestPosts[section.id]
            )
        }
    }

    private suspend fun insertSections(sections: List<Section>) {
        db.getCollection<Section>(RuntimeMongoCollections.sections)
            .insertMany(sections)
    }

    private suspend fun insertNews() {
        val newsXml = XmlNode.fromFile(File("assets/init/news.xml"))

        val news = mutableListOf<News>()

        for (newsItem in newsXml.children()) {
            news.add(
                News(
                    newsId = newsItem.attr("newsId"),
                    categoryId = newsItem.attr("categoryId"),
                    tags = newsItem.attr("tags").split(","),
                    title = newsItem.attr("title"),
                    thumbnailUrl = newsItem.attr("thumbnailUrl"),
                    content = newsItem.value(),
                    publishedAt = newsItem.attr("publishedAt").toLong()
                )
            )
        }

        db.getCollection<News>(RuntimeMongoCollections.news)
            .insertMany(news)
    }
}
