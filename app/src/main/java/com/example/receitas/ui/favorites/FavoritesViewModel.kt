package com.example.receitas.ui.favorites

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
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** ViewModel da tela de favoritos: mostra só as receitas marcadas como favoritas. */
class FavoritesViewModel(private val repository: RecipeRepository) : ViewModel() {

    private val loadState = MutableStateFlow<UiState<List<Recipe>>>(UiState.Loading)

    val uiState: StateFlow<UiState<List<Recipe>>> =
        combine(loadState, repository.favoriteIds) { load, favorites ->
            when (load) {
                is UiState.Success -> {
                    val favoriteRecipes = load.data.filter { it.id in favorites }
                    if (favoriteRecipes.isEmpty()) UiState.Empty(R.string.empty_favorites)
                    else UiState.Success(favoriteRecipes)
                }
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
                UiState.Success(repository.getRecipes())
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                UiState.Error(R.string.error_loading_recipes)
            }
        }
    }

    fun onRemoveFavorite(recipeId: Int) {
        viewModelScope.launch { repository.toggleFavorite(recipeId) }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as ReceitasApplication
                FavoritesViewModel(app.repository)
            }
        }
    }
}
