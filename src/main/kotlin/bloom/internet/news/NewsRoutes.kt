package bloom.internet.news

import bloom.core.context.ServerContext
import bloom.core.web.guard.OptionalAccountGuard
import bloom.core.web.guard.getAccountData
import bloom.internet.news.view.NewsPageModel
import encore.route.RouteHandler
import encore.route.guard
import encore.time.TimeCenter
import encore.utils.identifier.Ids
import io.ktor.server.response.*
import io.ktor.server.routing.*
import io.ktor.server.thymeleaf.*

class NewsRoutes(private val serverContext: ServerContext) : RouteHandler {
    private val optionalAccountGuard = OptionalAccountGuard(serverContext)
    private val news = mutableListOf<News>()

    override fun Route.install() {
        get("/news") {
            guard(call, optionalAccountGuard) {
                val news = news.first()
                val data = NewsPageModel(
                    account = call.attributes.getAccountData(),
                    newsId = news.newsId,
                    categoryId = news.categoryId,
                    tags = news.tags,
                    title = news.title,
                    thumbnailUrl = news.thumbnailUrl,
                    content = news.content,
                    publishedAt = news.publishedAt,
                )
                call.respond(ThymeleafContent("internet/news/news.html", mapOf("data" to data)))
            }
        }
    }

    init {
        news.add(
            News(
                newsId = Ids.uuid(),
                categoryId = "health",
                tags = listOf("health", "lifestyle", "daily", "tips"),
                title = "Best fruits to eat in the morning",
                thumbnailUrl = "images/news/health/fruits.jpg",
                content = "According to research, here are top 10 fruits to eat in the morning.",
                publishedAt = TimeCenter.now()
            )
        )
    }
}
