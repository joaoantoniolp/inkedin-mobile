package com.inkedin.app.ui.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

@Composable
fun AvaliacaoStars(nota: Double, modifier: Modifier = Modifier) {
    val cheias = nota.roundToInt().coerceIn(0, 5)
    val ouro = MaterialTheme.colorScheme.primary
    val vazia = MaterialTheme.colorScheme.outline

    Text(
        text = buildAnnotatedString {
            repeat(5) { i ->
                withStyle(SpanStyle(color = if (i < cheias) ouro else vazia)) { append("★") }
            }
        },
        fontSize = 14.sp,
        modifier = modifier,
    )
}