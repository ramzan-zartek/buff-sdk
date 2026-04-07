package com.buffup.sdk.data.repositories.reactions

import android.content.Context
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.drawable.toBitmap
import coil.ImageLoader
import coil.request.ImageRequest
import coil.request.SuccessResult
import com.buffup.sdk.common.analytics.Analytics
import com.buffup.sdk.common.analytics.Analytics.Companion.REACTIONS_TRIGGERED
import com.buffup.sdk.common.analytics.Analytics.Companion.REACTION_ID
import com.buffup.sdk.common.analytics.EventParam
import com.buffup.sdk.data.SimpleSubscriptionEventListener
import com.buffup.sdk.data.api.models.reactions.ReactionDto
import com.buffup.sdk.data.api.models.reactions.toDomainModel
import com.buffup.sdk.data.api.services.ReactionsService
import com.buffup.sdk.data.api.socket.ChannelManager
import com.buffup.sdk.domain.model.*
import com.buffup.sdk.ui.log.BuffLogger
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import timber.log.Timber
import java.util.*
import kotlin.random.Random

internal interface ReactionsRepository {

    suspend fun fetchAvailableReactions(): Flow<ReactionsConfig>

    fun getAvailableReactions(): Flow<ReactionsConfig>

    suspend fun sendReaction(reaction: Reaction)

    suspend fun fetchReactions(): Flow<List<ReactionEntity>>

    suspend fun observeReactionConfigChanges()
}

internal class ReactionsRepositoryImpl(
    private val streamId: String,
    private val clientName: String,
    private val reactionsService: ReactionsService,
    private val reactionsDataStore: ReactionsDataStore,
    private val channelManager: ChannelManager,
    private val gson: Gson,
    private val context: Context,
    private val analytics: Analytics,
    job: Job
) : ReactionsRepository {

    private val reactionsFlow = MutableStateFlow(emptyList<ReactionEntity>())
    private var sentReactions = mutableListOf<ReactionEntity>()

    private val bitmapStore = mutableMapOf<String, ImageBitmap>()

    private val coroutineScope = CoroutineScope(Dispatchers.IO + job)

    override suspend fun fetchAvailableReactions(): Flow<ReactionsConfig> {
        fetchReactionsData()
        return reactionsDataStore.getReactions()
    }

    private suspend fun fetchReactionsData() {
        kotlin.runCatching {
            reactionsService.getReactions(streamId)
        }.onSuccess { reactionConfig ->
            reactionConfig.availableReactions?.let { availableReactions ->
                fetchBitmaps(availableReactions.mapNotNull { it.imageURL })
            }
            reactionsDataStore.storeReactions(reactionConfig.toDomainModel())
        }
    }

    override fun getAvailableReactions(): Flow<ReactionsConfig> {
        return reactionsDataStore.getReactions()
    }

    override suspend fun sendReaction(reaction: Reaction) {
        kotlin.runCatching {
            reaction.imageUrl?.let {
                getBitmap(it)
                val reactionToBeDisplayed = ReactionEntity(
                    id = UUID.randomUUID().toString(),
                    delay = 0,
                    size = ReactionSize.LARGE,
                    url = it,
                    bitmap = bitmapStore[it],
                    speed = ReactionSpeed.NORMAL,
                    startingPositionPercentage = Random.Default.nextFloat(),
                    isLocal = true
                )
                this.sentReactions.add(reactionToBeDisplayed)
                reactionsFlow.value = listOf(reactionToBeDisplayed)
            }
            reactionsService.sendReaction(streamId, listOf(reaction.id))
        }.onFailure {
            BuffLogger.log("Failed to send reaction ${reaction.id}")
        }
    }

    override suspend fun fetchReactions(): Flow<List<ReactionEntity>> {
        channelManager.addChannelSubscription(
            channel = "broadcaster.$clientName.streams.$streamId.reactions.animations",
            subListener = object : SimpleSubscriptionEventListener() {
                override fun onMessageReceived(socketMessage: String, data: ByteArray) {
                    try {
                        val typeToken = object : TypeToken<List<ReactionDto>>() {}.type
                        val list: List<ReactionDto> = gson.fromJson(
                            socketMessage,
                            typeToken
                        )
                        coroutineScope.launch {
                            fetchBitmaps(list.mapNotNull { it.imageUrl })
                            val random = Random.Default
                            reactionsFlow.value = list.filter { reactionDto ->
                                val reactionToBeRemoved = sentReactions.firstOrNull {
                                    reactionDto.size == "SMALL" && it.url == reactionDto.imageUrl
                                }
                                reactionToBeRemoved?.let {
                                    sentReactions.remove(it)
                                }
                                reactionToBeRemoved == null
                            }.mapNotNull { reaction ->
                                reaction.imageUrl?.let { url ->
                                    bitmapStore[url]?.let { bitmap ->
                                        ReactionEntity(
                                            id = UUID.randomUUID().toString(),
                                            delay = (reaction.delay * 1000).toInt(),
                                            url = url,
                                            bitmap = bitmap,
                                            size = ReactionSize.valueOf(reaction.size),
                                            speed = ReactionSpeed.valueOf(reaction.speed),
                                            startingPositionPercentage = random.nextFloat(),
                                            isLocal = false
                                        )
                                    }
                                }
                            }
                        }
                    } catch (e: Exception) {
                        Timber.e(e)
                    }
                }
            }
        )
        return reactionsFlow
    }

    private suspend fun fetchBitmaps(reactions: List<String>) {
        coroutineScope {
            reactions.map { url ->
                async {
                    getBitmap(url)
                }
            }.awaitAll()
        }
    }

    private suspend fun getBitmap(url: String) {
        if (bitmapStore.containsKey(url).not()) {
            val imageLoader = ImageLoader(context)
            val request = ImageRequest.Builder(context)
                .data(url)
                .build()

            val result = imageLoader.execute(request)
            if (result is SuccessResult) {
                val drawable = result.drawable
                bitmapStore[url] = drawable.toBitmap().asImageBitmap()
            }
        }
    }

    override suspend fun observeReactionConfigChanges() {
        channelManager.addChannelSubscription(
            channel = "broadcaster.$clientName.streams.$streamId.reactions",
            subListener = object : SimpleSubscriptionEventListener() {
                override fun onMessageReceived(socketMessage: String, data: ByteArray) {
                    coroutineScope.launch {
                        fetchReactionsData()
                    }
                }
            }
        )
    }
}