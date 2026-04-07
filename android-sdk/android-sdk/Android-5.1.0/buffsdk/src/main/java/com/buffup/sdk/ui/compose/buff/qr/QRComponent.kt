package com.buffup.sdk.ui.compose.buff.qr

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.toUpperCase
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.buffup.sdk.ui.compose.buff.common.GradientCard
import com.buffup.sdk.ui.theme.BuffTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun QRComponent(
    bitmap: Bitmap,
    taglines: List<String>
) {
    val uiScope = rememberCoroutineScope()
    val prefixes = mutableListOf<String>()
    val suffixes = mutableListOf<String>()
    taglines.iterator().forEach {
        val words = it.split(' ', limit = 2)
        prefixes.add(words.getOrNull(0) ?: "")
        suffixes.add(words.getOrNull(1) ?: "")
    }
    val textPair = remember { mutableStateOf(prefixes[0] to suffixes[0]) }
    LaunchedEffect(key1 = Unit) {
        uiScope.launch {
            var index = 0
            while (true) {
                delay(2000L)
                index = (index + 1) % (prefixes.size)
                textPair.value = prefixes[index] to suffixes[index]
            }
        }
    }
    GradientCard(
        modifier = Modifier
            .wrapContentSize()
    ) {
        Column(
            modifier = Modifier
                .padding(10.dp)
        ) {
            Image(
                modifier = Modifier.size(120.dp),
                painter = BitmapPainter(bitmap.asImageBitmap()),
                contentDescription = "QRCode"
            )
            val annotatedString = buildAnnotatedString {
                append(textPair.value.first)
                withStyle(
                    style = SpanStyle(
                        color = BuffTheme.colors.floatingPanel.default.text,
                        fontWeight = FontWeight.SemiBold
                    )
                ) {
                    append(" ${textPair.value.second}")
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally),
                text = annotatedString.toUpperCase(),
                color = BuffTheme.colors.floatingPanel.accent.default.background,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
        }
    }
}
