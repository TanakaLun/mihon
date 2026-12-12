package tachiyomi.presentation.core.components.miuix

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import top.yukonga.miuix.kmp.basic.SnackbarDuration as MiuixSnackbarDuration
import top.yukonga.miuix.kmp.basic.SnackbarHost as MiuixSnackbarHost
import top.yukonga.miuix.kmp.basic.SnackbarHostState as MiuixSnackbarHostState
import top.yukonga.miuix.kmp.basic.SnackbarResult as MiuixSnackbarResult

sealed interface SnackbarDuration {
    data object Short : SnackbarDuration
    data object Long : SnackbarDuration
    data object Indefinite : SnackbarDuration
    data class Custom(val durationMillis: kotlin.Long) : SnackbarDuration
}

enum class SnackbarResult {
    Dismissed,
    ActionPerformed,
}

/**
 * Snackbar state backed by the Miuix host, with the call shape the app already uses.
 */
class SnackbarHostState {
    internal val miuixState = MiuixSnackbarHostState()

    suspend fun showSnackbar(
        message: String,
        actionLabel: String? = null,
        withDismissAction: Boolean = false,
        duration: SnackbarDuration = SnackbarDuration.Short,
    ): SnackbarResult {
        val result = miuixState.showSnackbar(
            message = message,
            actionLabel = actionLabel,
            withDismissAction = withDismissAction,
            duration = duration.toMiuix(),
        )
        return when (result) {
            MiuixSnackbarResult.ActionPerformed -> SnackbarResult.ActionPerformed
            MiuixSnackbarResult.Dismissed -> SnackbarResult.Dismissed
        }
    }
}

private fun SnackbarDuration.toMiuix(): MiuixSnackbarDuration = when (this) {
    SnackbarDuration.Short -> top.yukonga.miuix.kmp.basic.SnackbarDuration.Short
    SnackbarDuration.Long -> top.yukonga.miuix.kmp.basic.SnackbarDuration.Long
    SnackbarDuration.Indefinite -> top.yukonga.miuix.kmp.basic.SnackbarDuration.Indefinite
    is SnackbarDuration.Custom ->
        top.yukonga.miuix.kmp.basic.SnackbarDuration.Custom(durationMillis = this.durationMillis)
}

@Composable
fun SnackbarHost(
    hostState: SnackbarHostState,
    modifier: Modifier = Modifier,
) {
    MiuixSnackbarHost(state = hostState.miuixState, modifier = modifier)
}
