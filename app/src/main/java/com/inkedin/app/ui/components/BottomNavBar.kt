package com.inkedin.app.ui.components

import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector

data class AbaItem(val rota: String, val rotulo: String, val icone: ImageVector)

@Composable
fun BottomNavBar(
    abas: List<AbaItem>,
    rotaAtual: String?,
    onSelecionar: (String) -> Unit,
) {
    val ouro = MaterialTheme.colorScheme.primary
    val cinza = MaterialTheme.colorScheme.onSurfaceVariant

    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
        abas.forEach { aba ->
            NavigationBarItem(
                selected = rotaAtual == aba.rota,
                onClick = { onSelecionar(aba.rota) },
                icon = { Icon(aba.icone, contentDescription = aba.rotulo) },
                label = { Text(aba.rotulo) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = ouro,
                    selectedTextColor = ouro,
                    indicatorColor = ouro.copy(alpha = 0.15f),
                    unselectedIconColor = cinza,
                    unselectedTextColor = cinza,
                ),
            )
        }
    }
}