package bloom.internet.news.data

import bloom.internet.news.News

interface NewsRepository {
    /**
     * Get every news.
     *
     * Returns:
     * - [Result.success] with the list of news, or empty.
     * - [Result.failure] if other error occurs while retrieving the data.
     */
    suspend fun getNews(): Result<List<News>>

    /**
     * Insert [news].
     *
     * Returns:
     * - [Result.success] if the operation succeeded.
     * - [Result.failure] if other error occurs during the operation.
     */
    suspend fun insert(news: News): Result<Unit>
}
