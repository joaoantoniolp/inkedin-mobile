package com.inkedin.app.ui.components

import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Resumo da política de privacidade e dos termos de uso (LGPD).
// O texto completo fica em PRIVACIDADE.md, na raiz do repositório.
private val TEXTO_POLITICA = """
Quais dados coletamos
• Cliente: nome, e-mail e senha.
• Tatuador: nome, e-mail, senha e os dados do perfil profissional que você mesmo preenche (bio, estúdio, cidade, estado, preços, Instagram, WhatsApp, estilos e fotos).
• Avaliações e favoritos que você registra no app.

Para que usamos
• Permitir o login e manter a sua sessão.
• Mostrar o perfil dos tatuadores na busca e permitir o contato pelo Instagram e WhatsApp.
• Exibir avaliações e a média de cada tatuador.

O que fica público
• Do tatuador: nome, perfil profissional, fotos, Instagram e WhatsApp.
• Do cliente: apenas o nome, junto das avaliações que fizer.
• O e-mail nunca aparece no perfil público.

Como protegemos
• A senha é guardada só como hash (bcrypt), nunca em texto puro.
• As áreas privadas exigem login (token JWT), e cada pessoa só altera os próprios dados.

Seus direitos
• Você pode corrigir os seus dados a qualquer momento pelo app.
• Você pode excluir a sua conta na aba Conta. Isso apaga o seu perfil, fotos, favoritos e avaliações.
• Não vendemos nem compartilhamos os seus dados com terceiros.

Termos de uso
• Publique só fotos de trabalhos seus.
• Avaliações devem ser honestas e respeitosas.
• Contas que violarem estes termos podem ser removidas.
""".trimIndent()

@Composable
fun PoliticaPrivacidadeDialog(onFechar: () -> Unit) {
    AlertDialog(
        onDismissRequest = onFechar,
        title = { Text("Privacidade e termos de uso", fontWeight = FontWeight.Bold) },
        text = {
            Text(
                TEXTO_POLITICA,
                fontSize = 13.sp,
                lineHeight = 18.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState()),
            )
        },
        confirmButton = {
            TextButton(onClick = onFechar) {
                Text("Entendi", color = MaterialTheme.colorScheme.primary)
            }
        },
    )
}
