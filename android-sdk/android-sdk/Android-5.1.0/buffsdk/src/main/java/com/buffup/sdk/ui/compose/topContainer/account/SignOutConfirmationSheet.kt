package com.buffup.sdk.ui.compose.topContainer.account

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.Card
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.buffup.sdk.R
import com.buffup.sdk.ui.account.AccountViewModel
import com.buffup.sdk.ui.compose.dynamicStringResource
import com.buffup.sdk.ui.theme.BuffTheme
import org.koin.core.component.KoinComponent
import org.koin.core.component.get

@Composable
internal fun SignOutConfirmationSheet(
    component: KoinComponent,
    innerPadding: PaddingValues,
    onSignOutComplete: () -> Unit,
    onCancelled: () -> Unit,
) {
    val accountViewModel = remember { component.get<AccountViewModel>() }
    DisposableEffect(Unit) {
        onDispose {
            accountViewModel.release()
        }
    }
    Card(
        modifier = Modifier.fillMaxWidth(),
        backgroundColor = BuffTheme.colors.floatingPanel.actionSheet,
    ) {
        Column(
            modifier = Modifier.padding(
                top = 8.dp,
                bottom = innerPadding.calculateBottomPadding() + 8.dp,
            ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            val menuContainerModifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 36.dp)
            val menuItemModifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
            Box(
                modifier = menuContainerModifier.clickable {
                    accountViewModel.signOut(callback = onSignOutComplete)
                },
                contentAlignment = Alignment.CenterStart,
            ) {
                Text(
                    modifier = menuItemModifier,
                    text = dynamicStringResource(id = R.string.general_logout),
                    style = BuffTheme.typography.sdk.button.copy(
                        color = BuffTheme.colors.floatingPanel.default.text,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Normal,
                        lineHeight = 20.sp,
                        textAlign = TextAlign.Center,
                    ),
                    maxLines = 1,
                )
            }
            Box(
                modifier = menuContainerModifier.clickable { onCancelled() },
                contentAlignment = Alignment.CenterStart,
            ) {
                Text(
                    modifier = menuItemModifier,
                    text = dynamicStringResource(id = R.string.general_cancel),
                    style = BuffTheme.typography.sdk.button.copy(
                        color = BuffTheme.colors.floatingPanel.default.text,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        lineHeight = 20.sp,
                        textAlign = TextAlign.Center,
                    ),
                    maxLines = 1,
                )
            }
        }
    }
}
