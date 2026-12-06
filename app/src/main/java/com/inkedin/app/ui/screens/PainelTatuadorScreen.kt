package com.inkedin.app.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.inkedin.app.model.ESTILOS
import com.inkedin.app.network.RetrofitClient
import com.inkedin.app.ui.components.EstiloChip
import com.inkedin.app.viewmodel.PainelTatuadorViewModel

@Composable
fun PainelTatuadorScreen(
    onVerPerfil: (Int) -> Unit,
    viewModel: PainelTatuadorViewModel = viewModel(),
) {
    var aba by remember { mutableIntStateOf(0) }
    val snackbar = remember { SnackbarHostState() }

    // Mostra o aviso (sucesso ou erro) e depois o limpa
    LaunchedEffect(viewModel.aviso) {
        viewModel.aviso?.let {
            snackbar.showSnackbar((if (it.erro) "✕ " else "✓ ") + it.texto)
            viewModel.limparAviso()
        }
    }

    // Seletor de fotos do Android: não precisa de permissão
    val seletorFotoPerfil = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri -> if (uri != null) viewModel.enviarFotoPerfil(uri) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        Column(Modifier.fillMaxSize().statusBarsPadding()) {
            when {
                viewModel.carregando ->
                    Box(Modifier.fillMaxSize(), Alignment.Center) { CircularProgressIndicator() }

                viewModel.erroCarga != null -> Column(
                    modifier = Modifier.fillMaxSize().padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Text("😕", fontSize = 40.sp)
                    Spacer(Modifier.height(12.dp))
                    Text(viewModel.erroCarga ?: "", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(16.dp))
                    OutlinedButton(onClick = { viewModel.carregar() }) { Text("Tentar de novo") }
                }

                else -> {
                    CabecalhoPainel(
                        viewModel = viewModel,
                        onTrocarFoto = {
                            seletorFotoPerfil.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        onVerPerfil = onVerPerfil,
                    )

                    TabRow(
                        selectedTabIndex = aba,
                        containerColor = Color.Transparent,
                        contentColor = MaterialTheme.colorScheme.primary,
                    ) {
                        Tab(
                            selected = aba == 0,
                            onClick = { aba = 0 },
                            text = { Text("Meu perfil") },
                            selectedContentColor = MaterialTheme.colorScheme.primary,
                            unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Tab(
                            selected = aba == 1,
                            onClick = { aba = 1 },
                            text = { Text("Portfólio (${viewModel.portfolio.size})") },
                            selectedContentColor = MaterialTheme.colorScheme.primary,
                            unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }

                    if (aba == 0) AbaPerfil(viewModel) else AbaPortfolio(viewModel)
                }
            }
        }

        SnackbarHost(
            hostState = snackbar,
            modifier = Modifier.align(Alignment.BottomCenter).padding(16.dp),
        ) { data ->
            Snackbar(
                snackbarData = data,
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                contentColor = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

// ---------- Cabeçalho ----------

@Composable
private fun CabecalhoPainel(
    viewModel: PainelTatuadorViewModel,
    onTrocarFoto: () -> Unit,
    onVerPerfil: (Int) -> Unit,
) {
    val perfil = viewModel.perfil
    val nome = viewModel.usuario?.nome.orEmpty()
    val primeiroNome = nome.split(" ").firstOrNull().orEmpty()

    Row(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .border(2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f), CircleShape)
                .clickable(enabled = !viewModel.enviandoFoto, onClick = onTrocarFoto),
            contentAlignment = Alignment.Center,
        ) {
            val url = RetrofitClient.imageUrl(perfil?.fotoPerfil)
            when {
                viewModel.enviandoFoto ->
                    CircularProgressIndicator(Modifier.size(24.dp), strokeWidth = 2.dp)
                url != null -> AsyncImage(
                    model = url,
                    contentDescription = "Foto de perfil",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                else -> Text(
                    nome.take(1).uppercase(),
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }

        Column(modifier = Modifier.weight(1f)) {
            Text("Olá, $primeiroNome 👋", fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Text(
                "Toque na foto para alterá-la",
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (perfil != null) {
                TextButton(
                    onClick = { onVerPerfil(perfil.id) },
                    contentPadding = PaddingValues(0.dp),
                ) {
                    Text("Ver meu perfil público →", color = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}

// ---------- Aba: Meu perfil ----------

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AbaPerfil(viewModel: PainelTatuadorViewModel) {
    val f = viewModel.form

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        if (viewModel.perfil == null) {
            Text(
                "Complete e salve seu perfil para aparecer na busca e poder enviar fotos.",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.primary,
            )
        }

        Secao("Informações profissionais") {
            Campo(
                valor = f.bio,
                rotulo = "Bio / apresentação",
                minLinhas = 3,
                teclado = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                onChange = { novo -> viewModel.editar { it.copy(bio = novo) } },
            )
            Campo(
                valor = f.estudio,
                rotulo = "Nome do estúdio",
                teclado = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                onChange = { novo -> viewModel.editar { it.copy(estudio = novo) } },
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Campo(
                    valor = f.cidade,
                    rotulo = "Cidade",
                    modifier = Modifier.weight(2f),
                    teclado = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                    onChange = { novo -> viewModel.editar { it.copy(cidade = novo) } },
                )
                Campo(
                    valor = f.estado,
                    rotulo = "UF",
                    modifier = Modifier.weight(1f),
                    onChange = { novo ->
                        viewModel.editar {
                            it.copy(estado = novo.uppercase().filter { c -> c.isLetter() }.take(2))
                        }
                    },
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Campo(
                    valor = f.valorMinimo,
                    rotulo = "Valor mín. (R$)",
                    modifier = Modifier.weight(1f),
                    teclado = KeyboardOptions(keyboardType = KeyboardType.Number),
                    onChange = { novo ->
                        viewModel.editar { it.copy(valorMinimo = novo.filter { c -> c.isDigit() }.take(6)) }
                    },
                )
                Campo(
                    valor = f.valorMaximo,
                    rotulo = "Valor máx. (R$)",
                    modifier = Modifier.weight(1f),
                    teclado = KeyboardOptions(keyboardType = KeyboardType.Number),
                    onChange = { novo ->
                        viewModel.editar { it.copy(valorMaximo = novo.filter { c -> c.isDigit() }.take(6)) }
                    },
                )
            }
            Campo(
                valor = f.instagram,
                rotulo = "Instagram (@usuario)",
                onChange = { novo -> viewModel.editar { it.copy(instagram = novo.trim()) } },
            )
            Campo(
                valor = f.telefone,
                rotulo = "WhatsApp com DDD (só números)",
                teclado = KeyboardOptions(keyboardType = KeyboardType.Phone),
                onChange = { novo ->
                    viewModel.editar { it.copy(telefone = novo.filter { c -> c.isDigit() }.take(13)) }
                },
            )
            Text(
                "O WhatsApp aparece no seu perfil público. Deixe em branco para não divulgar.",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        Secao("Estilos que você trabalha") {
            Text(
                "Selecione todos os estilos que você domina",
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ESTILOS.forEach { estilo ->
                    EstiloChip(
                        texto = estilo,
                        selecionado = estilo in f.estilos,
                        onClick = {
                            viewModel.editar {
                                it.copy(
                                    estilos = if (estilo in it.estilos) it.estilos - estilo
                                    else it.estilos + estilo
                                )
                            }
                        },
                    )
                }
            }
        }

        Button(
            onClick = { viewModel.salvar() },
            enabled = !viewModel.salvando,
            shape = MaterialTheme.shapes.small,
            modifier = Modifier.fillMaxWidth().height(48.dp),
        ) {
            if (viewModel.salvando) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.onPrimary,
                )
            } else {
                Text("Salvar perfil", fontWeight = FontWeight.Bold)
            }
        }
    }
}

// ---------- Aba: Portfólio ----------

@Composable
private fun AbaPortfolio(viewModel: PainelTatuadorViewModel) {
    var excluirId by remember { mutableStateOf<Int?>(null) }
    val portfolio = viewModel.portfolio

    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) { CartaoUpload(viewModel) }

        if (portfolio.isEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text("🎨", fontSize = 32.sp)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Seu portfólio está vazio. Adicione seu primeiro trabalho!",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        } else {
            items(portfolio, key = { it.id }) { item ->
                Box(
                    modifier = Modifier
                        .aspectRatio(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.surface),
                ) {
                    AsyncImage(
                        model = RetrofitClient.imageUrl(item.imagemUrl),
                        contentDescription = item.titulo ?: "Trabalho",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                    IconButton(
                        onClick = { excluirId = item.id },
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(4.dp)
                            .size(32.dp)
                            .background(Color.Black.copy(alpha = 0.55f), CircleShape),
                    ) {
                        Icon(Icons.Filled.Delete, contentDescription = "Excluir foto", tint = Color.White)
                    }
                }
            }
        }
    }

    excluirId?.let { id ->
        AlertDialog(
            onDismissRequest = { excluirId = null },
            title = { Text("Excluir foto?") },
            text = { Text("Essa foto será removida do seu portfólio.") },
            confirmButton = {
                TextButton(onClick = { viewModel.excluirPortfolio(id); excluirId = null }) {
                    Text("Excluir", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = { TextButton(onClick = { excluirId = null }) { Text("Cancelar") } },
        )
    }
}

@Composable
private fun CartaoUpload(viewModel: PainelTatuadorViewModel) {
    var uri by remember { mutableStateOf<Uri?>(null) }
    var titulo by remember { mutableStateOf("") }
    var descricao by remember { mutableStateOf("") }
    var estilo by remember { mutableStateOf("") }

    val seletor = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { escolhida -> if (escolhida != null) uri = escolhida }

    Secao("Adicionar foto ao portfólio") {
        if (viewModel.perfil == null) {
            Text(
                "Salve seu perfil na aba \"Meu perfil\" antes de enviar fotos.",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            return@Secao
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(10.dp))
                .clickable {
                    seletor.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
            contentAlignment = Alignment.Center,
        ) {
            val escolhida = uri
            if (escolhida != null) {
                AsyncImage(
                    model = escolhida,
                    contentDescription = "Foto escolhida",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("📷", fontSize = 28.sp)
                    Text("Toque para escolher uma foto", fontSize = 14.sp)
                    Text(
                        "JPG, PNG ou WEBP, máx. 5 MB",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        Campo(valor = titulo, rotulo = "Título (opcional)", onChange = { titulo = it })

        Text(
            "Estilo",
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            ESTILOS.forEach { e ->
                EstiloChip(
                    texto = e,
                    selecionado = estilo == e,
                    onClick = { estilo = if (estilo == e) "" else e },
                )
            }
        }

        Campo(
            valor = descricao,
            rotulo = "Descrição (opcional)",
            minLinhas = 2,
            onChange = { descricao = it },
        )

        Button(
            onClick = {
                uri?.let { escolhida ->
                    viewModel.enviarPortfolio(escolhida, titulo.trim(), descricao.trim(), estilo) {
                        uri = null; titulo = ""; descricao = ""; estilo = ""
                    }
                }
            },
            enabled = uri != null && !viewModel.enviandoPortfolio,
            shape = MaterialTheme.shapes.small,
            modifier = Modifier.fillMaxWidth().height(48.dp),
        ) {
            if (viewModel.enviandoPortfolio) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.onPrimary,
                )
            } else {
                Text("+ Adicionar ao portfólio", fontWeight = FontWeight.Bold)
            }
        }
    }
}

// ---------- Componentes de apoio ----------

@Composable
private fun Secao(titulo: String, conteudo: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(titulo, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        conteudo()
    }
}

@Composable
private fun Campo(
    valor: String,
    rotulo: String,
    onChange: (String) -> Unit,
    modifier: Modifier = Modifier.fillMaxWidth(),
    teclado: KeyboardOptions = KeyboardOptions.Default,
    minLinhas: Int = 1,
) {
    OutlinedTextField(
        value = valor,
        onValueChange = onChange,
        label = { Text(rotulo) },
        singleLine = minLinhas == 1,
        minLines = minLinhas,
        keyboardOptions = teclado,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = MaterialTheme.colorScheme.outline,
            focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
        ),
        modifier = modifier,
    )
}