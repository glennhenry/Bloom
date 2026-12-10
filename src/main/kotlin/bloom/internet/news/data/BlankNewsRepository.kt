package bloom.internet.news.data

import bloom.internet.news.News

class BlankNewsRepository: NewsRepository {
    override suspend fun getNews(): Result<List<News>> {
        TODO("Not yet implemented")
    }

    override suspend fun insert(news: News): Result<Unit> {
        TODO("Not yet implemented")
    }
}
