package bloom.authoring

import bloom.core.mongo.collection.UserAccount
import bloom.core.mongo.collection.UserId
import bloom.profile.model.Profile

/**
 * Render strings for `accounts.xml` with the given [accounts] and [profiles].
 */
fun renderAccounts(accounts: List<UserAccount>, profiles: Map<UserId, Profile>): String {
    return buildString {
        appendLine("<accounts>")
        appendLine(accounts.joinXml {
            val pf = profiles[it.userId]!!
            """
            <item userId="${it.userId}">
                <username>${it.username}</username>
                <displayName>${it.displayName}</displayName>
                <email>${it.email}</email>
                <password>${it.hashedPassword}</password>
                <activity registeredAt="${it.registeredAt}" lastActiveAt="${it.lastActiveAt}"/>
                <profile>
                    <avatarUrl>${pf.avatarUrl}</avatarUrl>
                    <country>${pf.country}</country>
                    <birthday>${pf.birthday}</birthday>
                    <bio>${pf.bio}</bio>
                    <fan>
                        <startedStan>${pf.fanProfile.startedStan}</startedStan>
                        <favoriteSong>${pf.fanProfile.favoriteSong}</favoriteSong>
                        <favoriteEra>${pf.fanProfile.favoriteEra}</favoriteEra>
                        <bias>${pf.fanProfile.bias.joinToString(",")}</bias>
                        <story>${pf.fanProfile.story}</story>
                    </fan>
                    <stats numTopics="${pf.stats.numTopics}" numReplies="${pf.stats.numReplies}"/>
                    <gameProfile>
                        <coins>${pf.gameProfile.coins}</coins>
                        <level>${pf.gameProfile.level.currentLevel},${pf.gameProfile.level.xp}</level>
                    </gameProfile>
                </profile>
            </item>
            """.trimIndent()
        })
        appendLine("</accounts>")
    }
}
