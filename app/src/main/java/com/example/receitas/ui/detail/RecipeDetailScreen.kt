package com.example.receitas.ui.detail

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.receitas.R
import com.example.receitas.model.Recipe
import com.example.receitas.ui.UiState
import com.example.receitas.ui.components.StateContent
import com.example.receitas.ui.components.recipeImage
import com.example.receitas.ui.components.recipeInfo

/** Tela 2: detalhes de uma receita. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecipeDetailScreen(
    recipeId: Int,
    onBack: () -> Unit,
    viewModel: RecipeDetailViewModel = viewModel(factory = RecipeDetailViewModel.factory(recipeId))
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // Título da barra: nome da receita quando carregada; senão, "Detalhes"
    val title = (uiState as? UiState.Success)?.data?.recipe?.name
        ?: stringResource(R.string.title_detail)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(title) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.action_back))
                    }
                }
            )
        }
    ) { innerPadding ->
        StateContent(
            state = uiState,
            onRetry = viewModel::load,
            modifier = Modifier.padding(innerPadding)
        ) { detail ->
            RecipeDetailContent(
                recipe = detail.recipe,
                isFavorite = detail.isFavorite,
                onToggleFavorite = viewModel::onToggleFavorite,
                modifier = Modifier.padding(innerPadding)
            )
        }
    }
}

@Composable
private fun RecipeDetailContent(
    recipe: Recipe,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Image(
            painter = painterResource(recipeImage(recipe.category)),
            contentDescription = stringResource(R.string.recipe_image_description),
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.primaryContainer)
                .padding(24.dp)
        )

        Text(recipe.name, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text(recipeInfo(recipe), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(recipe.description, style = MaterialTheme.typography.bodyLarge)

        // Botão de favoritar: muda de estilo conforme o estado vindo do ViewModel
        if (isFavorite) {
            Button(onClick = onToggleFavorite, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Filled.Favorite, contentDescription = null)
                Text("  " + stringResource(R.string.button_favorited))
            }
        } else {
            OutlinedButton(onClick = onToggleFavorite, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Filled.FavoriteBorder, contentDescription = null)
                Text("  " + stringResource(R.string.button_favorite))
            }
        }

        SectionTitle(stringResource(R.string.section_ingredients))
        recipe.ingredients.forEach { ingredient ->
            // Quantidade opcional: "• 1 lata Leite condensado" ou só "• Sal"
            val quantity = ingredient.quantity?.let { "$it " }.orEmpty()
            Text("• $quantity${ingredient.name}", style = MaterialTheme.typography.bodyLarge)
        }

        SectionTitle(stringResource(R.string.section_steps))
        recipe.steps.forEachIndexed { index, step ->
            Text("${index + 1}. $step", style = MaterialTheme.typography.bodyLarge)
        }

        // Dica opcional: o card só aparece quando tip não é null
        recipe.tip?.let { tip ->
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                    contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = stringResource(R.string.tip_format, tip),
                    modifier = Modifier.padding(16.dp),
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(top = 8.dp)
    )
}
