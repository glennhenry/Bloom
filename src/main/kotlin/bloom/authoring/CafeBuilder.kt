package bloom.authoring

import bloom.kpop.cafe.likes.Likes
import bloom.kpop.cafe.reply.Comment
import bloom.kpop.cafe.reply.Reply
import bloom.kpop.cafe.topic.LatestPostInfo
import bloom.kpop.cafe.topic.PostInfoType
import bloom.kpop.cafe.topic.Topic
import encore.utils.identifier.Ids

/**
 * DSL system to author cafe contents.
 *
 * The DSL is done in hierarchical manner:
 *
 * - [topic] to create topic.
 * - Inside the topic, initialize topic's like and replies.
 * - Inside each reply, initalize reply's like and comments.
 *
 * Example:
 *
 * ```kt
 * CafeBuilder().apply {
 *     topic(
 *         sectionId = "kep1er",
 *         authorId = acc.get(1),
 *         title = "Yujin fancam request",
 *         content = "Hello, I need help looking for Yujin fancam."
 *     ) {
 *         like(acc.get(3))
 *         like(acc.get(5))
 *         reply(acc.get(2), "I'm looking for that too") {
 *             like(acc.get(1))
 *             like(acc.get(3))
 *             comment(acc.get(3), "Me too, please")
 *         }
 *         reply(acc.get(7), "Here's your fancam 💩")
 *     }
 * }
 * ```
 *
 * @param startEpochMs Initialize timestamp for internal tick system used
 *                     for cafe's content posted date.
 *                     The default starts from 'Wed Dec 09 2026 07:06:40.000'.
 */
class CafeBuilder(startEpochMs: Long = 1_796_800_000_000L) {
    private var clock = startEpochMs

    val topics = linkedMapOf<String, Topic>()
    val replies = linkedMapOf<String, Reply>()
    val topicLikes = mutableListOf<Likes>()
    val replyLikes = mutableListOf<Likes>()

    private fun tick(minutes: Int = 5): Long {
        clock += minutes * 60_000L
        return clock
    }

    /**
     * Build a topic in [sectionId], by [authorId], with [title] and [content].
     *
     * Initialize the topic's like and replies inside the [init] block.
     */
    fun topic(
        sectionId: String,
        authorId: String,
        title: String,
        content: String,
        init: TopicScope.() -> Unit = {}
    ) {
        val topicId = Ids.uuid()
        val createdAt = tick(15)
        val scope = TopicScope(topicId, sectionId, authorId, title, content, createdAt)
        scope.init()
        val topic = scope.build()
        topics[topicId] = topic
    }

    /**
     * DSL scope to build individual [Topic].
     *
     * - [like] to associate a like from a user to this topic.
     * - [reply] to add a reply to this topic.
     */
    inner class TopicScope(
        private val topicId: String,
        private val sectionId: String,
        private val authorId: String,
        private val title: String,
        private val content: String,
        private val postedDate: Long
    ) {
        private var likeCount = 0
        private var replyCount = 0
        private var latestPost: LatestPostInfo? = null

        /**
         * Creates a like of [userId] to this topic.
         */
        fun like(userId: String) {
            likeCount++
            topicLikes += Likes(postId = topicId, userId = userId, castedAt = tick(2))
        }

        /**
         * Creates a reply from [replyAuthorId] with [content] and initialize
         * the reply in the [init] block.
         */
        fun reply(replyAuthorId: String, content: String, init: ReplyScope.() -> Unit = {}) {
            val replyId = Ids.uuid()
            val replyDate = tick(10)
            replyCount++

            val replyScope = ReplyScope(replyId, topicId, replyAuthorId, content, replyDate)
            replyScope.init()

            replies[replyId] = replyScope.build()
            latestPost = LatestPostInfo(
                postId = replyId,
                postType = PostInfoType.Reply,
                authorId = replyAuthorId,
                postedDate = replyDate
            )
        }

        /**
         * Build into a [Topic]. Not meant to be called manually.
         */
        fun build() = Topic(
            topicId = topicId,
            sectionId = sectionId,
            title = title,
            authorId = authorId,
            content = content,
            likes = likeCount,
            replies = replyCount,
            postedDate = postedDate,
            latestPost = latestPost
        )
    }

    /**
     * DSL scope to build individual [Reply].
     *
     * - [like] to associate a like from a user to this reply.
     * - [comment] to add a comment to this reply.
     */
    inner class ReplyScope(
        private val replyId: String,
        private val topicId: String,
        private val authorId: String,
        private val content: String,
        private val postedDate: Long
    ) {
        private var likeCount = 0
        private val comments = mutableListOf<Comment>()

        /**
         * Creates a like of [userId] to this reply.
         */
        fun like(userId: String) {
            likeCount++
            replyLikes += Likes(postId = replyId, userId = userId, castedAt = tick(1))
        }

        /**
         * Creates a comment from [commentAuthorId] with [content].
         */
        fun comment(commentAuthorId: String, content: String) {
            val commentId = Ids.uuid()
            val commentDate = tick(3)
            comments += Comment(commentId, commentAuthorId, content, commentDate)
        }

        /**
         * Build into a [Reply]. Not meant to be called manually.
         */
        fun build() = Reply(
            replyId = replyId,
            topicId = topicId,
            authorId = authorId,
            content = content,
            likes = likeCount,
            postedDate = postedDate,
            comments = comments
        )
    }
}
