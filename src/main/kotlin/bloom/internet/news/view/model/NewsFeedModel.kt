package bloom.internet.news.view.model

import bloom.core.web.common.AccountData

/**
 * Model for news feed `/news`.
 * @property account
 */
data class NewsFeedModel(
    val account: AccountData?,
    val news: List<NewsFeedItemModel>
)

/**
 * Model for news category feed `/news/...`
 * -currently used for main news feed
 */
data class NewsFeedItemModel(
    val newsId: String,
    val title: String,
    val thumbnailUrl: String,
    val newsUrl: String,
    val description: String,
    val publishedAt: Long
)
