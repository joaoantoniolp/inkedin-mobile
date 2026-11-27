package com.inkedin.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.inkedin.app.ui.components.TatuadorCard
import com.inkedin.app.viewmodel.FavoritosViewModel

@Composable
fun FavoritosScreen(
    onTatuadorClick: (Int) -> Unit,
    onDescobrir: () -> Unit,
    viewModel: FavoritosViewModel = viewModel(),
) {
    // Roda toda vez que a tela volta a aparecer, então a lista se atualiza
    // depois de favoritar ou desfavoritar no perfil
    LaunchedEffect(Unit) { viewModel.carregar() }

    val favoritos = viewModel.favoritos
    val total = favoritos.size
    val primeiroNome = viewModel.usuario?.nome?.split(" ")?.firstOrNull()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding(),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    if (primeiroNome != null) "Olá, $primeiroNome 👋" else "Olá 👋",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    "Seus tatuadores favoritos",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Button(onClick = onDescobrir, shape = MaterialTheme.shapes.small) {
                Text("＋ Descobrir", fontWeight = FontWeight.Bold)
            }
        }

        Spacer(Modifier.height(16.dp))

        when {
            // O indicador de carregamento só aparece na primeira vez; nas
            // atualizações a lista antiga continua visível
            viewModel.carregando && favoritos.isEmpty() ->
                Box(Modifier.fillMaxSize(), Alignment.Center) { CircularProgressIndicator() }

            viewModel.erro != null && favoritos.isEmpty() -> Mensagem(
                emoji = "😕",
                texto = viewModel.erro ?: "",
                botao = "Tentar de novo",
                onBotao = { viewModel.carregar() },
            )

            favoritos.isEmpty() -> Mensagem(
                emoji = "🤍",
                texto = "Você ainda não favoritou nenhum tatuador.",
                botao = "Explorar tatuadores",
                onBotao = onDescobrir,
            )

            else -> {
                Text(
                    "$total tatuador${if (total != 1) "es" else ""} salvo${if (total != 1) "s" else ""}",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                )
                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp, top = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(favoritos, key = { it.id }) { tatuador ->
                        Box {
                            TatuadorCard(
                                tatuador = tatuador,
                                onClick = { onTatuadorClick(tatuador.id) },
                            )
                            IconButton(
                                onClick = { viewModel.remover(tatuador.id) },
                                enabled = viewModel.removendo != tatuador.id,
                                modifier = Modifier.align(Alignment.TopEnd),
                            ) {
                                Icon(
                                    Icons.Filled.Favorite,
                                    contentDescription = "Remover dos favoritos",
                                    tint = MaterialTheme.colorScheme.primary,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Mensagem(emoji: String, texto: String, botao: String, onBotao: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(emoji, fontSize = 40.sp)
        Text(texto, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 14.sp)
        OutlinedButton(onClick = onBotao) { Text(botao) }
    }
}