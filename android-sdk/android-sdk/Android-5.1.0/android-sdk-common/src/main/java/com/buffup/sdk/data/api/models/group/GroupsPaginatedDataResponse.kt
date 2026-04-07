package com.buffup.sdk.data.api.models.group

internal data class GroupsPaginatedDataResponse(
    val groups: List<GroupResponse>,
    val pagination: Pagination,
    val token: String
)

internal data class GroupsPaginatedMembersResponse(
    val members: List<Member>,
    val pagination: Pagination,
)
