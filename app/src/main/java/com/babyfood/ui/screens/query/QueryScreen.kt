package com.babyfood.ui.screens.query

import android.content.Context
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.babyfood.data.model.Ingredient
import com.babyfood.ui.components.AllergenRiskBadge
import com.babyfood.ui.components.LoadingIndicator
import com.babyfood.ui.components.TextureBadge
import com.babyfood.ui.theme.Primary
import kotlinx.coroutines.launch
import java.io.IOException

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QueryScreen(
    viewModel: QueryViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val selectedIngredient by viewModel.selectedIngredient.collectAsState()
    val sheetState = rememberModalBottomSheetState()
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        OutlinedTextField(
            value = uiState.searchQuery,
            onValueChange = { viewModel.updateSearchQuery(it) },
            placeholder = { Text("搜索食材（支持拼音首字母，如xhl）") },
            leadingIcon = {
                Icon(Icons.Default.Search, contentDescription = null)
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            singleLine = true
        )

        CategoryChips(
            categories = uiState.categories,
            selectedCategory = uiState.selectedCategory,
            onCategorySelected = { viewModel.updateCategory(it) }
        )

        if (uiState.isLoading) {
            LoadingIndicator()
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(uiState.filteredIngredients) { ingredient ->
                    IngredientGridItem(
                        ingredient = ingredient,
                        onClick = {
                            viewModel.selectIngredient(ingredient.id)
                            scope.launch { sheetState.show() }
                        }
                    )
                }
            }
        }
    }

    if (selectedIngredient != null) {
        ModalBottomSheet(
            onDismissRequest = { viewModel.clearSelection() },
            sheetState = sheetState
        ) {
            IngredientDetailSheet(ingredient = selectedIngredient!!)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CategoryChips(
    categories: List<String>,
    selectedCategory: String?,
    onCategorySelected: (String?) -> Unit
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            FilterChip(
                selected = selectedCategory == null,
                onClick = { onCategorySelected(null) },
                label = { Text("全部") }
            )
        }
        items(categories) { category ->
            FilterChip(
                selected = selectedCategory == category,
                onClick = { onCategorySelected(category) },
                label = { Text(category) }
            )
        }
    }
}

@Composable
private fun IngredientGridItem(
    ingredient: Ingredient,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    var imageBitmap by remember { mutableStateOf<ImageBitmap?>(null) }

    LaunchedEffect(ingredient.id) {
        imageBitmap = loadImageFromAssets(context, ingredient.imagePath)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(12.dp)
        ) {
            imageBitmap?.let { bitmap ->
                Image(
                    bitmap = bitmap,
                    contentDescription = ingredient.nameZh,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(80.dp),
                    contentScale = ContentScale.Crop
                )
                Spacer(modifier = Modifier.height(8.dp))
            }
            Text(
                text = ingredient.nameZh,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 1
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = ingredient.nameEn,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextureBadge(textureLevel = ingredient.textureStage)
                Spacer(modifier = Modifier.width(8.dp))
                AllergenRiskBadge(risk = ingredient.allergenRisk)
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "适合${ingredient.introMonthSuggest}个月+",
                style = MaterialTheme.typography.labelSmall,
                color = Primary
            )
        }
    }
}

@Composable
private fun IngredientDetailSheet(ingredient: Ingredient) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp)
    ) {
        Text(
            text = ingredient.nameZh,
            style = MaterialTheme.typography.headlineSmall
        )
        Text(
            text = ingredient.nameEn,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            TextureBadge(textureLevel = ingredient.textureStage)
            AllergenRiskBadge(risk = ingredient.allergenRisk)
        }

        Spacer(modifier = Modifier.height(16.dp))

        DetailRow("建议引入月龄", "${ingredient.introMonthSuggest}个月")
        DetailRow("适合月龄", "${ingredient.minMonth}-${ingredient.maxMonth}个月")
        DetailRow("食物质地", ingredient.textureStage.toDisplayName())

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "营养成分（每100g）",
            style = MaterialTheme.typography.titleSmall
        )
        Spacer(modifier = Modifier.height(8.dp))
        DetailRow("铁", "${ingredient.ironMgPer100g}mg")
        DetailRow("锌", "${ingredient.zincMgPer100g}mg")
        DetailRow("钙", "${ingredient.calciumMgPer100g}mg")
        DetailRow("蛋白质", "${ingredient.proteinGPer100g}g")

        if (ingredient.nutritionHighlight.isNotBlank()) {
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "营养亮点",
                style = MaterialTheme.typography.titleSmall
            )
            Text(
                text = ingredient.nutritionHighlight,
                style = MaterialTheme.typography.bodyMedium
            )
        }

        if (ingredient.introTips.isNotBlank()) {
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "添加建议",
                style = MaterialTheme.typography.titleSmall
            )
            Text(
                text = ingredient.introTips,
                style = MaterialTheme.typography.bodyMedium
            )
        }

        if (ingredient.prepCaution.isNotBlank()) {
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "注意事项",
                style = MaterialTheme.typography.titleSmall
            )
            Text(
                text = ingredient.prepCaution,
                style = MaterialTheme.typography.bodyMedium
            )
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

private fun String.toDisplayName(): String {
    return when (this) {
        "T1" -> "泥糊"
        "T2" -> "碎末"
        "T3" -> "小颗粒"
        "T4" -> "大颗粒"
        "T5" -> "块状"
        else -> this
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
