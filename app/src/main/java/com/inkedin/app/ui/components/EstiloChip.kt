package com.inkedin.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun EstiloChip(
    texto: String,
    modifier: Modifier = Modifier,
    selecionado: Boolean = false,
    compacto: Boolean = false,
    onClick: (() -> Unit)? = null,
) {
    val ouro = MaterialTheme.colorScheme.primary
    val forma = RoundedCornerShape(20.dp)

    Text(
        text = texto,
        color = if (selecionado) ouro else MaterialTheme.colorScheme.onSurfaceVariant,
        fontSize = if (compacto) 11.sp else 13.sp,
        fontWeight = if (selecionado) FontWeight.Bold else FontWeight.Medium,
        maxLines = 1,
        modifier = modifier
            .clip(forma)
            .background(if (selecionado) ouro.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surfaceVariant)
            .border(1.dp, if (selecionado) ouro else MaterialTheme.colorScheme.outline, forma)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = if (compacto) 8.dp else 12.dp, vertical = if (compacto) 3.dp else 6.dp),
    )
}