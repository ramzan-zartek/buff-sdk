package com.buffup.sdk.data.api.models.translations

import org.simpleframework.xml.ElementList
import org.simpleframework.xml.Root

@Root(name = "resources", strict = false)
data class StringResources @JvmOverloads constructor(
    @field:ElementList(entry = "string", inline = true, required = false)
    @param:ElementList(entry = "string", inline = true, required = false)
    var strings: List<StringResource>? = null,
    @field:ElementList(entry = "plurals", inline = true, required = false)
    @param:ElementList(entry = "plurals", inline = true, required = false)
    var plurals: List<PluralsResource>? = null
)
