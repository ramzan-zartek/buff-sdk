// package com.buffup.sdk.ui.group
//
// import androidx.arch.core.executor.testing.InstantTaskExecutorRule
// import com.buffup.sdk.common.analytics.Analytics
// import com.buffup.sdk.data.api.models.group.Group
// import com.buffup.sdk.data.api.models.group.GroupInformation
// import com.buffup.sdk.data.api.models.group.InviteCode
// import com.buffup.sdk.data.api.models.group.toDomainModel
// import com.buffup.sdk.data.api.models.leaderboard.toDomainModel
// import com.buffup.sdk.data.repositories.group.GroupRepository
// import com.buffup.sdk.data.store.GroupStore
// import com.buffup.sdk.di.*
// import com.buffup.sdk.models.CompletableDataResult
// import com.buffup.sdk.models.DataResult
// import com.buffup.sdk.models.leaderboard.LeaderBoardUser
// import com.buffup.sdk.ui.accountedit.AccountMockRepository
// import com.buffup.sdk.ui.buffs.BuffsMockRepository
// import com.buffup.util.CoroutineTestRule
// import com.nhaarman.mockitokotlin2.mock
// import kotlinx.coroutines.flow.Flow
// import kotlinx.coroutines.flow.flowOf
// import kotlinx.coroutines.runBlocking
// import org.junit.*
// import org.junit.runner.RunWith
// import org.koin.core.context.startKoin
// import org.koin.core.context.stopKoin
// import org.koin.test.KoinTest
// import org.mockito.MockitoAnnotations
// import org.mockito.junit.MockitoJUnitRunner
//
// @RunWith(MockitoJUnitRunner::class)
// internal class GroupViewModelTest : KoinTest {
//
//    @get:Rule
//    val coroutineTestRule = CoroutineTestRule()
//
//    @get:Rule
//    val instantTaskExecutorRule = InstantTaskExecutorRule()
//
//    private val mockAnalytics: Analytics = mock()
//
//    private val groupRepository = object : GroupRepository {
//        override suspend fun createGroup(): Flow<Group> {
//            return flowOf(GroupMockDataSource.generateGroupResponse().data.group.toDomainModel())
//        }
//
//        override suspend fun getGroups(): Flow<List<Group>> {
//            return flowOf(listOf(GroupMockDataSource.generateGroupResponse().data.group.toDomainModel()))
//        }
//
//        override suspend fun getGroup(groupId: String): Flow<DataResult<Group>> {
//            return flowOf(
//                DataResult.Success(
//                    GroupMockDataSource.generateGroupResponse(id = groupId).data.group.toDomainModel()
//                )
//            )
//        }
//
//        override suspend fun getFriendGroup(): Flow<DataResult<Group>> {
//            return flowOf(
//                DataResult.Success(
//                    GroupMockDataSource.generateGroupResponse().data.group.toDomainModel()
//                )
//            )
//        }
//
//        override suspend fun getGroupFromCode(code: String): Flow<DataResult<GroupInformation>> {
//            return flowOf(
//                DataResult.Success(
//                    GroupInformation("", "")
//                )
//            )
//        }
//
//        override suspend fun joinGroup(
//            groupId: String,
//            inviteCode: InviteCode
//        ): Flow<CompletableDataResult> {
//            return flowOf(CompletableDataResult.Success)
//        }
//
//        override suspend fun refreshGroupCode(groupId: String): Flow<InviteCode> {
//            return flowOf(InviteCode(""))
//        }
//
//        override suspend fun lockGroup(groupId: String): Flow<DataResult<InviteCode>> {
//            return flowOf(DataResult.Success(InviteCode("")))
//        }
//
//        override suspend fun unLockGroup(groupId: String): Flow<DataResult<InviteCode>> {
//            return flowOf(DataResult.Success(InviteCode("")))
//        }
//
//        override suspend fun deleteGroup(groupId: String): Flow<CompletableDataResult> {
//            return flowOf(CompletableDataResult.Success)
//        }
//
//        override suspend fun leaveGroup(groupId: String): Flow<CompletableDataResult> {
//            return flowOf(CompletableDataResult.Success)
//        }
//
//        override suspend fun getGroupLeaderboard(groupId: String): Flow<DataResult<List<LeaderBoardUser>>> {
//            return flowOf(
//                DataResult.Success(
//                    GroupMockDataSource.getTestResponse().data?.toDomainModel()!!
//                )
//            )
//        }
//    }
//
//    private lateinit var groupViewModel: GroupViewModel
//
//    @Before
//    fun before() {
//        MockitoAnnotations.openMocks(this)
//
//        startKoin {
//            modules(
//                listOf(
//                    commonModule, networkModule, dataModule, viewModelModule, storeModule
//                )
//            )
//        }
//        groupViewModel = GroupViewModel(
//            accountRepository = AccountMockRepository.repository,
//            buffsRepository = BuffsMockRepository.repository,
//            groupStore = GroupStore(
//                analytics = mockAnalytics,
//                groupRepository = groupRepository
//            )
//        )
//
//        groupViewModel.getDate("group_id")
//    }
//
//    @After
//    fun after() {
//        stopKoin()
//    }
//
//    @Test
//    fun `init should update group data`() {
//        runBlocking {
//            Assert.assertEquals(
//                GroupMockDataSource.generateGroupResponse().data.group.toDomainModel(),
//                groupViewModel.groupUiState.value.group
//            )
//        }
//    }
//
//    @Test
//    fun `calling getFriendsGroup should update group data`() {
//        runBlocking {
//            groupViewModel.getFriendsGroup()
//            Assert.assertEquals(
//                GroupMockDataSource.generateGroupResponse().data.group.toDomainModel(),
//                groupViewModel.groupUiState.value.group
//            )
//        }
//    }
//
//    @Test
//    fun `cant join group if you are part of a group`() {
//        runBlocking {
//            Assert.assertEquals(groupViewModel.groupUiState.value.isPartOfGroup(), true)
//            groupViewModel.deleteGroup()
//            Assert.assertEquals(groupViewModel.groupUiState.value.isPartOfGroup(), false)
//            groupViewModel.createFriendsGroup()
//            Assert.assertEquals(groupViewModel.groupUiState.value.isPartOfGroup(), true)
//        }
//    }
//
//    @Test
//    fun `leaderBoard should return LeaderBoardViewContent, when repository return data success`() {
//        runBlocking {
//            Assert.assertEquals(
//                GroupMockDataSource.getTestResponse().data?.toDomainModel(),
//                groupViewModel.leaderboardUiStateState.value.leaderBoardUsers
//            )
//        }
//    }
// }
