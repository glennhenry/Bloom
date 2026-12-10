package projectTest.repo

import TestCollections
import bloom.internet.news.News
import bloom.internet.news.data.MongoNewsRepository
import encore.utils.identifier.Ids
import encore.utils.identifier.shortUuid
import initMongo
import io.ktor.util.date.*
import kotlinx.coroutines.test.runTest
import testUtils.assertDoesNotFailSuspend
import kotlin.test.Test
import kotlin.test.assertEquals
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

        // 1. getAllNews
        val result = repo.getAllNews().getOrThrow()
        assertTrue { result.find { it.newsId == id } != null }

        // 2. getNews
        assertDoesNotFailSuspend { repo.getNews(id).getOrThrow() }

        // 3. getNewsByShortId
        assertEquals(id, repo.getNewsByShortId(id.shortUuid()).getOrThrow().newsId)

        // 4. getFullNewsId
        assertEquals(id, repo.getFullNewsId(id.shortUuid()).getOrThrow())

        // 5. insert
        val idAlt = "5ab0980c-e2cb-990a-427a-5ad9b0311b7X"
        repo.insert(news(idAlt))
        assertTrue { repo.getAllNews().getOrThrow().find { it.newsId == idAlt } != null }
    }

    private fun news(id: String = Ids.uuid()): News {
        return News(id, "categoryId", listOf("tags"), "title", "thumbnailUrl", "content", getTimeMillis())
    }
}
