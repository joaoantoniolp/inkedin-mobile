package com.inkedin.app.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.inkedin.app.model.Avaliacao
import com.inkedin.app.model.PortfolioItem
import com.inkedin.app.model.Tatuador
import com.inkedin.app.network.RetrofitClient
import com.inkedin.app.ui.components.AvaliacaoStars
import com.inkedin.app.ui.components.EstiloChip
import com.inkedin.app.ui.theme.InkSuccess
import com.inkedin.app.viewmodel.PerfilViewModel

@Composable
fun PerfilScreen(
    tatuadorId: Int,
    onVoltar: () -> Unit,
    onPedirLogin: () -> Unit = {},
    viewModel: PerfilViewModel = viewModel(),
) {
    LaunchedEffect(tatuadorId) { viewModel.carregar(tatuadorId) }

    var aba by remember { mutableIntStateOf(0) }
    var fotoAberta by remember { mutableStateOf<PortfolioItem?>(null) }
    var mostrarAvaliar by remember { mutableStateOf(false) }

    val tatuador = viewModel.tatuador
    val ehCliente = viewModel.usuario?.tipo == "cliente"
    // Visitante (sem login) vê o coração e o botão de avaliar, mas é convidado a entrar
    val ehVisitante = viewModel.usuario == null
    var motivoLogin by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding(),
    ) {
        // Barra do topo: voltar + favoritar
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onVoltar) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Voltar",
                    tint = MaterialTheme.colorScheme.onBackground,
                )
            }
            if ((ehCliente || ehVisitante) && tatuador != null) {
                IconButton(
                    onClick = {
                        if (ehVisitante) {
                            motivoLogin = "Entre na sua conta para salvar tatuadores nos favoritos."
                        } else {
                            viewModel.alternarFavorito()
                        }
                    },
                    enabled = !viewModel.processandoFavorito,
                ) {
                    Icon(
                        imageVector = if (viewModel.favoritado) Icons.Filled.Favorite
                        else Icons.Filled.FavoriteBorder,
                        contentDescription =
                            if (viewModel.favoritado) "Remover dos favoritos" else "Favoritar",
                        tint = if (viewModel.favoritado) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        when {
            viewModel.carregando -> Box(Modifier.fillMaxSize(), Alignment.Center) {
                CircularProgressIndicator()
            }

            tatuador == null -> Column(
                modifier = Modifier.fillMaxSize().padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text("😕", fontSize = 40.sp)
                Spacer(Modifier.height(12.dp))
                Text(
                    viewModel.erro ?: "Tatuador não encontrado.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(16.dp))
                Button(onClick = onVoltar) { Text("Voltar") }
            }

            else -> PerfilConteudo(
                tatuador = tatuador,
                aba = aba,
                onAba = { aba = it },
                onFoto = { fotoAberta = it },
                podeAvaliar = ehCliente || ehVisitante,
                jaAvaliou = viewModel.minhaAvaliacao != null,
                onAvaliar = {
                    if (ehVisitante) {
                        motivoLogin = "Entre na sua conta para avaliar este tatuador."
                    } else {
                        viewModel.limparErroAvaliacao()
                        mostrarAvaliar = true
                    }
                },
            )
        }
    }

    fotoAberta?.let { Lightbox(item = it, onFechar = { fotoAberta = null }) }

    if (mostrarAvaliar) {
        AvaliarDialog(
            notaInicial = viewModel.minhaAvaliacao?.nota ?: 0,
            comentarioInicial = viewModel.minhaAvaliacao?.comentario.orEmpty(),
            enviando = viewModel.enviandoAvaliacao,
            erro = viewModel.erroAvaliacao,
            onEnviar = { nota, comentario ->
                viewModel.avaliar(nota, comentario) { mostrarAvaliar = false }
            },
            onFechar = { mostrarAvaliar = false },
        )
    }

    motivoLogin?.let { motivo ->
        AlertDialog(
            onDismissRequest = { motivoLogin = null },
            title = { Text("Entre para continuar") },
            text = { Text(motivo) },
            confirmButton = {
                TextButton(onClick = { motivoLogin = null; onPedirLogin() }) { Text("Entrar") }
            },
            dismissButton = {
                TextButton(onClick = { motivoLogin = null }) { Text("Agora não") }
            },
        )
    }
}

// ---------- Conteúdo principal ----------

@Composable
private fun PerfilConteudo(
    tatuador: Tatuador,
    aba: Int,
    onAba: (Int) -> Unit,
    onFoto: (PortfolioItem) -> Unit,
    podeAvaliar: Boolean,
    jaAvaliou: Boolean,
    onAvaliar: () -> Unit,
) {
    val portfolio = tatuador.portfolio.orEmpty()
    val avaliacoes = tatuador.avaliacoes.orEmpty()

    // Uma grade de 2 colunas para tudo: o cabeçalho ocupa a linha inteira
    // e as fotos do portfólio ocupam uma coluna cada
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            Cabecalho(tatuador, totalAvaliacoes = avaliacoes.size)
        }

        item(span = { GridItemSpan(maxLineSpan) }) {
            TabRow(
                selectedTabIndex = aba,
                containerColor = Color.Transparent,
                contentColor = MaterialTheme.colorScheme.primary,
            ) {
                Tab(
                    selected = aba == 0,
                    onClick = { onAba(0) },
                    text = { Text("Portfólio (${portfolio.size})") },
                    selectedContentColor = MaterialTheme.colorScheme.primary,
                    unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Tab(
                    selected = aba == 1,
                    onClick = { onAba(1) },
                    text = { Text("Avaliações (${avaliacoes.size})") },
                    selectedContentColor = MaterialTheme.colorScheme.primary,
                    unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        if (aba == 0) {
            if (portfolio.isEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Vazio("🎨", "Nenhum trabalho publicado ainda.")
                }
            } else {
                items(portfolio, key = { it.id }) { item ->
                    AsyncImage(
                        model = RetrofitClient.imageUrl(item.imagemUrl),
                        contentDescription = item.titulo ?: "Trabalho",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.surface)
                            .clickable { onFoto(item) },
                    )
                }
            }
        } else {
            if (podeAvaliar) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Button(
                        onClick = onAvaliar,
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                    ) {
                        Text(
                            if (jaAvaliou) "★ Editar minha avaliação" else "★ Avaliar este tatuador",
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
            if (avaliacoes.isEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Vazio("⭐", "Nenhuma avaliação ainda.")
                }
            } else {
                items(avaliacoes, span = { GridItemSpan(maxLineSpan) }) { av ->
                    AvaliacaoCard(av)
                }
            }
        }
    }
}

@Composable
private fun Cabecalho(tatuador: Tatuador, totalAvaliacoes: Int) {
    val context = LocalContext.current
    val nota = tatuador.avaliacaoMedia ?: 0.0
    val estilos = tatuador.estilos.orEmpty()
    val local = listOfNotNull(tatuador.cidade, tatuador.estado)
        .filter { it.isNotBlank() }.joinToString(", ")

    Column(
        modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        // Foto de perfil
        Box(
            modifier = Modifier
                .size(100.dp)
                .clip(CircleShape)
                .border(2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f), CircleShape)
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center,
        ) {
            val url = RetrofitClient.imageUrl(tatuador.fotoPerfil)
            if (url != null) {
                AsyncImage(
                    model = url,
                    contentDescription = "Foto de ${tatuador.nome}",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                Text(
                    tatuador.nome.take(1).uppercase(),
                    fontSize = 40.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }

        Text(
            tatuador.nome,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
        )

        if (!tatuador.estudio.isNullOrBlank()) {
            Text("🏠 ${tatuador.estudio}", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (local.isNotEmpty()) {
            Text("📍 $local", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AvaliacaoStars(nota)
            Text(
                if (nota > 0) "%.1f ($totalAvaliacoes)".format(nota) else "Sem avaliações ainda",
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        Text(
            precoTexto(tatuador.valorMinimo, tatuador.valorMaximo),
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.primary,
        )

        if (estilos.isNotEmpty()) {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()).padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                estilos.forEach { EstiloChip(it) }
            }
        }

        // Botões de contato
        val instagram = tatuador.instagram
        val telefone = tatuador.telefone
        if (!instagram.isNullOrBlank() || !telefone.isNullOrBlank()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (!instagram.isNullOrBlank()) {
                    OutlinedButton(
                        onClick = { abrirUrl(context, "https://instagram.com/${instagram.removePrefix("@")}") },
                        shape = MaterialTheme.shapes.small,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.weight(1f).height(48.dp),
                    ) { Text("📸 Instagram", color = MaterialTheme.colorScheme.onSurface) }
                }
                if (!telefone.isNullOrBlank()) {
                    OutlinedButton(
                        onClick = { abrirUrl(context, linkWhatsApp(telefone, tatuador.nome)) },
                        shape = MaterialTheme.shapes.small,
                        border = BorderStroke(1.dp, InkSuccess.copy(alpha = 0.5f)),
                        modifier = Modifier.weight(1f).height(48.dp),
                    ) { Text("💬 Contato", color = InkSuccess) }
                }
            }
        }

        // Bio
        if (!tatuador.bio.isNullOrBlank()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text("Sobre", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Text(
                    tatuador.bio,
                    fontSize = 14.sp,
                    lineHeight = 21.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun AvaliacaoCard(av: Avaliacao) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(av.clienteNome, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            AvaliacaoStars(av.nota.toDouble())
        }
        if (!av.comentario.isNullOrBlank()) {
            Text(av.comentario, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun Vazio(emoji: String, texto: String) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(emoji, fontSize = 32.sp)
        Text(texto, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

// ---------- Avaliar tatuador ----------

@Composable
private fun AvaliarDialog(
    notaInicial: Int,
    comentarioInicial: String,
    enviando: Boolean,
    erro: String?,
    onEnviar: (Int, String) -> Unit,
    onFechar: () -> Unit,
) {
    var nota by remember { mutableIntStateOf(notaInicial) }
    var comentario by remember { mutableStateOf(comentarioInicial) }

    AlertDialog(
        onDismissRequest = { if (!enviando) onFechar() },
        title = { Text("Avaliar tatuador") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row {
                    (1..5).forEach { n ->
                        Text(
                            "★",
                            fontSize = 36.sp,
                            color = if (n <= nota) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.outline,
                            modifier = Modifier.clickable { nota = n }.padding(4.dp),
                        )
                    }
                }
                OutlinedTextField(
                    value = comentario,
                    onValueChange = { comentario = it.take(300) },
                    label = { Text("Comentário (opcional)") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth(),
                )
                if (erro != null) {
                    Text(erro, color = MaterialTheme.colorScheme.error, fontSize = 13.sp)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onEnviar(nota, comentario) }, enabled = !enviando) {
                if (enviando) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                else Text("Enviar")
            }
        },
        dismissButton = {
            TextButton(onClick = onFechar, enabled = !enviando) { Text("Cancelar") }
        },
    )
}

// ---------- Foto ampliada ----------

@Composable
private fun Lightbox(item: PortfolioItem, onFechar: () -> Unit) {
    Dialog(
        onDismissRequest = onFechar,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surface),
        ) {
            AsyncImage(
                model = RetrofitClient.imageUrl(item.imagemUrl),
                contentDescription = item.titulo ?: "Trabalho",
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxWidth().heightIn(max = 480.dp),
            )
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                if (!item.titulo.isNullOrBlank()) {
                    Text(item.titulo, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
                if (!item.descricao.isNullOrBlank()) {
                    Text(item.descricao, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                if (!item.estilo.isNullOrBlank()) {
                    EstiloChip(item.estilo, compacto = true)
                }
                TextButton(onClick = onFechar, modifier = Modifier.align(Alignment.End)) {
                    Text("Fechar")
                }
            }
        }
    }
}

// ---------- Funções de apoio ----------

private fun precoTexto(min: Double?, max: Double?): String = when {
    min != null && min > 0 && max != null && max > 0 -> "R$ ${min.toInt()} – R$ ${max.toInt()}"
    min != null && min > 0 -> "A partir de R$ ${min.toInt()}"
    else -> "Preço a consultar"
}

private fun abrirUrl(context: Context, url: String) {
    runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
}

private fun linkWhatsApp(telefone: String, nome: String): String {
    val digitos = telefone.filter { it.isDigit() }
    val comPais = if (digitos.startsWith("55")) digitos else "55$digitos"
    val texto = Uri.encode("Olá $nome, vi seu perfil no InkedIn!")
    return "https://wa.me/$comPais?text=$texto"
}