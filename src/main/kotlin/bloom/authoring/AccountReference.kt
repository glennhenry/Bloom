package bloom.authoring

import bloom.core.mongo.collection.UserId
import encore.fancam.Fancam
import java.io.File

/**
 * Provides reference to pre-generated accounts in the input [accountsXml].
 *
 * Certain authoring process may need access to other piece of contents.
 * For example, to generate cafe topics, `authorId` is needed to associate
 * the post with certain account.
 *
 * This class provides reference to accounts previously exported to XML file.
 *
 * - Initialize using an existing `accounts.xml`.
 * - Access `userId` using `get`.
 */
class AccountReference(accountsXml: File) {
    private val uidRegex = "<item userId=\"(.*)\">".toRegex()
    private val ids = mutableListOf<UserId>()
    private val bounds: IntRange

    init {
        for (line in accountsXml.readLines()) {
            if (line.trimStart().startsWith("<item")) {
                val match = uidRegex.find(line)
                if (match == null) {
                    Fancam.warn {
                        "Regex fail to match despite this line starting with '<item'; line: $line"
                    }
                    continue
                }
                ids.add(match.groupValues[1])
            }
        }

        Fancam.debug { "Got ${ids.size} unique accounts" }
        bounds = (1..ids.size)
    }

    /**
     * Access an account's `userId` by its original position on `accounts.xml`
     * (1-indexed).
     *
     * @param num The order of account, from 1 up to the number account in `accounts.xml`.
     * @return the [UserId].
     * @throws IllegalArgumentException when num is outside of the range (1..num of accounts).
     */
    fun get(num: Int): UserId {
        require(bounds.contains(num)) {
            "num $num is outside the range. Choose between ${ids.size} accounts $bounds (1-indexed)"
        }
        return ids[num - 1]
    }
}
