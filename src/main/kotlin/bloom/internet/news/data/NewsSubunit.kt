package bloom.internet.news.data

import bloom.internet.news.News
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
    suspend fun getNews(): Outcome<List<News>> {
        return newsRepository.getNews()
            .onFailure { Fancam.error(it, "news") { "getNews query failed" } }
            .toOutcome { it }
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
