package bloom.internet.news

import bloom.core.context.ServerContext
import bloom.core.web.guard.OptionalAccountGuard
import bloom.core.web.guard.getAccountData
import bloom.internet.news.view.NewsFeedModel
import bloom.internet.news.view.NewsViewModel
import encore.route.RouteHandler
import encore.route.guard
import encore.utils.xml.XmlNode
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
                    account = call.attributes.getAccountData()
                )
                call.respond(ThymeleafContent("internet/news/newsfeed.html", mapOf("data" to data)))
            }
        }

        get("/news/{categoryId}/{title}/{id}") {
            guard(call, optionalAccountGuard) {
                val news = news.random()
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
