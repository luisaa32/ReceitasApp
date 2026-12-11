package com.example.receitas.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.example.receitas.ui.detail.RecipeDetailScreen
import com.example.receitas.ui.favorites.FavoritesScreen
import com.example.receitas.ui.list.RecipeListScreen

/**
 * Navegação do app com Navigation 3.
 *
 * A pilha de navegação (back stack) é uma lista de chaves que nós mesmos controlamos:
 * - navegar = adicionar uma chave no fim da lista;
 * - voltar = remover a última chave.
 * O NavDisplay sempre mostra a tela correspondente à última chave da pilha.
 */
@Composable
fun AppNavigation() {
    // Começa na lista de receitas. rememberNavBackStack salva a pilha (ex.: ao girar a tela).
    val backStack = rememberNavBackStack(RecipeListRoute)

    val goBack: () -> Unit = { backStack.removeLastOrNull() }

    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        entryDecorators = listOf(
            // Guarda o estado salvo (rememberSaveable) de cada tela
            rememberSaveableStateHolderNavEntryDecorator(),
            // Cada tela da pilha tem seu próprio ViewModel, descartado quando ela sai da pilha
            rememberViewModelStoreNavEntryDecorator()
        ),
        entryProvider = entryProvider {
            entry<RecipeListRoute> {
                RecipeListScreen(
                    onRecipeClick = { id -> backStack.add(RecipeDetailRoute(id)) },
                    onFavoritesClick = { backStack.add(FavoritesRoute) }
                )
            }
            entry<RecipeDetailRoute> { route ->
                RecipeDetailScreen(recipeId = route.recipeId, onBack = goBack)
            }
            entry<FavoritesRoute> {
                FavoritesScreen(
                    onRecipeClick = { id -> backStack.add(RecipeDetailRoute(id)) },
                    onBack = goBack
                )
            }
        }
    )
}
