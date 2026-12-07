package com.inkedin.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.inkedin.app.ui.components.EstiloChip
import com.inkedin.app.ui.components.PoliticaPrivacidadeDialog
import com.inkedin.app.viewmodel.AuthViewModel

@Composable
fun ContaScreen(
    onSair: () -> Unit,
    viewModel: AuthViewModel = viewModel(),
) {
    val usuario by viewModel.usuario.collectAsState()
    var confirmarExclusao by remember { mutableStateOf(false) }
    var mostrarPolitica by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        usuario?.let { u ->
            Box(
                modifier = Modifier
                    .size(88.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .border(2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    u.nome.take(1).uppercase(),
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                )
            }

            Spacer(Modifier.height(16.dp))
            Text(u.nome, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Text(u.email, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(12.dp))
            EstiloChip(
                texto = if (u.tipo == "tatuador") "Tatuador" else "Cliente",
                selecionado = true,
                compacto = true,
            )
        }

        Spacer(Modifier.height(32.dp))

        OutlinedButton(
            onClick = { viewModel.sair(onSair) },
            shape = MaterialTheme.shapes.small,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.6f)),
            modifier = Modifier.fillMaxWidth().height(48.dp),
        ) {
            Text("Sair", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
        }

        Spacer(Modifier.height(16.dp))

        TextButton(
            onClick = { mostrarPolitica = true },
            modifier = Modifier.heightIn(min = 48.dp),
        ) {
            Text("Privacidade e termos de uso", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        TextButton(
            onClick = { confirmarExclusao = true },
            enabled = !viewModel.excluindo,
            modifier = Modifier.heightIn(min = 48.dp),
        ) {
            if (viewModel.excluindo) {
                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
            } else {
                Text("Excluir minha conta", color = MaterialTheme.colorScheme.error)
            }
        }

        viewModel.erro?.let {
            Spacer(Modifier.height(8.dp))
            Text(it, color = MaterialTheme.colorScheme.error, fontSize = 13.sp)
        }
    }

    if (mostrarPolitica) {
        PoliticaPrivacidadeDialog(onFechar = { mostrarPolitica = false })
    }

    if (confirmarExclusao) {
        AlertDialog(
            onDismissRequest = { confirmarExclusao = false },
            title = { Text("Excluir conta?", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "Sua conta e todos os seus dados (perfil, fotos, favoritos e avaliações) " +
                        "serão apagados de vez. Essa ação não pode ser desfeita.",
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    confirmarExclusao = false
                    viewModel.excluirConta(onSair)
                }) {
                    Text("Excluir", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmarExclusao = false }) {
                    Text("Cancelar")
                }
            },
        )
    }
}
