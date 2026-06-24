package com.babyfood.ui.screens.home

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
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.ChildCare
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.babyfood.data.model.KnowledgeCard
import com.babyfood.data.model.Recipe
import com.babyfood.ui.components.BabyFoodCard
import com.babyfood.ui.components.LoadingIndicator
import com.babyfood.ui.components.MonthSelector
import com.babyfood.ui.theme.Primary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onRecipeClick: (String) -> Unit,
    onKnowledgeCardClick: (String) -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    if (uiState.isLoading) {
        LoadingIndicator()
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            BabyInfoCard(
                months = uiState.babyMonths,
                profileName = uiState.currentProfile?.name
            )
        }

        item {
            MonthSelector(
                currentMonth = uiState.babyMonths,
                onMonthChange = { viewModel.updateBabyMonths(it) }
            )
        }

        item {
            TodayRecommendSection(
                recipe = uiState.todayRecipe,
                onRecipeClick = onRecipeClick
            )
        }

        item {
            RecommendedRecipesSection(
                recipes = uiState.recommendedRecipes,
                onRecipeClick = onRecipeClick
            )
        }

        item {
            MonthlyMilestoneCard(months = uiState.babyMonths)
        }

        item {
            Text(
                text = "育儿知识",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        item {
            KnowledgeCardsCarousel(
                cards = uiState.knowledgeCards,
                onCardClick = onKnowledgeCardClick
            )
        }
    }
}

@Composable
private fun BabyInfoCard(
    months: Int,
    profileName: String?
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Primary
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.ChildCare,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimary
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = if (profileName != null) profileName else "宝宝",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onPrimary
                )
                Text(
                    text = "${months}个月",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            }
        }
    }
}

@Composable
private fun TodayRecommendSection(
    recipe: Recipe?,
    onRecipeClick: (String) -> Unit
) {
    Column {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Restaurant,
                contentDescription = null,
                tint = Primary
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "今日推荐",
                style = MaterialTheme.typography.titleMedium
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        if (recipe != null) {
            BabyFoodCard(
                recipe = recipe,
                onClick = { onRecipeClick(recipe.id) }
            )
        } else {
            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "暂无推荐食谱",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(16.dp)
                )
            }
        }
    }
}

@Composable
private fun MonthlyMilestoneCard(months: Int) {
    val milestone = getMilestoneForMonth(months)

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.CalendarToday,
                contentDescription = null,
                tint = Primary
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = "本月里程碑",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = milestone,
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }
    }
}

@Composable
private fun KnowledgeCardsCarousel(
    cards: List<KnowledgeCard>,
    onCardClick: (String) -> Unit
) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(cards) { card ->
            KnowledgeCardItem(
                card = card,
                onClick = { onCardClick(card.cardId) }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun KnowledgeCardItem(
    card: KnowledgeCard,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.width(280.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = card.title,
                style = MaterialTheme.typography.titleSmall
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = card.contentSummary,
                style = MaterialTheme.typography.bodySmall,
                maxLines = 3
            )
        }
    }
}

private fun getMilestoneForMonth(months: Int): String {
    return when {
        months < 6 -> "准备添加辅食"
        months < 8 -> "开始尝试泥糊状食物"
        months < 10 -> "可以尝试碎末状食物"
        months < 12 -> "逐渐过渡到小颗粒食物"
        months < 15 -> "可以尝试大颗粒食物"
        months < 18 -> "逐渐适应块状食物"
        months < 24 -> "可以吃软烂的块状食物"
        else -> "饮食越来越接近成人"
    }
}

@Composable
private fun RecommendedRecipesSection(
    recipes: List<Recipe>,
    onRecipeClick: (String) -> Unit
) {
    Column {
        Text(
            text = "本月推荐食谱",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(top = 8.dp)
        )
        Spacer(modifier = Modifier.height(8.dp))
        
        if (recipes.isNotEmpty()) {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                recipes.forEach { recipe ->
                    BabyFoodCard(
                        recipe = recipe,
                        onClick = { onRecipeClick(recipe.id) }
                    )
                }
            }
        } else {
            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "暂无本月推荐食谱",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(16.dp)
                )
            }
        }
    }
}
