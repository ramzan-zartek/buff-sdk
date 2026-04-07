package com.buffup.sdk.ui.compose.topContainer.friends

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import com.buffup.sdk.common.extensions.getStreamScoped
import com.buffup.sdk.ui.component.ConfirmationBottomSheet
import com.buffup.sdk.ui.component.ConfirmationMeta
import com.buffup.sdk.ui.group.GroupViewModel
import org.koin.core.component.KoinComponent

@Composable
internal fun GroupConfirmationSheet(
    component: KoinComponent,
    streamId: String,
    innerPadding: PaddingValues,
    confirmationMeta: ConfirmationMeta,
    onPositiveClick: () -> Unit,
    onNegativeClick: () -> Unit,
    onNeutralClick: () -> Unit,
) {
    val groupViewModel = remember { component.getStreamScoped<GroupViewModel>(streamId) }
    val uiState = groupViewModel.groupUiState.collectAsState()

    if (uiState.value.isPartOfGroup().not()) {
        SideEffect {
            onNegativeClick.invoke()
        }
    }

    ConfirmationBottomSheet(
        innerPadding = innerPadding,
        confirmationMeta = confirmationMeta,
        onPositiveClick = onPositiveClick,
        onNegativeClick = {
            if (uiState.value.isPartOfGroup()) {
                if (uiState.value.group.isOwner) {
                    groupViewModel.deleteGroup()
                } else {
                    groupViewModel.leaveGroup()
                }
            }
        },
        onNeutralClick = onNeutralClick,
    )
}
