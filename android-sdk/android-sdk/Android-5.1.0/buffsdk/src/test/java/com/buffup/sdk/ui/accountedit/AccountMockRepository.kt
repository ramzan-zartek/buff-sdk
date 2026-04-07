// package com.buffup.sdk.ui.accountedit
//
// import com.buffup.sdk.data.repositories.account.AccountRepository
// import com.buffup.sdk.models.CompletableDataResult
// import com.buffup.sdk.models.DataResult
// import com.buffup.sdk.models.account.Account
// import kotlinx.coroutines.flow.MutableStateFlow
// import kotlinx.coroutines.flow.StateFlow
// import java.io.File
//
// internal object AccountMockRepository {
//
//    val repository = object : AccountRepository {
//
//        override fun updatePoints(points: Int) {
//        }
//
//        override fun setPoints(points: Int) {
//        }
//
//        override fun getPoints(): StateFlow<Long> {
//            return MutableStateFlow(1)
//        }
//
//        override fun getAccount(): StateFlow<Account?> {
//            return MutableStateFlow(
//                Account(
//                    points = 1,
//                    userName = "",
//                    firstName = "",
//                    lastName = "",
//                    locale = "",
//                    followers = 0,
//                    following = 0,
//                    followRequests = 0,
//                    id = 0,
//                    photo = "",
//                    public = true,
//                    globalRank = 0,
//                    email = "",
//                    favoriteTeam = "",
//                    favoriteSport = ""
//                )
//            )
//        }
//
//        override suspend fun performOnboarding() {
//        }
//
//        override suspend fun getAccount(refreshCache: Boolean): DataResult<Account> {
//            return DataResult.Success(
//                Account(
//                    points = 1,
//                    userName = "",
//                    firstName = "",
//                    lastName = "",
//                    locale = "",
//                    followers = 0,
//                    following = 0,
//                    followRequests = 0,
//                    id = 0,
//                    photo = "",
//                    public = true,
//                    globalRank = 0,
//                    email = "",
//                    favoriteTeam = "",
//                    favoriteSport = ""
//                )
//            )
//        }
//
//        override suspend fun updateUsername(username: String): CompletableDataResult {
//            return CompletableDataResult.Success
//        }
//
//        override suspend fun updateEmail(email: String): DataResult<Account> {
//            return DataResult.Success(
//                Account(
//                    points = 1,
//                    userName = "",
//                    firstName = "",
//                    lastName = "",
//                    locale = "",
//                    followers = 0,
//                    following = 0,
//                    followRequests = 0,
//                    id = 0,
//                    photo = "",
//                    public = true,
//                    globalRank = 0,
//                    email = email,
//                    favoriteTeam = "",
//                    favoriteSport = ""
//                )
//            )
//        }
//
//        override suspend fun updateAvatar(file: File): CompletableDataResult {
//            return CompletableDataResult.Success
//        }
//    }
// }
