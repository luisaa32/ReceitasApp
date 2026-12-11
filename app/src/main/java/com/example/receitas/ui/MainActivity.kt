package com.example.receitas.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.receitas.navigation.AppNavigation
import com.example.receitas.ui.theme.ReceitasTheme

// Única Activity do app: toda a navegação entre telas é feita pelo Navigation 3 em Compose.
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ReceitasTheme {
                AppNavigation()
            }
        }
    }
}
