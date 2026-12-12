package tachiyomi.presentation.core.components.miuix

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import top.yukonga.miuix.kmp.basic.BasicComponent
import top.yukonga.miuix.kmp.basic.BasicComponentDefaults
import top.yukonga.miuix.kmp.basic.Checkbox

@Composable
fun TriStateCheckboxPreference(
    title: String,
    state: ToggleableState,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    insideMargin: PaddingValues = BasicComponentDefaults.InsideMargin,
) {
    BasicComponent(
        modifier = modifier.semantics { toggleableState = state },
        title = title,
        insideMargin = insideMargin,
        onClick = onClick,
        role = Role.Checkbox,
        enabled = enabled,
        endActions = {
            Checkbox(state = state, onClick = null, enabled = enabled)
        },
    )
}
