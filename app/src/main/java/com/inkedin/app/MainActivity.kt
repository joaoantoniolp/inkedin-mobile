package com.inkedin.app

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.inkedin.app.network.RetrofitClient
import com.inkedin.app.ui.screens.LoginScreen
import com.inkedin.app.ui.theme.InkedInTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            InkedInTheme {
                LoginScreen(
                    onLoginSucesso = { usuario ->
                        Log.d("InkedIn", "Logou: ${usuario.nome} (${usuario.tipo})")
                    },
                    onIrParaCadastro = { Log.d("InkedIn", "Ir para cadastro") },
                )
            }
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    InkedInTheme {
        Greeting("Android")
    }
}