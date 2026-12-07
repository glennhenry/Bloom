package bloom.internet.news.view.payload

import kotlinx.serialization.Serializable

/**
 * Payload from POST `/news/author`
 */
@Serializable
data class NewsAuthorPayload(
    val title: String,
    val category: String,
    val tags: String,
    val imageUrl: String,
    val content: String
)
