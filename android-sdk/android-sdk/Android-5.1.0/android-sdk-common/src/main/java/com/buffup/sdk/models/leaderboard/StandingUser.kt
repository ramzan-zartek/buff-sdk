package com.buffup.sdk.models.leaderboard

import android.os.Parcelable
import androidx.compose.runtime.Immutable
import com.buffup.sdk.data.api.models.account.Account
import com.buffup.sdk.ui.compose.topContainer.leaderboard.LeaderboardConst.ITEMS_TO_DISPLAY
import kotlinx.parcelize.IgnoredOnParcel
import kotlinx.parcelize.Parcelize
import java.util.*
import kotlin.properties.ReadOnlyProperty
import kotlin.reflect.KProperty

@Immutable
@Parcelize
internal data class StandingUser(
    val currentUser: Boolean = false,
    val leaderboardId: String = "",
    val entityId: String = "",
    val standing: StandingType = StandingType.NotPresent,
    override val id: String = "",
    override val opaqueID: String? = "",
    override val passportID: String? = "",
    override val email: String? = "",
    override var displayName: String = "",
    override val firstName: String = "",
    override val lastName: String = "",
    override val country: String? = "",
    override val avatarURL: String? = null,
    override val moderated: Boolean = false
) : Account(), Parcelable {

    @IgnoredOnParcel
    val points: Int
        get() = standing.points

    @IgnoredOnParcel
    val rank: Int by StandingProperty { it.rank }

    @IgnoredOnParcel
    val position: Int by StandingProperty { it.position }

    companion object {
        val empty = StandingUser()
        val emptyLists = MutableList(ITEMS_TO_DISPLAY) { empty }
        private val randomNum = IntRange(0, 20).random()
        val randomUsersList = IntRange(1, ITEMS_TO_DISPLAY).mapIndexed { index, item ->
            StandingUser(
                id = UUID.randomUUID().toString(),
                displayName = "abcdefghijklmnopqrstuvwxyz".random().toString(),
                standing = StandingType.Ranked(
                    points = IntRange(0, 100).random(),
                    rank = index,
                    position = index
                ),
                currentUser = randomNum == index
            )
        }
    }
}

internal fun StandingUser.isValidUser() = id.isNotEmpty()

internal sealed class StandingType(
    open val points: Int
) : Parcelable {

    @Parcelize
    internal object NotPresent : StandingType(0)

    @Parcelize
    internal data class Ranked(
        val rank: Int,
        val position: Int,
        override val points: Int,
    ) : StandingType(points)

    @Parcelize
    internal data class Percentile(
        override val points: Int,
        val position: Float
    ) : StandingType(points)
}

internal class StandingProperty(
    val block: (ranked: StandingType.Ranked) -> Int
) : ReadOnlyProperty<StandingUser, Int> {

    override fun getValue(thisRef: StandingUser, property: KProperty<*>): Int {
        if (thisRef.standing is StandingType.Ranked) {
            return block(thisRef.standing)
        }
        return 0
    }
}
