package bloom.internet.news

import bloom.core.context.ServerContext
import bloom.core.web.common.Action
import bloom.core.web.common.BasicModel
import bloom.core.web.common.ErrorModel
import bloom.core.web.guard.OptionalAccountGuard
import bloom.core.web.guard.getAccountData
import bloom.internet.news.view.model.NewsFeedItemModel
import bloom.internet.news.view.model.NewsFeedModel
import bloom.internet.news.view.model.NewsViewModel
import bloom.internet.news.view.payload.NewsAuthorPayload
import bloom.kpop.cafe.toUrlSlug
import encore.route.RouteHandler
import encore.route.guard
import encore.security.Screening
import encore.serialization.JSON
import encore.time.TimeCenter
import encore.utils.identifier.Ids
import encore.utils.identifier.shortUuid
import encore.utils.types.isFail
import encore.utils.types.okOrNull
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import io.ktor.server.thymeleaf.*

class NewsRoutes(private val serverContext: ServerContext) : RouteHandler {
    private val optionalAccountGuard = OptionalAccountGuard(serverContext)

    override fun Route.install() {
        get("/news") {
            guard(call, optionalAccountGuard) {
                val news = serverContext.subunits.news.getAllNews().okOrNull().orEmpty()
                val data = NewsFeedModel(
                    account = call.attributes.getAccountData(),
                    news = news.map {
                        // 100 chars + last word
                        val summary = it.content.take(100)
                            .plus(it.content.substring(100).substringBefore(" "))

                        NewsFeedItemModel(
                            newsId = it.newsId,
                            title = it.title,
                            thumbnailUrl = it.thumbnailUrl,
                            newsUrl = "/news/${it.categoryId}/${it.title.toUrlSlug()}/${it.newsId.shortUuid()}",
                            description = summary.replace("\n", " ").trimIndent().plus("..."),
                            publishedAt = it.publishedAt
                        )
                    }.sortedByDescending { it.publishedAt }
                )
                call.respond(ThymeleafContent("internet/news/feed/newsfeed.html", mapOf("data" to data)))
            }
        }

        get("/news/{categoryId}/{title}/{id}") {
            guard(call, optionalAccountGuard) {
                val categoryId = requireNotNull(call.request.pathVariables["categoryId"])
                val title = requireNotNull(call.request.pathVariables["title"])
                val id = requireNotNull(call.request.pathVariables["id"])

                if (!categoryExists(categoryId)) {
                    call.categoryNotFound(categoryId)
                    return@guard
                }

                val news = serverContext.subunits.news.getNewsByShortId(id).okOrNull()
                if (news == null) {
                    call.newsNotFound(title)
                    return@guard
                }

                val data = NewsViewModel(
                    account = call.attributes.getAccountData(),
                    newsId = news.newsId,
                    categoryId = news.categoryId,
                    tags = news.tags,
                    title = news.title,
                    thumbnailUrl = news.thumbnailUrl,
                    content = news.content,
                    publishedAt = news.publishedAt,
                )

                val currentTitle = news.title.toUrlSlug()
                if (title != currentTitle) {
                    call.respondRedirect(
                        url = "/news/$categoryId/$currentTitle/$id",
                        permanent = true
                    )
                    return@guard
                }

                call.respond(ThymeleafContent("internet/news/newsview.html", mapOf("data" to data)))
            }
        }

        get("/news/author") {
            guard(call, optionalAccountGuard) {
                call.respond(
                    ThymeleafContent(
                        "internet/news/newsauthor.html",
                        mapOf("data" to BasicModel(call.attributes.getAccountData()))
                    )
                )
            }
        }

        post("/news/author") {
            guard(call, optionalAccountGuard) {
                val data = JSON.decode<NewsAuthorPayload>(call.receiveText())
                var errorMessage: String? = null

                Screening("News authoring validation")
                    .checkSuspend("Title minimum characters", { data.title.length > 10 }) {
                        errorMessage = "Title minimum 10 characters"
                    }
                    .checkSuspend("Category existence", { categoryExists(data.category) }) {
                        errorMessage =
                            "Category don't exist. " +
                                    "Choose from: ${newsCategories.joinToString { it.id }}"
                    }
                    .checkSuspend("Image URL rule", { data.imageUrl.startsWith("images/news/") }) {
                        errorMessage =
                            "News images should be put in the directory images/news/{...}. " +
                                    "Ensure URL starts with 'images/news/'"
                    }
                    .checkSuspend("Content minimum characters", { data.content.length > 100 }) {
                        errorMessage = "Content should be at least 100 characters."
                    }

                if (errorMessage != null) {
                    call.respond(HttpStatusCode.BadRequest, errorMessage)
                    return@guard
                }

                val report = serverContext.subunits.news.addNews(
                    News(
                        newsId = Ids.uuid(),
                        categoryId = data.category,
                        tags = data.tags.split(","),
                        title = data.title,
                        thumbnailUrl = data.imageUrl,
                        content = data.content,
                        publishedAt = TimeCenter.now()
                    )
                )
                if (report.isFail()) {
                    call.respond(HttpStatusCode.InternalServerError, "Server error")
                }

                call.respondRedirect("/news")
            }
        }
    }

    private fun categoryExists(category: String): Boolean {
        return newsCategories.find { it.id == category } != null
    }

    /**
     * Respond with an error page when the requested section is not found.
     */
    suspend fun ApplicationCall.categoryNotFound(category: String) {
        val data = ErrorModel(
            account = attributes.getAccountData(),
            title = "Not Found",
            heading = "Category not found",
            message = "The news category '$category' you are looking for does not exist.",
            action = Action("/news", "Back to news feed")
        )
        respond(HttpStatusCode.NotFound, ThymeleafContent("error", mapOf("data" to data)))
    }

    /**
     * Respond with an error page when the requested section is not found.
     */
    suspend fun ApplicationCall.newsNotFound(title: String) {
        val data = ErrorModel(
            account = attributes.getAccountData(),
            title = "Not Found",
            heading = "News not found",
            message = "We couldn't find the exact news you are looking for. Title '$title'",
            action = Action("/news", "Back to news feed")
        )
        respond(HttpStatusCode.NotFound, ThymeleafContent("error", mapOf("data" to data)))
    }
}
