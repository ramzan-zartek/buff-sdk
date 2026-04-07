package com.buffup.sdk.ui.compose.topContainer.account

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.Button
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.rememberAsyncImagePainter
import coil.request.ImageRequest
import coil.transform.CircleCropTransformation
import com.buffup.sdk.R
import com.buffup.sdk.common.extensions.getStreamScoped
import com.buffup.sdk.models.assets.Asset
import com.buffup.sdk.ui.account.AvatarsViewModel
import com.buffup.sdk.ui.component.AlignedTitleTopBar
import com.buffup.sdk.ui.compose.buff.common.GradientCard
import com.buffup.sdk.ui.compose.buff.common.ImageIconPlaceholder
import com.buffup.sdk.ui.compose.dynamicStringResource
import com.buffup.sdk.ui.leaderboard.LeaderBoardViewModel
import com.buffup.sdk.ui.theme.BuffTheme
import com.buffup.sdk.ui.theme.defaults.BuffButtonDefaults
import org.koin.core.component.KoinComponent
import org.koin.core.component.get

@Composable
internal fun ChooseAvatar(
    streamId: String,
    component: KoinComponent,
    onBackPressed: () -> Unit
) {
    val avatarsViewModel = remember { component.get<AvatarsViewModel>() }
    val leaderboardViewModel = remember { component.getStreamScoped<LeaderBoardViewModel>(streamId) }
    val avatarsUiState = avatarsViewModel.avatarsUiState.observeAsState()
    DisposableEffect(Unit) {
        onDispose { avatarsViewModel.release() }
    }
    GradientCard(
        modifier = Modifier.fillMaxSize(),
        shape = RectangleShape,
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            TitleBar(
                onBackPressed = onBackPressed,
                onConfirmClicked = {
                    avatarsViewModel.submitAvatar {
                        leaderboardViewModel.refresh()
                        onBackPressed.invoke()
                    }
                },
                confirmButtonEnabled = avatarsUiState.value?.confirmButtonIsEnabled == true,
            )
            Avatars(
                avatars = avatarsUiState.value?.avatars ?: emptyList(),
                selected = avatarsUiState.value?.selectedAvatar,
                onAssetChosen = {
                    avatarsViewModel.selectAvatar(it)
                }
            )
        }
    }
}

@Composable
private fun TitleBar(
    onBackPressed: () -> Unit,
    onConfirmClicked: () -> Unit,
    confirmButtonEnabled: Boolean
) {
    AlignedTitleTopBar(
        title = dynamicStringResource(id = R.string.assets_avatar),
        titleTextAlign = TextAlign.Start,
        onBackPressed = onBackPressed,
    ) {
        Button(
            modifier = Modifier.height(24.dp),
            colors = BuffButtonDefaults.primaryButtonColors(),
            contentPadding = PaddingValues(
                horizontal = 8.dp,
                vertical = 2.dp,
            ),
            onClick = onConfirmClicked,
            enabled = confirmButtonEnabled
        ) {
            Text(
                text = dynamicStringResource(id = R.string.general_confirm),
                style = BuffButtonDefaults.primaryButtonTextStyle(
                    enabled = confirmButtonEnabled
                ).copy(
                    fontSize = 10.sp,
                    lineHeight = 16.sp
                ),
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun Avatars(
    avatars: List<Asset>,
    selected: Asset?,
    onAssetChosen: (asset: Asset) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(
                start = 20.dp,
                top = 8.dp,
                end = 20.dp
            ),
        propagateMinConstraints = true
    ) {
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 55.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            itemsIndexed(avatars) { _, item ->
                val avatarIsSelected = item.id == selected?.id
                Box(
                    modifier = Modifier.size(57.dp),
                    contentAlignment = Alignment.Center
                ) {
                    BackgroundShadow(
                        color = if (avatarIsSelected) {
                            BuffTheme.colors.floatingPanel.accent.default.background
                        } else {
                            Color.Transparent
                        }
                    )
                    Box(
                        modifier = Modifier.size(55.dp),
                        contentAlignment = Alignment.BottomEnd
                    ) {
                        ImageIconPlaceholder(
                            modifier = Modifier
                                .size(55.dp)
                                .border(
                                    width = 1.dp,
                                    color = if (avatarIsSelected) {
                                        BuffTheme.colors.floatingPanel.accent.default.background
                                    } else {
                                        BuffTheme.colors.floatingPanel.friends.background
                                    },
                                    shape = CircleShape
                                )
                                .background(
                                    color = BuffTheme.colors.floatingPanel.default.background.solid(),
                                    shape = CircleShape
                                )
                                .clip(CircleShape)
                                .clickable {
                                    onAssetChosen.invoke(item)
                                },
                            painter = rememberAsyncImagePainter(
                                model = ImageRequest.Builder(LocalContext.current)
                                    .data(data = item.url)
                                    .apply(block = fun ImageRequest.Builder.() {
                                        placeholder(R.drawable.sportbuff_ic_user_avatar)
                                        error(R.drawable.sportbuff_ic_user_avatar)
                                        transformations(CircleCropTransformation())
                                    }).build()
                            ),
                            contentDescription = "User Image",
                            alignment = Alignment.Center,
                        ) {}
                        if (avatarIsSelected) {
                            Tick(Modifier)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BackgroundShadow(color: Color) {
    Box(
        modifier = Modifier
            .size(57.dp)
            .clip(CircleShape)
            .background(color)
    )
}

@Composable
fun Tick(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(16.dp)
            .clip(CircleShape)
            .background(BuffTheme.colors.floatingPanel.accent.default.background),
        contentAlignment = Alignment.Center
    ) {
        Image(painter = painterResource(id = R.drawable.sportbuff_ic_tick), contentDescription = "Selected")
    }
}
