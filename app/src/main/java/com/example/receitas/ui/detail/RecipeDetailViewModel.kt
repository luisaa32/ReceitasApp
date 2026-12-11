package com.example.receitas.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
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
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Dados exibidos na tela de detalhes. */
data class RecipeDetail(val recipe: Recipe, val isFavorite: Boolean)

/** ViewModel da tela de detalhes. Recebe o id da receita vindo da rota de navegação. */
class RecipeDetailViewModel(
    private val recipeId: Int,
    private val repository: RecipeRepository
) : ViewModel() {

    private val loadState = MutableStateFlow<UiState<Recipe>>(UiState.Loading)

    val uiState: StateFlow<UiState<RecipeDetail>> =
        combine(loadState, repository.favoriteIds) { load, favorites ->
            when (load) {
                is UiState.Success -> UiState.Success(RecipeDetail(load.data, load.data.id in favorites))
                is UiState.Loading -> UiState.Loading
                is UiState.Empty -> load
                is UiState.Error -> load
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UiState.Loading)

    init {
        load()
    }

    fun load() {
        loadState.value = UiState.Loading
        viewModelScope.launch {
            loadState.value = try {
                repository.loadFavorites()
                // getRecipe retorna Recipe? -> se for null, mostramos "receita não encontrada"
                repository.getRecipe(recipeId)
                    ?.let { UiState.Success(it) }
                    ?: UiState.Empty(R.string.error_recipe_not_found)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                UiState.Error(R.string.error_loading_recipe)
            }
        }
    }

    fun onToggleFavorite() {
        viewModelScope.launch { repository.toggleFavorite(recipeId) }
    }

    companion object {
        fun factory(recipeId: Int): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as ReceitasApplication
                RecipeDetailViewModel(recipeId, app.repository)
            }
        }
    }
}
