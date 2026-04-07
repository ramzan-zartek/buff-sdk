// package com.buffup.sdk.repository.group
//
// import com.buffup.sdk.data.api.models.group.Group
// import com.buffup.sdk.data.api.services.GroupService
// import com.buffup.sdk.data.repositories.group.GroupRepository
// import com.buffup.sdk.data.repositories.group.GroupRepositoryImp
// import com.buffup.sdk.di.commonModule
// import com.buffup.sdk.di.dataModule
// import com.buffup.sdk.di.networkModule
// import com.buffup.sdk.di.viewModelModule
// import com.buffup.sdk.models.DataResult
// import com.buffup.sdk.models.leaderboard.LeaderBoardUser
// import com.buffup.sdk.repository.BaseRepositoryTests
// import com.buffup.sdk.ui.group.GroupMockDataSource
// import com.buffup.util.CoroutineTestRule
// import com.google.gson.Gson
// import com.nhaarman.mockitokotlin2.any
// import com.nhaarman.mockitokotlin2.mock
// import com.nhaarman.mockitokotlin2.whenever
// import kotlinx.coroutines.ExperimentalCoroutinesApi
// import kotlinx.coroutines.flow.single
// import kotlinx.coroutines.runBlocking
// import org.junit.Assert.assertEquals
// import org.junit.Before
// import org.junit.Rule
// import org.junit.Test
// import org.junit.runner.RunWith
// import org.koin.core.context.startKoin
// import org.koin.test.inject
// import org.mockito.junit.MockitoJUnitRunner
// import retrofit2.Response
//
// @OptIn(ExperimentalCoroutinesApi::class)
// @RunWith(MockitoJUnitRunner::class)
// internal class GroupRepositoryTest : BaseRepositoryTests() {
//
//    private val groupService = mock<GroupService>()
//
//    private lateinit var groupRepository: GroupRepository
//    private val gson: Gson by inject()
//
//    private val groupMockResponse = GroupMockDataSource
//
//    @get:Rule
//    val coroutineTestRule = CoroutineTestRule()
//
//    @Before
//    fun before() {
//        startKoin {
//            modules(
//                listOf(
//                    commonModule, networkModule, dataModule, viewModelModule
//                )
//            )
//        }
//
//        groupRepository = GroupRepositoryImp(
//            groupService,
//            0,
//            gson,
//        )
//    }
//
//    @Test
//    fun `get group by id return correct group`() {
//        runBlocking {
//
//            val groupId = "group_id"
//            whenever(groupService.getGroup(any())).thenReturn(groupMockResponse.generateGroupResponse(groupId))
//            val result = groupRepository.getGroup(groupId).single()
//
//            assert(result is DataResult.Success<Group>)
//            val group = (result as DataResult.Success<Group>).data
//            assertEquals(groupId, group.id)
//        }
//    }
//
//    @Test
//    fun `get friends group return correct group`() {
//        runBlocking {
//
//            whenever(groupService.getFriendGroup()).thenReturn(groupMockResponse.generateGroupResponse())
//            val result = groupRepository.getFriendGroup().single()
//
//            assert(result is DataResult.Success<Group>)
//        }
//    }
//
//    @Test
//    fun `friends group leaderboard response should return correct ranks`() {
//        runBlocking {
//
//            whenever(groupService.getGroupLeaderboard(any(), any(), any(), any()))
//                .thenReturn(groupMockResponse.getTestResponse())
//
//            val result = groupRepository.getGroupLeaderboard("group_id").single()
//
//            assert(result is DataResult.Success<List<LeaderBoardUser>>)
//
//            (result as DataResult.Success<List<LeaderBoardUser>>).let {
//                assertEquals(it.data.size, 5)
//                assertEquals(it.data[0].id, 2)
//                assertEquals(it.data[1].id, 0)
//                assertEquals(it.data[2].id, 1)
//                assertEquals(it.data[3].id, 3)
//                assertEquals(it.data[4].id, 4)
//            }
//        }
//    }
//
//    @Test
//    fun `locking should delete the access code`() {
//        runBlocking {
//
//            val groupId = "group_id"
//
//            whenever(groupService.lockGroup(any())).thenReturn(Response.success(Unit))
//            val result = groupRepository.lockGroup(groupId).single()
//            val group = groupMockResponse.generateGroupResponse(isLocked = result is DataResult.Success)
//
//            assertEquals(group.data.group.inviteCode, null)
//        }
//    }
// }
