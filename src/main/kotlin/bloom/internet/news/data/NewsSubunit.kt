package bloom.internet.news.data

import bloom.internet.news.News
import encore.datastore.DocumentNotFoundException
import encore.fancam.Fancam
import encore.subunit.Subunit
import encore.subunit.scope.ServerScope
import encore.utils.types.Outcome
import encore.utils.types.Report
import encore.utils.types.toOutcome
import encore.utils.types.toReport

class NewsSubunit(private val newsRepository: NewsRepository) : Subunit<ServerScope> {
    /**
     * Get all available news.
     *
     * Returns an [Outcome]:
     * - [Outcome.Fail] when there is internal repository error.
     * - [Outcome.Ok] with the news.
     */
    suspend fun getAllNews(): Outcome<List<News>> {
        return newsRepository.getAllNews()
            .onFailure { Fancam.error(it, "news") { "getAllNews query failed" } }
            .toOutcome { it }
    }

    /**
     * Get news by its [newsId].
     *
     * Returns an [Outcome]:
     * - [Outcome.Fail] when there is internal repository error.
     * - [Outcome.Ok] with the news, or `null` if it's not found.
     */
    suspend fun getNews(newsId: String): Outcome<News?> {
        return newsRepository.getNews(newsId)
            .onFailure {
                if (it is DocumentNotFoundException) {
                    Fancam.warn("news") {
                        "getNews news not found for newsId=$newsId"
                    }
                    return Outcome.Ok(null)
                }
                Fancam.error(it, "news") {
                    "getNews query failed for newsId=$newsId"
                }
            }
            .toOutcome { it }
    }

    /**
     * Get news by its short version of `newsId`.
     *
     * Returns an [Outcome]:.
     * - [Outcome.Fail] when there is internal repository error.
     * - [Outcome.Ok] with the news, or `null` if it's not found.
     */
    suspend fun getNewsByShortId(shortNewsId: String): Outcome<News?> {
        return newsRepository.getNewsByShortId(shortNewsId)
            .onFailure {
                if (it is DocumentNotFoundException) {
                    Fancam.warn("news") {
                        "getNewsByShortId news not found for shortNewsId=$shortNewsId"
                    }
                    return Outcome.Ok(null)
                }
                Fancam.error(it, "news") {
                    "getNewsByShortId query failed for shortNewsId=$shortNewsId"
                }
            }
            .toOutcome { it }
    }

    /**
     * Get the full `newsId` from the short version [shortNewsId].
     *
     * Returns an [Outcome]:
     * - [Outcome.Fail] when there is internal repository error.
     * - [Outcome.Ok] with the `newsId`, or `null` if it's not found.
     */
    suspend fun getFullNewsId(shortNewsId: String): Outcome<String?> {
        return newsRepository.getFullNewsId(shortNewsId)
            .onFailure {
                if (it is DocumentNotFoundException) {
                    Fancam.warn("news") {
                        "getFullNewsId news not found for shortNewsId=$shortNewsId"
                    }
                    return Outcome.Ok(null)
                }
                Fancam.error(it, "news") {
                    "getFullNewsId query failed for shortNewsId=$shortNewsId"
                }
            }
            .toOutcome { newsId -> return Outcome.Ok(newsId) }
    }

    /**
     * Add the [news].
     * @return [Report] type denoting success or failure.
     */
    suspend fun addNews(news: News): Report {
        return newsRepository.insert(news)
            .onFailure { Fancam.error(it, "news") { "addNews failed for news $news" } }
            .toReport()
    }

    override suspend fun debut(scope: ServerScope): Result<Unit> {
        return runCatching { }
    }

    override suspend fun disband(scope: ServerScope): Result<Unit> {
        return runCatching { }
    }

    companion object {
        /**
         * Creates a test instance of [NewsSubunit].
         * @param newsRepository use [BlankNewsRepository] when not under test.
         */
        fun createForTest(
            newsRepository: NewsRepository = BlankNewsRepository()
        ): NewsSubunit {
            return NewsSubunit(newsRepository)
        }
    }
}
