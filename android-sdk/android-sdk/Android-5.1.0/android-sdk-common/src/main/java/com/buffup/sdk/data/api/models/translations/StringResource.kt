package com.buffup.sdk.data.api.models.translations

import org.simpleframework.xml.Attribute
import org.simpleframework.xml.Root
import org.simpleframework.xml.Text

@Root(name = "string", strict = false)
data class StringResource @JvmOverloads constructor(
    @field:Attribute(name = "name")
    @param:Attribute(name = "name")
    var name: String? = null,
    @field:Text
    @param:Text
    var value: String? = null
)
