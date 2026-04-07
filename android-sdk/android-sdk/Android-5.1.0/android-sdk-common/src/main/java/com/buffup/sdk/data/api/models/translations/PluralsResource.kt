package com.buffup.sdk.data.api.models.translations

import org.simpleframework.xml.Attribute
import org.simpleframework.xml.ElementList
import org.simpleframework.xml.Root
import org.simpleframework.xml.Text

@Root(name = "plurals", strict = false)
data class PluralsResource @JvmOverloads constructor(
    @field:Attribute(name = "name")
    @param:Attribute(name = "name")
    var name: String? = null,
    @field:ElementList(entry = "item", inline = true)
    @param:ElementList(entry = "item", inline = true)
    var items: List<ItemResource>? = null
)

@Root(name = "item", strict = false)
data class ItemResource @JvmOverloads constructor(
    @field:Attribute(name = "quantity")
    @param:Attribute(name = "quantity")
    var quantity: String? = null,
    @field:Text
    @param:Text
    var value: String? = null
)
