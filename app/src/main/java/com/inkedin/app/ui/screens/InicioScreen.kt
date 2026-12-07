package com.inkedin.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Tela de início para quem ainda não entrou na conta,
// inspirada na página inicial da versão web do InkedIn
@Composable
fun InicioScreen(
    onExplorar: () -> Unit,
    onCriarConta: () -> Unit,
    onEntrar: () -> Unit,
) {
    val ouro = MaterialTheme.colorScheme.primary

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 8.dp),
    ) {
        // Topo: logo + entrar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = buildAnnotatedString {
                    withStyle(SpanStyle(color = MaterialTheme.colorScheme.onBackground)) { append("Inked") }
                    withStyle(SpanStyle(color = ouro)) { append("In") }
                },
                fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold,
                fontFamily = FontFamily.Serif,
            )
            TextButton(onClick = onEntrar) {
                Text("Entrar", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        Spacer(Modifier.height(24.dp))

        // Selo
        Text(
            "✦ Plataforma de tatuagem",
            color = ouro,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Serif,
            modifier = Modifier
                .border(1.dp, ouro.copy(alpha = 0.6f), RoundedCornerShape(50))
                .background(ouro.copy(alpha = 0.10f), RoundedCornerShape(50))
                .padding(horizontal = 12.dp, vertical = 5.dp),
        )

        Spacer(Modifier.height(16.dp))

        // Título em duas linhas: a segunda em dourado
        Text(
            "Encontre o tatuador",
            color = MaterialTheme.colorScheme.onBackground,
            fontSize = 30.sp,
            lineHeight = 36.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Serif,
        )
        Text(
            "perfeito para você",
            color = ouro,
            fontSize = 30.sp,
            lineHeight = 36.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Serif,
        )

        Spacer(Modifier.height(16.dp))

        Text(
            "Conectamos você aos melhores artistas de tatuagem do Brasil. " +
                "Filtre por estilo, cidade e avaliação.",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 15.sp,
            lineHeight = 23.sp,
            fontFamily = FontFamily.Serif,
        )

        Spacer(Modifier.height(28.dp))

        Button(
            onClick = onExplorar,
            shape = MaterialTheme.shapes.small,
            modifier = Modifier.fillMaxWidth().height(50.dp),
        ) {
            Text("Explorar tatuadores", fontWeight = FontWeight.Bold)
        }

        Spacer(Modifier.height(12.dp))

        OutlinedButton(
            onClick = onCriarConta,
            shape = MaterialTheme.shapes.small,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth().height(50.dp),
        ) {
            Text("Criar conta grátis", color = MaterialTheme.colorScheme.onBackground)
        }

        Spacer(Modifier.height(24.dp))

        // Ilustração: "INK" só com contorno e estilos flutuando em volta
        Box(
            modifier = Modifier.fillMaxWidth().height(230.dp),
        ) {
            Text(
                "INK",
                style = TextStyle(
                    color = ouro.copy(alpha = 0.7f),
                    fontSize = 96.sp,
                    fontFamily = FontFamily.Serif,
                    drawStyle = Stroke(width = 3f),
                ),
                modifier = Modifier.align(Alignment.Center),
            )
            ChipEstilo("Realismo", Modifier.align(Alignment.TopStart).offset(x = 8.dp, y = 28.dp))
            ChipEstilo("Blackwork", Modifier.align(Alignment.TopEnd).offset(y = 4.dp))
            ChipEstilo("Fine Line", Modifier.align(Alignment.BottomStart).offset(y = (-28).dp))
            ChipEstilo("Old School", Modifier.align(Alignment.BottomEnd).offset(x = (-8).dp, y = (-4).dp))
        }

        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun ChipEstilo(texto: String, modifier: Modifier = Modifier) {
    val ouro = MaterialTheme.colorScheme.primary
    Text(
        "✦ $texto",
        color = ouro,
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        fontFamily = FontFamily.Serif,
        modifier = modifier
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(50))
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(50))
            .padding(horizontal = 12.dp, vertical = 6.dp),
    )
}
