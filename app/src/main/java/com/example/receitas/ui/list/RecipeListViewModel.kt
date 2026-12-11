package com.example.receitas.ui.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.receitas.R
import com.example.receitas.ReceitasApplication
import com.example.receitas.data.RecipeRepository
import com.example.receitas.model.Recipe
import com.example.receitas.ui.UiState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Item exibido na lista: a receita e se ela é favorita. */
data class RecipeListItem(val recipe: Recipe, val isFavorite: Boolean)

/**
 * ViewModel da tela de lista. Carrega as receitas de forma assíncrona,
 * aplica o filtro de busca e trata o clique em "favoritar".
 */
class RecipeListViewModel(private val repository: RecipeRepository) : ViewModel() {

    // Resultado bruto do carregamento (Loading, Error ou Success com todas as receitas)
    private val loadState = MutableStateFlow<UiState<List<Recipe>>>(UiState.Loading)

    // Texto digitado no campo de busca
    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    // Estado final da tela: combina carregamento + busca + favoritos
    val uiState: StateFlow<UiState<List<RecipeListItem>>> =
        combine(loadState, _query, repository.favoriteIds) { load, query, favorites ->
            when (load) {
                is UiState.Success -> {
                    val filtered = load.data.filter { recipe ->
                        query.isBlank() || recipe.name.contains(query.trim(), ignoreCase = true)
                    }
                    when {
                        load.data.isEmpty() -> UiState.Empty(R.string.empty_recipes)
                        filtered.isEmpty() -> UiState.Empty(R.string.empty_search)
                        else -> UiState.Success(
                            filtered.map { RecipeListItem(it, it.id in favorites) }
                        )
                    }
                }
                // Loading, Empty e Error são repassados como estão
                is UiState.Loading -> UiState.Loading
                is UiState.Empty -> load
                is UiState.Error -> load
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = UiState.Loading
        )

    init {
        loadRecipes()
    }

    /** Dispara o carregamento em uma coroutine. Também usado pelo botão "Tentar novamente". */
    fun loadRecipes() {
        loadState.value = UiState.Loading
        viewModelScope.launch {
            loadState.value = try {
                repository.loadFavorites()
                UiState.Success(repository.getRecipes())
            } catch (e: CancellationException) {
                throw e // nunca engolir o cancelamento da coroutine
            } catch (e: Exception) {
                // Mensagem genérica para o usuário; nenhum dado sensível é registrado em log.
                UiState.Error(R.string.error_loading_recipes)
            }
        }
    }

    fun onQueryChange(newQuery: String) {
        _query.value = newQuery
    }

    fun onToggleFavorite(recipeId: Int) {
        viewModelScope.launch { repository.toggleFavorite(recipeId) }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as ReceitasApplication
                RecipeListViewModel(app.repository)
            }
        }
    }
}
