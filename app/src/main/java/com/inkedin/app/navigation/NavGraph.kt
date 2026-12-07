package com.inkedin.app.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.inkedin.app.model.Usuario
import com.inkedin.app.network.TokenStore
import com.inkedin.app.repository.SessionManager
import com.inkedin.app.ui.components.AbaItem
import com.inkedin.app.ui.components.BottomNavBar
import com.inkedin.app.ui.screens.*
import kotlinx.coroutines.flow.first

private val abasCliente = listOf(
    AbaItem(Routes.BUSCA, "Buscar", Icons.Filled.Search),
    AbaItem(Routes.DASHBOARD_CLIENTE, "Favoritos", Icons.Filled.Favorite),
    AbaItem(Routes.CONTA, "Conta", Icons.Filled.Person),
)

// Quem ainda não entrou na conta pode buscar e ver perfis; a outra aba leva ao login
private val abasVisitante = listOf(
    AbaItem(Routes.INICIO, "Início", Icons.Filled.Home),
    AbaItem(Routes.BUSCA, "Buscar", Icons.Filled.Search),
    AbaItem(Routes.LOGIN, "Entrar", Icons.Filled.Person),
)

private val abasTatuador = listOf(
    AbaItem(Routes.DASHBOARD_TATUADOR, "Painel", Icons.Filled.Edit),
    AbaItem(Routes.BUSCA, "Buscar", Icons.Filled.Search),
    AbaItem(Routes.CONTA, "Conta", Icons.Filled.Person),
)

@Composable
fun NavGraph() {
    val context = LocalContext.current
    val session = remember { SessionManager(context) }

    var sessaoLida by remember { mutableStateOf(false) }
    var usuarioInicial by remember { mutableStateOf<Usuario?>(null) }

    // Lê a sessão salva uma única vez, ao abrir o app
    LaunchedEffect(Unit) {
        usuarioInicial = session.usuario.first()
        sessaoLida = true
    }

    if (sessaoLida) {
        AppNavegacao(session = session, usuarioInicial = usuarioInicial)
    } else {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
            contentAlignment = Alignment.Center,
        ) { CircularProgressIndicator() }
    }
}

@Composable
private fun AppNavegacao(session: SessionManager, usuarioInicial: Usuario?) {
    val navController = rememberNavController()

    // Quem já estava logado começa direto no painel certo;
    // quem não está logado começa na tela de início, como visitante
    val inicio = when (usuarioInicial?.tipo) {
        "tatuador" -> Routes.DASHBOARD_TATUADOR
        "cliente" -> Routes.BUSCA
        else -> Routes.INICIO
    }

    val usuario by session.usuario.collectAsState(initial = usuarioInicial)
    val ehTatuador = usuario?.tipo == "tatuador"
    val abas = when {
        usuario == null -> abasVisitante
        ehTatuador -> abasTatuador
        else -> abasCliente
    }
    val raiz = when {
        usuario == null -> Routes.INICIO
        ehTatuador -> Routes.DASHBOARD_TATUADOR
        else -> Routes.BUSCA
    }

    val rotaAtual = navController.currentBackStackEntryAsState().value?.destination?.route
    val mostrarBarra = abas.any { it.rota == rotaAtual }

    // Token expirado ou inválido (a API respondeu 401): limpa a sessão e volta para o login
    val sessaoExpirada by TokenStore.sessaoExpirada.collectAsState()
    LaunchedEffect(sessaoExpirada) {
        if (sessaoExpirada) {
            session.limpar()
            navController.navigate(Routes.LOGIN) {
                popUpTo(navController.graph.id) { inclusive = true }
            }
        }
    }

    val irParaPainel: (Usuario) -> Unit = { u ->
        val destino = if (u.tipo == "tatuador") Routes.DASHBOARD_TATUADOR else Routes.BUSCA
        // Limpa a pilha inteira: o visitante pode ter chegado ao login vindo da busca
        navController.navigate(destino) {
            popUpTo(navController.graph.id) { inclusive = true }
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (mostrarBarra) {
                BottomNavBar(
                    abas = abas,
                    rotaAtual = rotaAtual,
                    onSelecionar = { rota ->
                        navController.navigate(rota) {
                            popUpTo(raiz) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                )
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = inicio,
            modifier = Modifier.padding(bottom = innerPadding.calculateBottomPadding()),
        ) {

            composable(Routes.INICIO) {
                InicioScreen(
                    onExplorar = {
                        navController.navigate(Routes.BUSCA) {
                            popUpTo(Routes.INICIO) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    // Passa pelo login antes do cadastro: ao terminar, o cadastro
                    // volta para o login com a mensagem "Conta criada com sucesso"
                    onCriarConta = {
                        navController.navigate(Routes.LOGIN)
                        navController.navigate(Routes.CADASTRO)
                    },
                    onEntrar = { navController.navigate(Routes.LOGIN) },
                )
            }

            composable(Routes.LOGIN) { backStackEntry ->
                val cadastroOk by backStackEntry.savedStateHandle
                    .getStateFlow("cadastro_ok", false)
                    .collectAsState()

                LoginScreen(
                    onLoginSucesso = irParaPainel,
                    onIrParaCadastro = { navController.navigate(Routes.CADASTRO) },
                    onExplorarSemLogin = {
                        navController.navigate(Routes.INICIO) {
                            popUpTo(navController.graph.id) { inclusive = true }
                        }
                    },
                    mensagemSucesso =
                        if (cadastroOk) "Conta criada com sucesso! Entre para continuar." else null,
                    mensagemAviso =
                        if (sessaoExpirada) "Sua sessão expirou. Entre novamente." else null,
                )
            }

            composable(Routes.CADASTRO) {
                CadastroScreen(
                    onCadastroSucesso = {
                        navController.previousBackStackEntry?.savedStateHandle?.set("cadastro_ok", true)
                        navController.popBackStack()
                    },
                    onVoltarParaLogin = {
                        navController.previousBackStackEntry?.savedStateHandle?.set("cadastro_ok", false)
                        navController.popBackStack()
                    },
                )
            }

            composable(Routes.BUSCA) {
                BuscaScreen(
                    onTatuadorClick = { id -> navController.navigate("${Routes.PERFIL}/$id") },
                )
            }

            composable(
                route = "${Routes.PERFIL}/{id}",
                arguments = listOf(navArgument("id") { type = NavType.IntType }),
            ) { entry ->
                val id = entry.arguments?.getInt("id") ?: return@composable
                PerfilScreen(
                    tatuadorId = id,
                    onVoltar = { navController.popBackStack() },
                    onPedirLogin = { navController.navigate(Routes.LOGIN) },
                )
            }

            composable(Routes.DASHBOARD_CLIENTE) {
                FavoritosScreen(
                    onTatuadorClick = { id -> navController.navigate("${Routes.PERFIL}/$id") },
                    onDescobrir = {
                        navController.navigate(Routes.BUSCA) {
                            popUpTo(Routes.BUSCA) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                )
            }

            composable(Routes.DASHBOARD_TATUADOR) {
                PainelTatuadorScreen(
                    onVerPerfil = { id -> navController.navigate("${Routes.PERFIL}/$id") },
                )
            }

            composable(Routes.CONTA) {
                ContaScreen(
                    onSair = {
                        navController.navigate(Routes.LOGIN) {
                            popUpTo(navController.graph.id) { inclusive = true }
                        }
                    },
                )
            }
        }
    }
}