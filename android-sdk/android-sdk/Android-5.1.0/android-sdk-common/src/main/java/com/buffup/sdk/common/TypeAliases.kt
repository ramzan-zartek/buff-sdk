package com.buffup.sdk.common

import com.buffup.sdk.data.api.models.account.StandingUserAccount
import com.buffup.sdk.models.leaderboard.StandingUser
import com.buffup.sdk.models.state.ProfileSummary

internal typealias LeaderBoardViewStandings = List<StandingUser>

internal typealias StateDataType = Pair<ProfileSummary, List<StandingUserAccount>>
