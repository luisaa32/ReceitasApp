package com.example.receitas.model

import kotlinx.serialization.Serializable

// Modelos de dados. A anotação @Serializable faz o plugin do kotlinx.serialization
// gerar o código que converte o JSON (assets/recipes.json) nesses objetos e vice-versa.

@Serializable
data class Ingredient(
    val name: String,
    val quantity: String? = null // opcional: null quando não há quantidade (ex.: "a gosto")
)

@Serializable
data class Recipe(
    val id: Int,
    val name: String,
    val description: String,
    val prepTimeMinutes: Int,
    val servings: Int? = null,     // opcional: algumas receitas não informam o rendimento
    val category: String? = null,  // opcional: define o ícone; se null, usa o ícone padrão
    val tip: String? = null,       // opcional: se null, a seção de dica não aparece
    val ingredients: List<Ingredient> = emptyList(),
    val steps: List<String> = emptyList()
)

// Formato salvo no armazenamento interno para guardar os favoritos.
@Serializable
data class FavoritesData(
    val recipeIds: Set<Int> = emptySet()
)
