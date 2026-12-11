package com.example.receitas.data

import android.content.Context
import com.example.receitas.model.FavoritesData
import com.example.receitas.model.Recipe
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import java.io.File

/**
 * Fonte única de dados do app.
 *
 * - As receitas ficam em `assets/recipes.json` e são lidas e desserializadas com kotlinx.serialization.
 * - Os favoritos são serializados em JSON e salvos no armazenamento interno do app (`favorites.json`).
 *
 * Toda leitura/escrita de arquivo é feita em funções `suspend`, rodando em [Dispatchers.IO]
 * para não travar a thread principal (interface).
 */
class RecipeRepository(
    private val context: Context,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) {

    // Configuração do JSON: ignora campos desconhecidos e aceita valores ausentes.
    private val json = Json {
        ignoreUnknownKeys = true
        prettyPrint = true
    }

    // Cache em memória: depois da primeira leitura não é preciso ler o arquivo de novo.
    private var cachedRecipes: List<Recipe>? = null
    private val cacheMutex = Mutex()

    private val favoritesFile: File get() = File(context.filesDir, FAVORITES_FILE)

    // Ids das receitas favoritas, observados pelas telas.
    private val _favoriteIds = MutableStateFlow<Set<Int>>(emptySet())
    val favoriteIds: StateFlow<Set<Int>> = _favoriteIds.asStateFlow()
    private var favoritesLoaded = false

    /** Carrega todas as receitas (operação assíncrona). Lança exceção se o arquivo for inválido. */
    suspend fun getRecipes(): List<Recipe> = cacheMutex.withLock {
        cachedRecipes ?: withContext(ioDispatcher) {
            // Pequeno atraso para simular uma fonte remota e deixar o estado de carregamento visível.
            delay(LOADING_DELAY_MS)
            val text = context.assets.open(RECIPES_FILE).bufferedReader().use { it.readText() }
            json.decodeFromString<List<Recipe>>(text)
        }.also { cachedRecipes = it }
    }

    /** Busca uma receita pelo id; retorna null se não existir. */
    suspend fun getRecipe(id: Int): Recipe? = getRecipes().find { it.id == id }

    /** Lê os favoritos salvos (só na primeira chamada). */
    suspend fun loadFavorites() {
        if (favoritesLoaded) return
        val ids = withContext(ioDispatcher) {
            val file = favoritesFile
            if (!file.exists()) {
                emptySet()
            } else {
                // Se o arquivo estiver corrompido, começa com a lista vazia em vez de quebrar o app.
                runCatching { json.decodeFromString<FavoritesData>(file.readText()).recipeIds }
                    .getOrDefault(emptySet())
            }
        }
        _favoriteIds.value = ids
        favoritesLoaded = true
    }

    /** Marca/desmarca uma receita como favorita e salva no arquivo. */
    suspend fun toggleFavorite(recipeId: Int) {
        loadFavorites() // garante que os favoritos salvos já foram lidos antes de alterar
        _favoriteIds.update { current ->
            if (recipeId in current) current - recipeId else current + recipeId
        }
        val data = FavoritesData(_favoriteIds.value)
        withContext(ioDispatcher) {
            favoritesFile.writeText(json.encodeToString(FavoritesData.serializer(), data))
        }
    }

    private companion object {
        const val RECIPES_FILE = "recipes.json"
        const val FAVORITES_FILE = "favorites.json"
        const val LOADING_DELAY_MS = 1_000L
    }
}
