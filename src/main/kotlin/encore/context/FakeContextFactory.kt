package encore.context

import bloom.core.context.ServerContext
import encore.subunit.scope.ServerScope
import kotlinx.coroutines.CoroutineScope

/**
 * Fake implementation of [ContextFactory]
 * - [serverContext] creation is provided from constructor, or default with
 *   [ServerContext.createForTest].
 */
class FakeContextFactory : ContextFactory {
    override suspend fun serverContext(
        appScope: CoroutineScope,
        serverSubunitScope: ServerScope
    ): ServerContext {
        return ServerContext.createForTest()
    }
}
