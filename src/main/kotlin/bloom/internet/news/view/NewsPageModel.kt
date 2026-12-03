package bloom.internet.news.view

import bloom.core.web.common.AccountData

/**
 * Model for the news page: `/news/...`.
 */
data class NewsPageModel(
    val account: AccountData?,
    val newsId: String,
    val categoryId: String,
    val tags: List<String>,
    val title: String,
    val thumbnailUrl: String,
    val content: String,
    val publishedAt: Long
)
