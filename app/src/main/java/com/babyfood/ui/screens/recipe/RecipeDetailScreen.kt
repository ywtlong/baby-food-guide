package com.babyfood.ui.screens.recipe

import android.content.Context
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ChildCare
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.babyfood.data.model.Recipe
import com.babyfood.data.model.RecipeIngredient
import com.babyfood.ui.components.AllergenAlert
import com.babyfood.ui.components.LoadingIndicator
import com.babyfood.ui.components.TextureBadge
import com.babyfood.ui.theme.Primary
import com.babyfood.util.toDisplayName
import java.io.IOException

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecipeDetailScreen(
    recipeId: String,
    onBackClick: () -> Unit,
    viewModel: RecipeViewModel = hiltViewModel()
) {
    val recipe by viewModel.selectedRecipe.collectAsState()

    LaunchedEffect(recipeId) {
        viewModel.loadRecipeById(recipeId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(recipe?.name ?: "食谱详情") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "返回")
                    }
                }
            )
        }
    ) { paddingValues ->
        if (recipe == null) {
            LoadingIndicator()
        } else {
            RecipeDetailContent(
                recipe = recipe!!,
                modifier = Modifier.padding(paddingValues)
            )
        }
    }
}

@Composable
private fun RecipeDetailContent(
    recipe: Recipe,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            RecipeHeader(recipe = recipe)
        }

        item {
            if (recipe.allergenAlert.isNotBlank()) {
                AllergenAlert(allergenAlert = recipe.allergenAlert)
            }
        }

        item {
            IngredientsSection(ingredients = recipe.ingredientsList)
        }

        item {
            StepsSection(steps = recipe.steps)
        }

        item {
            NutritionSection(nutritionEstimate = recipe.nutritionEstimate)
        }
    }
}

@Composable
private fun RecipeHeader(recipe: Recipe) {
    val context = LocalContext.current
    var imageBitmap by remember { mutableStateOf<ImageBitmap?>(null) }

    LaunchedEffect(recipe.id) {
        imageBitmap = loadImageFromAssets(context, recipe.imagePath)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Primary.copy(alpha = 0.1f)
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // Recipe image
            imageBitmap?.let { bitmap ->
                Image(
                    bitmap = bitmap,
                    contentDescription = recipe.name,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp),
                    contentScale = ContentScale.Crop
                )
                Spacer(modifier = Modifier.height(12.dp))
            }

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = recipe.name,
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.weight(1f)
                )
                TextureBadge(textureLevel = recipe.textureLevel)
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row {
                Icon(
                    imageVector = Icons.Default.AccessTime,
                    contentDescription = null,
                    tint = Primary
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "准备${recipe.prepTime}分钟 + 烹饪${recipe.cookTime}分钟",
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row {
                Icon(
                    imageVector = Icons.Default.ChildCare,
                    contentDescription = null,
                    tint = Primary
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "适合${recipe.suitableMonthMin}-${recipe.suitableMonthMax}个月",
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row {
                Text(
                    text = "辅食类型: ${recipe.mealType}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (recipe.sceneTags.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Row {
                    recipe.sceneTags.forEach { tag ->
                        Text(
                            text = "#$tag ",
                            style = MaterialTheme.typography.bodySmall,
                            color = Primary
                        )
                    }
                }
            }
        }
    }
}

private fun loadImageFromAssets(context: Context, path: String): ImageBitmap? {
    return try {
        // Try PNG first, then WebP
        val pngPath = path.replace(".webp", ".png")
        val webpPath = path
        
        try {
            val inputStream = context.assets.open(pngPath)
            val bitmap = android.graphics.BitmapFactory.decodeStream(inputStream)
            inputStream.close()
            bitmap?.asImageBitmap()
        } catch (e: IOException) {
            try {
                val inputStream = context.assets.open(webpPath)
                val bitmap = android.graphics.BitmapFactory.decodeStream(inputStream)
                inputStream.close()
                bitmap?.asImageBitmap()
            } catch (e2: IOException) {
                null
            }
        }
    } catch (e: Exception) {
        null
    }
}

@Composable
private fun IngredientsSection(ingredients: List<RecipeIngredient>) {
    Column {
        Text(
            text = "食材",
            style = MaterialTheme.typography.titleMedium
        )
        Spacer(modifier = Modifier.height(8.dp))
        Card {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                ingredients.forEachIndexed { index, ingredient ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    ) {
                        Text(
                            text = "${index + 1}.",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.width(24.dp)
                        )
                        Text(
                            text = "${ingredient.name} ${ingredient.amount}",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StepsSection(steps: List<String>) {
    Column {
        Text(
            text = "步骤",
            style = MaterialTheme.typography.titleMedium
        )
        Spacer(modifier = Modifier.height(8.dp))
        Card {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                steps.forEachIndexed { index, step ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp)
                    ) {
                        Text(
                            text = "${index + 1}.",
                            style = MaterialTheme.typography.titleMedium,
                            color = Primary,
                            modifier = Modifier.width(32.dp)
                        )
                        Text(
                            text = step,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    if (index < steps.lastIndex) {
                        Spacer(modifier = Modifier.height(4.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun NutritionSection(nutritionEstimate: String) {
    if (nutritionEstimate.isBlank()) return

    Column {
        Text(
            text = "营养提示",
            style = MaterialTheme.typography.titleMedium
        )
        Spacer(modifier = Modifier.height(8.dp))
        Card {
            Text(
                text = nutritionEstimate,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(16.dp)
            )
        }
    }
}
