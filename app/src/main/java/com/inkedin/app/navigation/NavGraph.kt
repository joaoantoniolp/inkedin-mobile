package com.inkedin.app.navigation

import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.inkedin.app.model.Usuario
import com.inkedin.app.ui.screens.BuscaScreen
import com.inkedin.app.ui.screens.CadastroScreen
import com.inkedin.app.ui.screens.LoginScreen
import com.inkedin.app.ui.screens.PerfilScreen
import com.inkedin.app.ui.screens.TelaTemporaria

@Composable
fun NavGraph() {
    val navController = rememberNavController()

    // Depois de logar ou cadastrar, vai para o painel certo e
    // remove Login/Cadastro da pilha, para o botão voltar não retornar a eles
    val irParaPainel: (Usuario) -> Unit = { usuario ->
        val destino = if (usuario.tipo == "tatuador") Routes.DASHBOARD_TATUADOR
        else Routes.BUSCA
        navController.navigate(destino) {
            popUpTo(Routes.LOGIN) { inclusive = true }
        }
    }

    NavHost(navController = navController, startDestination = Routes.LOGIN) {

        composable(Routes.LOGIN) { backStackEntry ->
            // Lê o aviso deixado pela tela de cadastro
            val cadastroOk by backStackEntry.savedStateHandle
                .getStateFlow("cadastro_ok", false)
                .collectAsState()

            LoginScreen(
                onLoginSucesso = irParaPainel,
                onIrParaCadastro = { navController.navigate(Routes.CADASTRO) },
                mensagemSucesso = if (cadastroOk) "Conta criada com sucesso! Entre para continuar." else null,
            )
        }

        composable(Routes.CADASTRO) {
            CadastroScreen(
                onCadastroSucesso = {
                    // Deixa um aviso para a tela de login e volta para ela
                    navController.previousBackStackEntry?.savedStateHandle?.set("cadastro_ok", true)
                    navController.popBackStack()
                },
                onVoltarParaLogin = {
                    navController.previousBackStackEntry?.savedStateHandle?.set("cadastro_ok", false)
                    navController.popBackStack()
                },
            )
        }

        // Telas provisórias, que vamos substituir pelas reais
        composable(Routes.DASHBOARD_CLIENTE) { TelaTemporaria("Painel do cliente") }
        composable(Routes.DASHBOARD_TATUADOR) { TelaTemporaria("Painel do tatuador") }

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
    }
}