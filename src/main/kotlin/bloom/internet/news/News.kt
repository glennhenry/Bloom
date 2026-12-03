package bloom.internet.news

import kotlinx.serialization.Serializable

/**
 * Represent a news.
 *
 * @property newsId Unique identifier of the news.
 * @property categoryId The domain of belonging for the news.
 * @property tags List of relevant keywords associated with the news.
 * @property title News' title.
 * @property thumbnailUrl The URL of news' thumbnail image.
 * @property content News' article.
 * @property publishedAt Epoch millis of when the news was posted.
 */
@Serializable
data class News(
    val newsId: String,
    val categoryId: String,
    val tags: List<String>,
    val title: String,
    val thumbnailUrl: String,
    val content: String,
    val publishedAt: Long
)
