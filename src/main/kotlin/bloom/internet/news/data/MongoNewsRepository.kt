package bloom.internet.news.data

import bloom.internet.news.News
import com.mongodb.client.model.Filters
import com.mongodb.client.model.Projections
import com.mongodb.client.model.Sorts
import com.mongodb.kotlin.client.coroutine.MongoCollection
import encore.datastore.runMongoCatching
import encore.utils.support.asUnit
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.toList
import org.bson.codecs.pojo.annotations.BsonId

val FieldNewsId = News::newsId.name
val FieldPublishedAt = News::publishedAt.name

class MongoNewsRepository(private val news: MongoCollection<News>) : NewsRepository {
    override suspend fun getAllNews(): Result<List<News>> {
        return runMongoCatching {
            news.find()
                .sort(Sorts.descending(FieldPublishedAt))
                .toList()
        }
    }

    override suspend fun getNews(newsId: String): Result<News> {
        return runMongoCatching {
            news.find(Filters.eq(FieldNewsId, newsId))
                .firstOrNull()
        }
    }

    override suspend fun getNewsByShortId(shortNewsId: String): Result<News> {
        return runMongoCatching {
            news
                .find(Filters.regex(FieldNewsId, "^$shortNewsId"))
                .firstOrNull()
        }
    }

    override suspend fun getFullNewsId(shortNewsId: String): Result<String> {
        return runMongoCatching {
            news
                .withDocumentClass<QueryNewsId>()
                .find(Filters.regex(FieldNewsId, "^$shortNewsId"))
                .projection(
                    Projections.fields(
                        Projections.include(FieldNewsId),
                        Projections.excludeId()
                    )
                )
                .firstOrNull()
                ?.newsId
        }
    }

    override suspend fun insert(news: News): Result<Unit> {
        return runMongoCatching {
            this.news.insertOne(news).asUnit()
        }
    }
}

data class QueryNewsId(
    @field:BsonId val id: String? = null,
    val newsId: String
)
