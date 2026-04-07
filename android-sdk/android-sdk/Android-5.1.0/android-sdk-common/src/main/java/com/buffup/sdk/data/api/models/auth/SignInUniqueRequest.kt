package com.buffup.sdk.data.api.models.auth

import com.google.gson.annotations.SerializedName

/**
 * Sign in with unique request's body
 *
 * @param uuid unique id, example: "123-456"
 * @param username unique username, example: "user1234"
 * @param firstName user first name, example: "Marian"
 * @param lastName user last name, example: "Rejewski"
 * @param email user email address, example: "user@mail.com"
 * @param locale device locale, example: "el"
 * @response SingInResponse
 */
internal data class SignInUniqueRequest(

    @SerializedName("uuid") val uuid: String,
    // @SerializedName("username") val username: String,
    // @SerializedName("first_name") val firstName: String,
    // @SerializedName("last_name") val lastName: String,
    // @SerializedName("email") val email: String,
    @SerializedName("locale") val locale: String

)
