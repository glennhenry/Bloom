package bloom.internet.news.view.model

import bloom.core.web.common.AccountData

/**
 * Model for the news view page: `/news/...`.
 */
data class NewsViewModel(
    val account: AccountData?,
    val newsId: String,
    val categoryId: String,
    val tags: List<String>,
    val title: String,
    val thumbnailUrl: String,
    val content: String,
    val publishedAt: Long
)
