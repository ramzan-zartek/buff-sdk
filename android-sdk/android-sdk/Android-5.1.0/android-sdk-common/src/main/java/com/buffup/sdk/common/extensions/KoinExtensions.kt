package com.buffup.sdk.common.extensions

import androidx.lifecycle.ViewModel
import com.buffup.sdk.common.Constants
import com.buffup.sdk.common.KoinScopeFactory
import com.buffup.sdk.di.StreamScope
import com.buffup.sdk.models.stream.StreamSummary
import org.koin.androidx.viewmodel.ViewModelOwnerDefinition
import org.koin.androidx.viewmodel.scope.getViewModel
import org.koin.core.component.KoinComponent
import org.koin.core.parameter.ParametersDefinition
import org.koin.core.parameter.parametersOf
import org.koin.core.qualifier.Qualifier
import org.koin.core.qualifier.named
import org.koin.core.scope.Scope
import org.koin.mp.KoinPlatformTools

fun KoinComponent.getOrCreateStreamScope(stream: StreamSummary): StreamScope {
    val streamScope = StreamScope(
        gameId = stream.gameIds.firstOrNull().orEmpty(),
        streamId = stream.id
    )
    return getKoin().getOrCreateScope(
        scopeId = streamScope.scopeId,
        qualifier = named(Constants.Koin.STREAM_SCOPE),
    ).get(parameters = { parametersOf(streamScope) })
}

internal inline fun <reified T : Any> KoinComponent.getStreamScoped(
    streamId: String,
    qualifier: Qualifier? = null,
): T = getKoin().getScope(scopeId = streamId).get(
    parameters = streamScopeParameters(scopeId = streamId),
    qualifier = qualifier,
)

internal inline fun <reified T : Any> KoinComponent.injectStreamScoped(
    streamId: String,
    qualifier: Qualifier? = null,
    mode: LazyThreadSafetyMode = KoinPlatformTools.defaultLazyMode(),
): Lazy<T> = lazy(mode) { getStreamScoped(streamId = streamId, qualifier = qualifier) }

internal inline fun <reified T : ViewModel> KoinComponent.getViewModelStreamScoped(
    streamId: String,
    noinline viewModelOwnerDefinition: ViewModelOwnerDefinition,
    qualifier: Qualifier? = null
): T = getKoin().getScope(scopeId = streamId)
    .getViewModel(
        qualifier = qualifier,
        owner = viewModelOwnerDefinition,
    )

internal inline fun <reified T : ViewModel> KoinComponent.injectViewModelStreamScoped(
    streamId: String,
    noinline viewModelOwnerDefinition: ViewModelOwnerDefinition,
    qualifier: Qualifier? = null,
    mode: LazyThreadSafetyMode = KoinPlatformTools.defaultLazyMode(),
): Lazy<T> = lazy(mode) { getViewModelStreamScoped(streamId, viewModelOwnerDefinition, qualifier) }

internal inline fun <reified T : Any> Scope.getStreamScope(
    streamId: String,
): T = getScope(
    KoinScopeFactory.getStreamScope(streamId)
).get(parameters = streamScopeParameters(scopeId = streamId))

private fun streamScopeParameters(
    scopeId: String,
): ParametersDefinition = { parametersOf(scopeId) }

internal fun KoinComponent.deleteScope(stream: StreamSummary) {
    getKoin().deleteScope(
        scopeId = stream.id,
    )
}
