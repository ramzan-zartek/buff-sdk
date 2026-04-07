package com.buffup.sdk.di

import com.buffup.sdk.client.ClientScope
import com.buffup.sdk.common.Constants
import com.buffup.sdk.common.extensions.getStreamScope
import com.buffup.sdk.data.store.GroupStore
import org.koin.core.qualifier.named
import org.koin.dsl.module

internal val storeModule = module {

    scope(named(Constants.Koin.STREAM_SCOPE)) {
        scoped { (streamId: String) ->
            GroupStore(
                analytics = get(),
                groupRepository = getStreamScope(streamId),
                socketChannelManager = getStreamScope(streamId),
                gson = get(),
                accountRepository = get(),
                clientName = get<ClientScope>().account
            )
        }
    }
}
