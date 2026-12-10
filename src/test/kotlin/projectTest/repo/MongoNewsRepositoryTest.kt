package projectTest.repo

import TestCollections
import bloom.internet.news.News
import bloom.internet.news.data.MongoNewsRepository
import encore.utils.identifier.Ids
import initMongo
import io.ktor.util.date.*
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertTrue

class MongoNewsRepositoryTest {
    @Test
    fun `test all`() = runTest {
        val mongoDb = initMongo()
        val collection = mongoDb.getCollection<News>(TestCollections.news)
        collection.drop()
        mongoDb.createCollection(TestCollections.news)

        val repo = MongoNewsRepository(collection)

        // setup
        val id = "5ab0980c-e2cb-990a-427a-5ad9b0311b7a"
        collection.insertMany(listOf(news(id), news(), news()))

        // 1. getNews
        val result = repo.getNews().getOrThrow()
        assertTrue { result.find { it.newsId == id } != null }

        // 2. insert
        val idAlt = "5ab0980c-e2cb-990a-427a-5ad9b0311b7X"
        repo.insert(news(idAlt))
        assertTrue { repo.getNews().getOrThrow().find { it.newsId == idAlt } != null }
    }

    private fun news(id: String = Ids.uuid()): News {
        return News(id, "categoryId", listOf("tags"), "title", "thumbnailUrl", "content", getTimeMillis())
    }
}
