package com.buffup.sdk.ui.compose.topContainer.friends

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation

// coverts 111122223333 to 1111 2222 3333
internal val groupCodeOffsetTranslator = object : OffsetMapping {
    override fun originalToTransformed(offset: Int): Int {
        if (offset <= 3) return offset
        if (offset <= 7) return offset + 1
        if (offset <= 11) return offset + 2
        return 14
    }

    override fun transformedToOriginal(offset: Int): Int {
        if (offset <= 4) return offset
        if (offset <= 9) return offset - 1
        if (offset <= 14) return offset - 2
        return 12
    }
}

internal fun getGroupCodeTransformation(): VisualTransformation {
    return VisualTransformation { text ->
        val trimmed =
            if (text.text.length >= 12) text.text.substring(0..11) else text.text
        var out = ""
        for (i in trimmed.indices) {
            out += trimmed[i]
            if (i % 4 == 3 && i != 12) out += " "
        }
        TransformedText(AnnotatedString(out.uppercase()), groupCodeOffsetTranslator)
    }
}
