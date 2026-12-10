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
import encore.fancam.Fancam
import encore.route.RouteHandler
import encore.route.guard
import encore.serialization.JSON
import encore.utils.identifier.shortUuid
import encore.utils.types.okOrNull
import io.ktor.http.*
import io.ktor.server.application.ApplicationCall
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

                if (newsCategories.find { it.id == categoryId } == null) {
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
                Fancam.info { "News author payload: ${data}" }
                call.respond(HttpStatusCode.OK)
            }
        }
    }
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
