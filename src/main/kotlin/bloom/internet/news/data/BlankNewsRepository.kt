package bloom.internet.news.data

import bloom.internet.news.News

class BlankNewsRepository: NewsRepository {
    override suspend fun getAllNews(): Result<List<News>> {
        TODO("Not yet implemented")
    }

    override suspend fun getNews(newsId: String): Result<News> {
        TODO("Not yet implemented")
    }

    override suspend fun getNewsByShortId(shortNewsId: String): Result<News> {
        TODO("Not yet implemented")
    }

    override suspend fun getFullNewsId(shortNewsId: String): Result<String> {
        TODO("Not yet implemented")
    }

    override suspend fun insert(news: News): Result<Unit> {
        TODO("Not yet implemented")
    }
}
