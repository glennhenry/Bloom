package bloom.internet.news.data

import bloom.internet.news.News
import encore.datastore.DocumentNotFoundException

interface NewsRepository {
    /**
     * Get every news.
     *
     * Returns:
     * - [Result.success] with the list of news, or empty.
     * - [Result.failure] if other error occurs while retrieving the data.
     */
    suspend fun getAllNews(): Result<List<News>>

    /**
     * Get [News] by its [newsId].
     *
     * Returns:
     * - [Result.success] with the news.
     * - [Result.failure] with [DocumentNotFoundException] if no news is found for that ID.
     * - [Result.failure] if other error occurs while retrieving the data.
     */
    suspend fun getNews(newsId: String): Result<News>

    /**
     * Get [News] by its short version of `newsId`.
     *
     * Returns:
     * - [Result.success] with the news.
     * - [Result.failure] with [DocumentNotFoundException] if no news is found for that ID.
     * - [Result.failure] if other error occurs while retrieving the data.
     */
    suspend fun getNewsByShortId(shortNewsId: String): Result<News>

    /**
     * Get the full `newsId` from its [shortNewsId].
     *
     * Returns:
     * - [Result.success] with the full `newsUd`.
     * - [Result.failure] with [DocumentNotFoundException] if no news is found for that ID.
     * - [Result.failure] if other error occurs while retrieving the data.
     */
    suspend fun getFullNewsId(shortNewsId: String): Result<String>

    /**
     * Insert [news].
     *
     * Returns:
     * - [Result.success] if the operation succeeded.
     * - [Result.failure] if other error occurs during the operation.
     */
    suspend fun insert(news: News): Result<Unit>
}
