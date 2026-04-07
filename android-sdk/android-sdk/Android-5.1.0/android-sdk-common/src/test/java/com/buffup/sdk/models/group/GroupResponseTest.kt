// package com.buffup.sdk.models.group
//
// import com.buffup.sdk.data.api.models.group.GroupResponse
// import com.buffup.sdk.data.api.models.group.toDomainModel
// import org.junit.Assert
// import org.junit.Test
//
// internal class GroupResponseTest {
//
//    @Test
//    fun `should return Correct Group`() {
//
//        val groupResponse = GroupResponse(
//            id = "group_id",
//            inviteCode = "ZXCVBN",
//            name = "Test",
//            ownerId = "owner_id",
//            membersCount = 2,
//            createdAt = null,
//            updatedAt = null,
//            isOwner = true,
//            isLocked = false
//        )
//
//        val group = groupResponse.toDomainModel()
//
//        Assert.assertEquals(group.id, groupResponse.id)
//        Assert.assertEquals(group.inviteCode, groupResponse.inviteCode)
//        Assert.assertEquals(group.name, groupResponse.name)
//        Assert.assertEquals(group.ownerId, groupResponse.ownerId)
//        Assert.assertEquals(group.membersCount, groupResponse.membersCount)
//        Assert.assertEquals(group.createdAt, groupResponse.createdAt)
//        Assert.assertEquals(group.updatedAt, groupResponse.updatedAt)
//        Assert.assertEquals(group.isOwner, groupResponse.isOwner)
//        Assert.assertEquals(group.isLocked, groupResponse.isLocked)
//    }
// }
