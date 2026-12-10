package bloom.internet.news.data

import bloom.internet.news.News
import com.mongodb.client.model.Sorts
import com.mongodb.kotlin.client.coroutine.MongoCollection
import encore.datastore.runMongoCatching
import encore.utils.support.asUnit
import kotlinx.coroutines.flow.toList

val FieldPublishedAt = News::publishedAt.name

class MongoNewsRepository(private val news: MongoCollection<News>): NewsRepository {
    override suspend fun getNews(): Result<List<News>> {
        return runMongoCatching {
            news.find()
                .sort(Sorts.descending(FieldPublishedAt))
                .toList()
        }
    }

    override suspend fun insert(news: News): Result<Unit> {
        return runMongoCatching {
            this.news.insertOne(news).asUnit()
        }
    }
}
