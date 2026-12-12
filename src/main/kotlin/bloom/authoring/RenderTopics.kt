package bloom.authoring

import bloom.kpop.cafe.likes.Likes
import bloom.kpop.cafe.reply.Comment
import bloom.kpop.cafe.reply.Reply
import bloom.kpop.cafe.topic.LatestPostInfo
import bloom.kpop.cafe.topic.Topic

/**
 * Render strings for `cafe.xml` which includes topics and all
 * its likes, replies, and comments.
 */
fun renderTopics(
    topics: Map<String, Topic>,
    replies: Map<String, Reply>,
    allTopicLikes: List<Likes>,
    allReplyLikes: List<Likes>
): String {
    if (topics.isEmpty()) return "<posts></posts>"
    return """
        |<posts>
        |${
        topics.values.joinXml(spaces = 4) { topic ->
            val topicLikes = allTopicLikes.filter { it.postId == topic.topicId }
            val topicReplies = replies.values.filter { it.topicId == topic.topicId }
            """
            |<topic topicId="${topic.topicId}" sectionId="${topic.sectionId}">
            |    <title>${topic.title}</title>
            |    <authorId>${topic.authorId}</authorId>
            |    <content>
            |        ${topic.content}
            |    </content>
            |    <stats likes="${topic.likes}" replies="${topic.replies}" postedDate="${topic.postedDate}"/>
            |${renderLatestPost(topic.latestPost).indent(4)}
            |${renderLikes(topicLikes).indent(4)}
            |${renderReplies(topicReplies, allReplyLikes).indent(4)}
            |</topic>
            """
        }
    }
        |</posts>
    """.trimMargin()
}

fun renderLatestPost(latestPostInfo: LatestPostInfo?): String {
    if (latestPostInfo == null) return "<latestPost></latestPost>"
    return """
        |<latestPost postId="${latestPostInfo.postId}">
        |    <postType>${latestPostInfo.postType}</postType>
        |    <authorId>${latestPostInfo.authorId}</authorId>
        |    <postedDate>${latestPostInfo.postedDate}</postedDate>
        |</latestPost>
    """.trimMargin()
}

fun renderLikes(likes: List<Likes>): String {
    if (likes.isEmpty()) return "<likes></likes>"
    return """
        |<likes>
        |${likes.joinXml(spaces = 4) { """|<like userId="${it.userId}" castedAt="${it.castedAt}"/>""" }}
        |</likes>
    """.trimMargin()
}

fun renderReplies(replies: List<Reply>, likes: List<Likes>): String {
    if (replies.isEmpty()) return "<replies></replies>"
    return """
        |<replies>
        |${
        replies.joinXml(spaces = 4) { reply ->
            val replyLikes = likes.filter { it.postId == reply.replyId }
            """
            |<reply replyId="${reply.replyId}">
            |    <authorId>${reply.authorId}</authorId>
            |    <content>
            |        ${reply.content}
            |    </content>
            |    <stats likes="${reply.likes}" postedDate="${reply.postedDate}"/>
            |${renderLikes(replyLikes).indent(4)}
            |${renderComments(reply.comments).indent(4)}
            |</reply>
            """
        }
    }
        |</replies>
    """.trimMargin()
}

fun renderComments(comments: List<Comment>): String {
    if (comments.isEmpty()) return "<comments></comments>"
    return """
        |<comments>
        |${
        comments.joinXml(spaces = 4) { comment ->
            """
            |<comment commentId="${comment.commentId}">
            |    <authorId>${comment.authorId}</authorId>
            |    <content>
            |        ${comment.content}
            |    </content>
            |    <postedDate>${comment.postedDate}</postedDate>
            |</comment>
            """
        }
    }
        |</comments>
    """.trimMargin()
}
