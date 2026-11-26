package com.inkedin.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.inkedin.app.model.Tatuador
import com.inkedin.app.network.RetrofitClient

@Composable
fun TatuadorCard(
    tatuador: Tatuador,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val estilos = tatuador.estilos.orEmpty()
    val nota = tatuador.avaliacaoMedia ?: 0.0

    Card(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Avatar(nome = tatuador.nome, fotoUrl = RetrofitClient.imageUrl(tatuador.fotoPerfil))

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    tatuador.nome,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )

                val local = listOfNotNull(tatuador.cidade, tatuador.estado)
                    .filter { it.isNotBlank() }.joinToString(", ")
                if (local.isNotEmpty()) {
                    Text("📍 $local", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }

                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    AvaliacaoStars(nota)
                    Text(
                        if (nota > 0) "%.1f".format(nota) else "Novo",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                if (estilos.isNotEmpty()) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        estilos.take(2).forEach { EstiloChip(it, compacto = true) }
                        if (estilos.size > 2) EstiloChip("+${estilos.size - 2}", compacto = true)
                    }
                }

                Text(
                    formatarPreco(tatuador.valorMinimo, tatuador.valorMaximo),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
}

@Composable
private fun Avatar(nome: String, fotoUrl: String?) {
    Box(
        modifier = Modifier
            .size(60.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center,
    ) {
        if (fotoUrl != null) {
            AsyncImage(
                model = fotoUrl,
                contentDescription = "Foto de $nome",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            Text(
                nome.take(1).uppercase(),
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

private fun formatarPreco(min: Double?, max: Double?): String = when {
    min != null && min > 0 && max != null && max > 0 -> "R$ ${min.toInt()} – R$ ${max.toInt()}"
    min != null && min > 0 -> "A partir de R$ ${min.toInt()}"
    else -> "Preço a consultar"
}