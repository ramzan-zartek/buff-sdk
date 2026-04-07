package com.buffup.sdk.common.resources

import android.content.Context
import androidx.annotation.StringRes
import com.buffup.sdk.data.api.models.translations.StringResource
import com.buffup.sdk.data.api.models.translations.StringResources
import java.util.*

internal interface StringResHelperWriter {

    fun setStrings(languageCode: String, stringResources: StringResources?)

}

internal interface StringResHelper {

    fun getString(id: Int): String

    fun getString(id: Int, vararg formatArgs: Any): String

}

internal class StringResHelperImpl(
    private val context: Context
): StringResHelperWriter, StringResHelper {

    private var stringResources: StringResources? = null
    private var languageCode = "en"

    override fun setStrings(languageCode: String, stringResources: StringResources?) {
        this.languageCode = languageCode
        this.stringResources = stringResources
    }

    override fun getString(id: Int): String {
        return findById(id)?.value?.replace("\\", "") ?: context.getString(id)
    }

    override fun getString(@StringRes id: Int, vararg formatArgs: Any): String {
        return findById(id)?.value?.let { String.format(Locale(languageCode), it, *formatArgs) } ?: context.getString(id, *formatArgs)
    }

    private fun findById(id: Int): StringResource? {
        return stringResources?.strings?.firstOrNull { it.name == context.resources.getResourceEntryName(id) }
    }

}