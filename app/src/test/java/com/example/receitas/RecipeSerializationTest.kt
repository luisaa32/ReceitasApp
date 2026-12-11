package com.example.receitas

import com.example.receitas.model.FavoritesData
import com.example.receitas.model.Recipe
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** Confere se o JSON das receitas é válido e se os campos opcionais são lidos corretamente. */
class RecipeSerializationTest {

    private val json = Json { ignoreUnknownKeys = true }

    private fun loadRecipes(): List<Recipe> {
        // Os testes de unidade rodam com a pasta do módulo "app" como diretório atual
        val text = File("src/main/assets/recipes.json").readText()
        return json.decodeFromString(text)
    }

    @Test
    fun recipesJson_isValid() {
        val recipes = loadRecipes()
        assertEquals(5, recipes.size)
        assertEquals(recipes.size, recipes.map { it.id }.toSet().size) // ids únicos
        assertTrue(recipes.all { it.ingredients.isNotEmpty() && it.steps.isNotEmpty() })
    }

    @Test
    fun optionalFields_becomeNull() {
        val recipes = loadRecipes()
        val bolo = recipes.first { it.id == 2 }
        assertNull(bolo.tip) // campo ausente no JSON
        val paoDeQueijo = recipes.first { it.id == 3 }
        assertNull(paoDeQueijo.category) // null explícito
        assertNull(paoDeQueijo.ingredients.first { it.name == "Sal" }.quantity)
        val mousse = recipes.first { it.id == 5 }
        assertNull(mousse.servings) // Int? nulo
    }

    @Test
    fun favorites_roundTrip() {
        val original = FavoritesData(setOf(1, 3))
        val text = json.encodeToString(FavoritesData.serializer(), original)
        assertEquals(original, json.decodeFromString(FavoritesData.serializer(), text))
    }
}
