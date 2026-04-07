package com.buffup.sdk.data.api.models.account

internal abstract class Account {
    abstract val id: String
    abstract val opaqueID: String?
    abstract val passportID: String?
    abstract val email: String?
    abstract val displayName: String
    abstract val firstName: String
    abstract val lastName: String
    abstract val country: String?
    abstract val avatarURL: String?
    abstract val moderated: Boolean
}
