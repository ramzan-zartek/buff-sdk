package com.buffup.sdk.ui.group

import com.buffup.sdk.data.store.GroupStore
import com.buffup.sdk.ui.base.BaseViewModel
import kotlinx.coroutines.launch

internal abstract class GroupBaseViewModel(
    private val groupStore: GroupStore
) : BaseViewModel() {

    fun deleteGroup() {
        viewModelScope.launch {
            groupStore.deleteGroup()
        }
    }

    fun leaveGroup() {
        viewModelScope.launch {
            groupStore.leaveGroup()
        }
    }

    fun switchGroupLockState(groupId: String? = null, setLock: Boolean? = null) {
        viewModelScope.launch {
            groupStore.switchGroupLockState(groupId, setLock)
        }
    }

    fun refreshInviteCode() {
        viewModelScope.launch {
            groupStore.refreshInviteCode()
        }
    }

    fun unlockGroup(id: String) {
        viewModelScope.launch {
            groupStore.unlockGroup(id)
        }
    }

    fun createFriendsGroup() {
        viewModelScope.launch {
            groupStore.createFriendsGroup()
        }
    }
}
