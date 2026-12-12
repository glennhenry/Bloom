package bloom.core.devtools.dummy

import bloom.core.context.ServerContext
import bloom.core.mongo.RuntimeMongoCollections
import bloom.core.mongo.collection.UserAccount
import bloom.internet.news.News
import bloom.kpop.cafe.likes.Likes
import bloom.kpop.cafe.reply.Comment
import bloom.kpop.cafe.reply.Reply
import bloom.kpop.cafe.topic.LatestPostInfo
import bloom.kpop.cafe.topic.Topic
import bloom.profile.model.*
import com.mongodb.kotlin.client.coroutine.MongoDatabase
import encore.backstage.command.Command
import encore.backstage.command.types.Argument
import encore.backstage.command.types.ArgumentInputs
import encore.backstage.command.types.CommandResult
import encore.fancam.Fancam
import encore.utils.xml.XmlNode
import java.io.File

/**
 * A command used to prepare dummy contents for the website.
 *
 * For testing purposes, this command inserts dummy data into the database.
 * This includes accounts, topic posts, comments, replies, and other
 * activity around the website.
 *
 * The dummy data came from `assets/init` which may be generated
 * from `Tools.kt`, utilizing various DSL builder in `bloom.authoring`.
 *
 * Please ensure that the database is already set up
 * using the command 'Setup DB'.
 */
class DummySetupCommand(private val db: MongoDatabase) : Command {
    override val id: String = "dummy-setup"
    override val name: String = "Dummy setup"
    override val description: String = """
       A command used to prepare dummy contents for the website.

       For testing purposes, this command inserts dummy data into the database.
       This includes accounts, topic posts, comments, replies, and other
       activity around the website.

       The dummy data came from `assets/init` which may be generated
       from `Tools.kt`, utilizing various DSL builder in `bloom.authoring`.

       Please ensure that the database is already set up
       using the command 'Setup DB'.
    """.trimIndent()
    override val arguments: List<Argument> = emptyList()

    override suspend fun execute(
        serverContext: ServerContext,
        args: ArgumentInputs
    ): CommandResult {
        insertAccounts()
        insertCafe()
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

    private suspend fun insertCafe() {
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
