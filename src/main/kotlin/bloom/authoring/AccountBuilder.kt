package bloom.authoring

import bloom.core.mongo.collection.UserAccount
import bloom.core.mongo.collection.UserId
import bloom.profile.model.FanProfile
import bloom.profile.model.GameProfile
import bloom.profile.model.Profile
import bloom.profile.model.UserLevel
import bloom.profile.model.UsersStats
import encore.utils.hash
import encore.utils.identifier.Ids

/**
 * DSL builder for [UserAccount] and [Profile].
 *
 * - [account] creates an account with the given arguments.
 *
 * @param startEpochMs Initialize timestamp for internal tick system.
 *                     The default starts from 'Sat Dec 05 2026 19:46:40.000'.
 */
class AccountBuilder(startEpochMs: Long = 1_796_500_000_000L) {
    private var clock = startEpochMs

    val accounts = mutableMapOf<UserId, UserAccount>()
    val profiles = mutableMapOf<UserId, Profile>()

    private fun tick(minutes: Int = 5): Long {
        clock += minutes * 60_000L
        return clock
    }

    fun account(
        username: String, displayName: String, email: String,
        avatarUrl: String, country: String, birthday: String,
        bio: String, startedStan: String, favoriteSong: String,
        favoriteEra: String, bias: String, story: String
    ) {
        val account = UserAccount(
            userId = Ids.uuid(),
            username = username,
            displayName = displayName,
            email = email,
            hashedPassword = hash("dummy"),
            registeredAt = tick(),
            lastActiveAt = tick(),
            extra = emptyMap()
        )
        val profile = Profile(
            userId = account.userId,
            username = username,
            displayName = displayName,
            avatarUrl = avatarUrl,
            country = country,
            birthday = birthday,
            bio = bio,
            fanProfile = FanProfile(
                startedStan = startedStan,
                favoriteSong = favoriteSong,
                favoriteEra = favoriteEra,
                bias = bias.split(","),
                story = story
            ),
            gameProfile = GameProfile(
                level = UserLevel(1, 0),
                coins = 100,
                badges = emptyList(),
                achievements = emptyList()
            ),
            blockedUsers = emptyList(),
            stats = UsersStats(0, 0)
        )
        accounts[account.userId] = account
        profiles[account.userId] = profile
    }
}
