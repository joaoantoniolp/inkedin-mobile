package com.inkedin.app.navigation

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.inkedin.app.model.Usuario
import com.inkedin.app.ui.components.AbaItem
import com.inkedin.app.ui.components.BottomNavBar
import com.inkedin.app.ui.screens.*

private val abasCliente = listOf(
    AbaItem(Routes.BUSCA, "Buscar", Icons.Filled.Search),
    AbaItem(Routes.DASHBOARD_CLIENTE, "Favoritos", Icons.Filled.Favorite),
    AbaItem(Routes.CONTA, "Conta", Icons.Filled.Person),
)

@Composable
fun NavGraph() {
    val navController = rememberNavController()

    // A barra inferior só aparece nas telas que são abas
    val rotaAtual = navController.currentBackStackEntryAsState().value?.destination?.route
    val mostrarBarra = abasCliente.any { it.rota == rotaAtual }

    // Depois de logar, vai para o painel certo e remove o Login da pilha,
    // para o botão voltar não retornar a ele
    val irParaPainel: (Usuario) -> Unit = { usuario ->
        val destino = if (usuario.tipo == "tatuador") Routes.DASHBOARD_TATUADOR
        else Routes.BUSCA
        navController.navigate(destino) {
            popUpTo(Routes.LOGIN) { inclusive = true }
        }
    }

    Scaffold(
        // As telas já cuidam da barra de status; aqui só reservamos a barra inferior
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (mostrarBarra) {
                BottomNavBar(
                    abas = abasCliente,
                    rotaAtual = rotaAtual,
                    onSelecionar = { rota ->
                        navController.navigate(rota) {
                            popUpTo(Routes.BUSCA) { saveState = true }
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
            startDestination = Routes.LOGIN,
            modifier = Modifier.padding(bottom = innerPadding.calculateBottomPadding()),
        ) {

            composable(Routes.LOGIN) { backStackEntry ->
                // Lê o aviso deixado pela tela de cadastro
                val cadastroOk by backStackEntry.savedStateHandle
                    .getStateFlow("cadastro_ok", false)
                    .collectAsState()

                LoginScreen(
                    onLoginSucesso = irParaPainel,
                    onIrParaCadastro = { navController.navigate(Routes.CADASTRO) },
                    mensagemSucesso =
                        if (cadastroOk) "Conta criada com sucesso! Entre para continuar." else null,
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

            composable(Routes.CONTA) {
                ContaScreen(
                    onSair = {
                        // Limpa toda a pilha e volta ao login
                        navController.navigate(Routes.LOGIN) {
                            popUpTo(navController.graph.id) { inclusive = true }
                        }
                    },
                )
            }

            // Provisória, até criarmos o painel do tatuador
            composable(Routes.DASHBOARD_TATUADOR) { TelaTemporaria("Painel do tatuador") }
        }
    }
}