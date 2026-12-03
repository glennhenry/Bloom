package bloom.internet.news

import bloom.core.context.ServerContext
import bloom.core.web.guard.OptionalAccountGuard
import encore.route.RouteHandler
import encore.route.guard
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import io.ktor.server.thymeleaf.ThymeleafContent

class NewsRoutes(private val serverContext: ServerContext) : RouteHandler {
    private val optionalAccountGuard = OptionalAccountGuard(serverContext)

    override fun Route.install() {
        get("/news") {
            guard(call, optionalAccountGuard) {
                val data = emptyMap<String, String>()
                call.respond(ThymeleafContent("internet/news/news.html", mapOf("data" to data)))
            }
        }
    }
}