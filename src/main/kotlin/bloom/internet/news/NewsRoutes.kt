package bloom.internet.news

import bloom.core.context.ServerContext
import bloom.core.web.guard.OptionalAccountGuard
import bloom.core.web.guard.getAccountData
import bloom.internet.news.view.NewsFeedItemModel
import bloom.internet.news.view.NewsFeedModel
import bloom.internet.news.view.NewsViewModel
import bloom.kpop.cafe.toUrlSlug
import encore.route.RouteHandler
import encore.route.guard
import encore.utils.identifier.shortUuid
import encore.utils.xml.XmlNode
import io.ktor.http.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import io.ktor.server.thymeleaf.*
import java.io.File

class NewsRoutes(private val serverContext: ServerContext) : RouteHandler {
    private val optionalAccountGuard = OptionalAccountGuard(serverContext)
    private val news = mutableListOf<News>()

    override fun Route.install() {
        get("/news") {
            guard(call, optionalAccountGuard) {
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
                // in-memory news temporarily
                val categoryId = requireNotNull(call.request.pathVariables["categoryId"])
                val title = requireNotNull(call.request.pathVariables["title"])
                val id = requireNotNull(call.request.pathVariables["id"])

                if (newsCategories.find { it.id == categoryId } == null) {
                    // Category invalid
                    call.respond(HttpStatusCode.NotFound)
                    return@guard
                }

                val targetNews = news.find { it.newsId.shortUuid() == id }
                if (targetNews == null) {
                    // News not found
                    call.respond(HttpStatusCode.NotFound)
                    return@guard
                }

                val data = NewsViewModel(
                    account = call.attributes.getAccountData(),
                    newsId = targetNews.newsId,
                    categoryId = targetNews.categoryId,
                    tags = targetNews.tags,
                    title = targetNews.title,
                    thumbnailUrl = targetNews.thumbnailUrl,
                    content = targetNews.content,
                    publishedAt = targetNews.publishedAt,
                )

                val currentTitle = targetNews.title.toUrlSlug()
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
    }

    init {
        val newsRes = File("assets/news.xml")
        val newsNode = XmlNode.fromFile(newsRes)
        for (newsItem in newsNode.children()) {
            news.add(
                News(
                    newsId = newsItem.requireAttr("newsId"),
                    categoryId = newsItem.requireAttr("categoryId"),
                    tags = newsItem.requireAttr("tags").split(","),
                    title = newsItem.requireAttr("title"),
                    thumbnailUrl = newsItem.requireAttr("thumbnailUrl"),
                    content = newsItem.requireValue().trimIndent(),
                    publishedAt = newsItem.requireAttr("publishedAt").toLong()
                )
            )
        }
    }
}
