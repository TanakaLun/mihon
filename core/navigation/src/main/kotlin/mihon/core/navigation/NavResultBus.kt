package mihon.core.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf

/**
 * Cross-screen one-shot results, replacing the navigation3 result bus.
 *
 * Results are kept until a [ResultEffect] for their key composes, so a screen can send a result
 * before the destination enters composition. Keys default to the result class.
 */
@Stable
class ResultEventBus {
    private val queues = mutableMapOf<Any, ArrayDeque<Any>>()
    private var revision by mutableIntStateOf(0)

    val version: Int get() = revision

    inline fun <reified T : Any> sendResult(result: T) = sendResult(T::class, result)

    fun sendResult(resultKey: Any, result: Any) {
        synchronized(queues) {
            queues.getOrPut(resultKey) { ArrayDeque() }.addLast(result)
        }
        revision++
    }

    @PublishedApi
    internal fun consume(resultKey: Any): Any? = synchronized(queues) {
        val queue = queues[resultKey] ?: return null
        queue.removeFirstOrNull().also { if (queue.isEmpty()) queues.remove(resultKey) }
    }
}

@Composable
fun rememberResultEventBus(): ResultEventBus = remember { ResultEventBus() }

val LocalResultEventBus = staticCompositionLocalOf<ResultEventBus> {
    error("LocalResultEventBus not initialized!")
}

@Composable
inline fun <reified T : Any> ResultEffect(
    resultKey: Any = T::class,
    resultEventBus: ResultEventBus = LocalResultEventBus.current,
    noinline onResult: suspend (T) -> Unit,
) {
    val version = resultEventBus.version
    LaunchedEffect(resultKey, version) {
        while (true) {
            val result = resultEventBus.consume(resultKey) ?: break
            if (result is T) onResult(result)
        }
    }
}
