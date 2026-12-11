package com.example.receitas

import android.app.Application
import com.example.receitas.data.RecipeRepository

// Classe Application: criada uma única vez quando o app abre.
// Guarda o repositório para que todos os ViewModels usem a mesma instância
// (injeção de dependência manual, sem bibliotecas extras).
class ReceitasApplication : Application() {
    val repository: RecipeRepository by lazy { RecipeRepository(this) }
}
