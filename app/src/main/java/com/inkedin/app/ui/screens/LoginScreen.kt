package com.inkedin.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.inkedin.app.model.Usuario
import com.inkedin.app.ui.theme.InkSuccess
import com.inkedin.app.viewmodel.AuthViewModel

@Composable
fun LoginScreen(
    onLoginSucesso: (Usuario) -> Unit,
    onIrParaCadastro: () -> Unit,
    onExplorarSemLogin: () -> Unit = {},
    onEsqueciSenha: () -> Unit = {},
    mensagemSucesso: String? = null,
    mensagemAviso: String? = null,
    viewModel: AuthViewModel = viewModel(),
) {
    var email by remember { mutableStateOf("") }
    var senha by remember { mutableStateOf("") }
    var senhaVisivel by remember { mutableStateOf(false) }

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
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
    ) {
        // Logo: "Inked" branco + "In" dourado
        Text(
            text = buildAnnotatedString {
                withStyle(SpanStyle(color = MaterialTheme.colorScheme.onBackground)) { append("Inked") }
                withStyle(SpanStyle(color = MaterialTheme.colorScheme.primary)) { append("In") }
            },
            fontSize = 28.sp,
            fontWeight = FontWeight.ExtraBold,
        )

        Spacer(Modifier.height(24.dp))

        Text(
            "Bem-vindo de volta",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Text(
            "Entre na sua conta para continuar",
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Spacer(Modifier.height(24.dp))

        OutlinedTextField(
            value = email,
            onValueChange = { email = it; viewModel.limparErro() },
            label = { Text("E-mail") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            colors = campoCores,
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(Modifier.height(16.dp))

        OutlinedTextField(
            value = senha,
            onValueChange = { senha = it; viewModel.limparErro() },
            label = { Text("Senha") },
            singleLine = true,
            visualTransformation =
                if (senhaVisivel) VisualTransformation.None else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            trailingIcon = {
                IconButton(onClick = { senhaVisivel = !senhaVisivel }) {
                    Icon(
                        imageVector = if (senhaVisivel) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                        contentDescription = if (senhaVisivel) "Ocultar senha" else "Mostrar senha",
                    )
                }
            },
            colors = campoCores,
            modifier = Modifier.fillMaxWidth(),
        )

        TextButton(
            onClick = onEsqueciSenha,
            modifier = Modifier.align(Alignment.End),
        ) {
            Text("Esqueci minha senha", color = MaterialTheme.colorScheme.primary, fontSize = 14.sp)
        }

        if (viewModel.erro == null) {
            mensagemSucesso?.let {
                Spacer(Modifier.height(12.dp))
                Text(it, color = InkSuccess, fontSize = 13.sp)
            }
            mensagemAviso?.let {
                Spacer(Modifier.height(12.dp))
                Text(it, color = MaterialTheme.colorScheme.error, fontSize = 13.sp)
            }
        }

        viewModel.erro?.let {
            Spacer(Modifier.height(12.dp))
            Text(it, color = MaterialTheme.colorScheme.error, fontSize = 13.sp)
        }

        Spacer(Modifier.height(24.dp))

        Button(
            onClick = { viewModel.login(email, senha, onLoginSucesso) },
            enabled = !viewModel.carregando,
            shape = MaterialTheme.shapes.small,
            modifier = Modifier.fillMaxWidth().height(48.dp),
        ) {
            if (viewModel.carregando) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.onPrimary,
                )
            } else {
                Text("Entrar", fontWeight = FontWeight.Bold)
            }
        }

        Spacer(Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                "Não tem uma conta?",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            TextButton(onClick = onIrParaCadastro) {
                Text("Cadastre-se grátis", color = MaterialTheme.colorScheme.primary)
            }
        }

        // Login não é obrigatório: dá para buscar tatuadores e ver perfis sem conta
        TextButton(
            onClick = onExplorarSemLogin,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Explorar sem entrar", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}