package com.inkedin.app.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.inkedin.app.ui.components.PoliticaPrivacidadeDialog
import com.inkedin.app.viewmodel.AuthViewModel

@Composable
fun CadastroScreen(
    onCadastroSucesso: () -> Unit,
    onVoltarParaLogin: () -> Unit,
    viewModel: AuthViewModel = viewModel(),
) {
    var nome by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var senha by remember { mutableStateOf("") }
    var senhaVisivel by remember { mutableStateOf(false) }
    var tipo by remember { mutableStateOf("cliente") }
    var mostrarPolitica by remember { mutableStateOf(false) }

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
            "Criar conta",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Text(
            "Junte-se à plataforma de tatuagem",
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Spacer(Modifier.height(20.dp))

        // Seletor cliente / tatuador
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TipoBotao("🙋 Sou cliente", tipo == "cliente", { tipo = "cliente" }, Modifier.weight(1f))
            TipoBotao("🎨 Sou tatuador", tipo == "tatuador", { tipo = "tatuador" }, Modifier.weight(1f))
        }

        Spacer(Modifier.height(16.dp))

        OutlinedTextField(
            value = nome,
            onValueChange = { nome = it; viewModel.limparErro() },
            label = { Text("Nome completo") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
            colors = campoCores,
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(Modifier.height(16.dp))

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
            label = { Text("Senha (mínimo 6 caracteres)") },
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

        viewModel.erro?.let {
            Spacer(Modifier.height(12.dp))
            Text(it, color = MaterialTheme.colorScheme.error, fontSize = 13.sp)
        }

        Spacer(Modifier.height(24.dp))

        Button(
            onClick = { viewModel.cadastrar(nome, email, senha, tipo, onCadastroSucesso) },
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
                Text("Criar conta", fontWeight = FontWeight.Bold)
            }
        }

        // LGPD: o usuário precisa poder ler como os dados são usados antes de criar a conta
        TextButton(
            onClick = { mostrarPolitica = true },
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
        ) {
            Text(
                "Ao criar a conta você concorda com a Política de privacidade e os Termos de uso",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        if (mostrarPolitica) {
            PoliticaPrivacidadeDialog(onFechar = { mostrarPolitica = false })
        }

        Spacer(Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                "Já tem uma conta?",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            TextButton(onClick = onVoltarParaLogin) {
                Text("Entrar", color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}

@Composable
private fun TipoBotao(
    texto: String,
    selecionado: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val corDestaque = MaterialTheme.colorScheme.primary
    OutlinedButton(
        onClick = onClick,
        shape = MaterialTheme.shapes.small,
        border = BorderStroke(
            1.dp,
            if (selecionado) corDestaque else MaterialTheme.colorScheme.outline,
        ),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = if (selecionado) corDestaque.copy(alpha = 0.12f) else Color.Transparent,
            contentColor = if (selecionado) corDestaque else MaterialTheme.colorScheme.onSurfaceVariant,
        ),
        modifier = modifier.height(48.dp),
    ) {
        Text(texto, fontWeight = if (selecionado) FontWeight.Bold else FontWeight.Normal)
    }
}