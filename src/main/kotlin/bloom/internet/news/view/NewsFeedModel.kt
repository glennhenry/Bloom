package bloom.internet.news.view

import bloom.core.web.common.AccountData

/**
 * Model for news feed `/news`.
 * @property account
 */
data class NewsFeedModel(
    val account: AccountData?
)
