package com.inkedin.app.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.inkedin.app.model.ESTILOS
import com.inkedin.app.ui.components.EstiloChip
import com.inkedin.app.ui.components.TatuadorCard
import com.inkedin.app.viewmodel.BuscaViewModel
import com.inkedin.app.viewmodel.Filtros
import kotlin.math.roundToInt

@Composable
fun BuscaScreen(
    onTatuadorClick: (Int) -> Unit,
    viewModel: BuscaViewModel = viewModel(),
) {
    var mostrarFiltros by remember { mutableStateOf(false) }
    var textoBusca by remember { mutableStateOf(viewModel.filtros.nome) }
    val filtros = viewModel.filtros
    val total = viewModel.tatuadores.size

    val campoCores = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = MaterialTheme.colorScheme.primary,
        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
        focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding(),
    ) {
        // Topo: logo + botão de filtros
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 8.dp, top = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = buildAnnotatedString {
                    withStyle(SpanStyle(color = MaterialTheme.colorScheme.onBackground)) { append("Inked") }
                    withStyle(SpanStyle(color = MaterialTheme.colorScheme.primary)) { append("In") }
                },
                fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold,
            )
            IconButton(onClick = { mostrarFiltros = true }) {
                Icon(Icons.Filled.Tune, contentDescription = "Filtros", tint = MaterialTheme.colorScheme.primary)
            }
        }

        Spacer(Modifier.height(8.dp))

        // Busca por nome
        OutlinedTextField(
            value = textoBusca,
            onValueChange = { textoBusca = it },
            placeholder = { Text("Buscar tatuador pelo nome") },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Words,
                imeAction = ImeAction.Search,
            ),
            keyboardActions = KeyboardActions(
                onSearch = { viewModel.aplicar(filtros.copy(nome = textoBusca.trim())) }
            ),
            colors = campoCores,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        )

        Spacer(Modifier.height(12.dp))

        // Chips de estilo (rolagem horizontal)
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(ESTILOS) { estilo ->
                EstiloChip(
                    texto = estilo,
                    selecionado = filtros.estilo == estilo,
                    onClick = { viewModel.alternarEstilo(estilo) },
                )
            }
        }

        Text(
            text = when {
                viewModel.carregando -> "Buscando..."
                else -> "$total tatuador${if (total != 1) "es" else ""} encontrado${if (total != 1) "s" else ""}"
            },
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
        )

        // Conteúdo: o que aparece depende do estado
        when {
            viewModel.carregando -> SkeletonList()

            viewModel.erro != null -> EstadoVazio(
                emoji = "😕",
                texto = viewModel.erro ?: "",
                botao = "Tentar de novo",
                onBotao = { viewModel.buscar() },
            )

            viewModel.tatuadores.isEmpty() -> EstadoVazio(
                emoji = "🔍",
                texto = "Nenhum tatuador encontrado com esses filtros.",
                botao = "Limpar filtros",
                onBotao = { textoBusca = ""; viewModel.limpar() },
            )

            else -> LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(viewModel.tatuadores, key = { it.id }) { tatuador ->
                    TatuadorCard(tatuador = tatuador, onClick = { onTatuadorClick(tatuador.id) })
                }
            }
        }
    }

    if (mostrarFiltros) {
        FiltrosSheet(
            atuais = filtros,
            onDismiss = { mostrarFiltros = false },
            onAplicar = { mostrarFiltros = false; viewModel.aplicar(it) },
            onLimpar = { mostrarFiltros = false; textoBusca = ""; viewModel.limpar() },
        )
    }
}

// ---------- Painel de filtros (bottom sheet) ----------

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FiltrosSheet(
    atuais: Filtros,
    onDismiss: () -> Unit,
    onAplicar: (Filtros) -> Unit,
    onLimpar: () -> Unit,
) {
    var cidade by remember { mutableStateOf(atuais.cidade) }
    var estado by remember { mutableStateOf(atuais.estado) }
    var preco by remember { mutableFloatStateOf((atuais.precoMax ?: 2000).toFloat()) }
    var avaliacao by remember { mutableStateOf(atuais.avaliacaoMin) }

    val campoCores = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = MaterialTheme.colorScheme.primary,
        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
        focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Filtros", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                TextButton(onClick = onLimpar) { Text("Limpar") }
            }

            OutlinedTextField(
                value = cidade,
                onValueChange = { cidade = it },
                label = { Text("Cidade") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                colors = campoCores,
                modifier = Modifier.fillMaxWidth(),
            )

            OutlinedTextField(
                value = estado,
                onValueChange = { estado = it.uppercase().take(2) },
                label = { Text("Estado (UF)") },
                singleLine = true,
                colors = campoCores,
                modifier = Modifier.fillMaxWidth(),
            )

            Column {
                Text(
                    if (preco >= 2000f) "Preço máximo: qualquer" else "Preço máximo: R$ ${preco.roundToInt()}",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Slider(
                    value = preco,
                    onValueChange = { preco = it },
                    valueRange = 0f..2000f,
                    steps = 39, // passos de R$ 50
                )
            }

            Column {
                Text(
                    "Avaliação mínima",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row {
                    (1..5).forEach { n ->
                        Text(
                            "★",
                            fontSize = 32.sp,
                            color = if ((avaliacao ?: 0) >= n) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.outline,
                            modifier = Modifier
                                .clickable { avaliacao = if (avaliacao == n) null else n }
                                .padding(4.dp),
                        )
                    }
                }
            }

            Button(
                onClick = {
                    onAplicar(
                        atuais.copy(
                            cidade = cidade.trim(),
                            estado = estado.trim(),
                            precoMax = if (preco >= 2000f) null else preco.roundToInt(),
                            avaliacaoMin = avaliacao,
                        )
                    )
                },
                shape = MaterialTheme.shapes.small,
                modifier = Modifier.fillMaxWidth().height(48.dp),
            ) {
                Text("Aplicar filtros", fontWeight = FontWeight.Bold)
            }
        }
    }
}

// ---------- Estados de tela ----------

@Composable
private fun SkeletonList() {
    val transicao = rememberInfiniteTransition(label = "skeleton")
    val alfa by transicao.animateFloat(
        initialValue = 1f,
        targetValue = 0.4f,
        animationSpec = infiniteRepeatable(tween(700), RepeatMode.Reverse),
        label = "alfa",
    )
    Column(
        modifier = Modifier.padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        repeat(5) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
                    .alpha(alfa)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surface),
            )
        }
    }
}

@Composable
private fun EstadoVazio(emoji: String, texto: String, botao: String, onBotao: () -> Unit) {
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