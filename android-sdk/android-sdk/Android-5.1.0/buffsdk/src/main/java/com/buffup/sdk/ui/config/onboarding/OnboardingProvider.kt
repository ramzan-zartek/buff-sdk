package com.buffup.sdk.ui.config.onboarding

import com.buffup.sdk.data.api.models.config.OnboardRequest
import com.buffup.sdk.data.api.models.config.OnboardResponse
import com.buffup.sdk.data.api.models.config.WelcomeBuff
import com.buffup.sdk.data.repositories.config.ConfigDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import timber.log.Timber

internal interface OnboardingProvider {
    suspend fun checkIfUserNeedsOnboarding(
        userId: String?,
        streamId: String,
    ): Boolean
    suspend fun getWelcomeBuff(): Flow<WelcomeBuff?>
    suspend fun performOnboard(
        streamId: String,
        userId: String?,
        welcomeBuffId: String?,
    ): OnboardResponse?
}

internal class OnboardingProviderImp(
    private val onboardingService: OnboardingService,
    private val configDataStore: ConfigDataStore,
) : OnboardingProvider {

    override suspend fun checkIfUserNeedsOnboarding(userId: String?, streamId: String): Boolean {
        userId?.let { userId ->
            try {
                this.onboardingService.checkifUserOnboarded(streamId = streamId, userId = userId).let { response ->
                    return (response.code() == 404)
                }
            } catch (ex: Throwable) {
                Timber.e(ex)
                return false
            }
        }
        return false
    }

    override suspend fun getWelcomeBuff(): Flow<WelcomeBuff?> {
        return flow {
            val result = configDataStore.getStreamConfig().let { streamConfig ->
                return@let streamConfig?.config?.welcomeBuffId?.let { buffId ->
                    try {
                        if (streamConfig.config.welcomeBuffId.isBlank()) return@let null
                        return@let onboardingService.getWelcomeBuff(buffId = buffId).welcomeBuff
                    } catch (ex: Throwable) {
                        Timber.e(ex)
                        return@let null
                    }
                }
            }
            emit(result)
        }
    }

    override suspend fun performOnboard(
        streamId: String,
        userId: String?,
        welcomeBuffId: String?,
    ): OnboardResponse? {
        if (userId.isNullOrBlank() || welcomeBuffId.isNullOrBlank()) return null
        else try {
            return onboardingService.onboardUser(
                onboardBody = OnboardRequest(
                    streamId = streamId,
                    userId = userId,
                    welcomeBuffId = welcomeBuffId,
                )
            )
        } catch (ex: Throwable) {
            Timber.e(ex)
            return null
        }
    }
}
