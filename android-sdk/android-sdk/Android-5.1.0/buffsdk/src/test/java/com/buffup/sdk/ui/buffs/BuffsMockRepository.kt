// package com.buffup.sdk.ui.buffs
//
// import com.buffup.sdk.data.api.models.account.Standing
// import com.buffup.sdk.data.api.models.stream.StreamSummaryResponse
// import com.buffup.sdk.data.repositories.buffs.BuffsRepository
// import com.buffup.sdk.models.DataResult
// import kotlinx.coroutines.flow.Flow
// import kotlinx.coroutines.flow.MutableStateFlow
// import kotlinx.coroutines.flow.StateFlow
// import kotlinx.coroutines.flow.flowOf
//
// internal object BuffsMockRepository {
//    val repository = object : BuffsRepository {
//        override fun init(isVod: Boolean, startTimestamp: Long?, nextBuffTimeListener: (time: Long?) -> Unit) {
//        }
//
//        override suspend fun observeUserSettings() {
//        }
//
//        override fun getBuff(): Buff? {
//            return BuffMockDataSource.generateBuff()
//        }
//
//        override fun setNewBuffListener(onNewBuff: () -> Unit) {
//        }
//
//        override fun setMissedBuffsListener(onMissedBuff: (count: Int) -> Unit) {
//        }
//
//        override fun sendAnswer(buffId: Int, answerId: Int) {
//        }
//
//        override fun snooze() {
//        }
//
//        override fun unSnooze() {
//        }
//
//        override fun setVideoProgress(millis: Long) {
//        }
//
//        override suspend fun getStreamSummary(): DataResult<StreamSummaryResponse> {
//            return DataResult.Success(BuffMockDataSource.generateStreamSummaryResponse())
//        }
//
//        override suspend fun getStreamStanding(): Flow<DataResult<Standing>> {
//            return flowOf(DataResult.Success(Standing(10, 4)))
//        }
//
//        override fun release() {
//        }
//
//        override fun newBuffNotification(): StateFlow<Buff?> {
//            return MutableStateFlow(BuffMockDataSource.generateBuff())
//        }
//    }
// }
