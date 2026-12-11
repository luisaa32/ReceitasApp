package com.example.receitas.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

// Destinos do Navigation 3. Cada tela é uma "chave" (NavKey) que fica na pilha de navegação.
// São @Serializable para que a pilha sobreviva à rotação de tela e à morte do processo.

@Serializable
data object RecipeListRoute : NavKey

@Serializable
data object FavoritesRoute : NavKey

@Serializable
data class RecipeDetailRoute(val recipeId: Int) : NavKey
