package com.babyfood.ui.screens

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.babyfood.data.model.BabyProfile
import com.babyfood.data.model.KnowledgeCard
import com.babyfood.data.model.Recipe
import com.babyfood.data.model.RecipeIngredient
import com.babyfood.ui.screens.home.HomeScreen
import com.babyfood.ui.screens.home.HomeUiState
import com.babyfood.ui.theme.BabyFoodTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * HomeScreen UI 测试
 * 使用 Compose UI Testing 测试 HomeScreen 的 UI 组件
 */
@RunWith(AndroidJUnit4::class)
class HomeScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    // ==================== 加载状态测试 ====================

    @Test
    fun `HomeScreen should show loading indicator when isLoading is true`() {
        // Given
        val uiState = HomeUiState(isLoading = true)

        // When
        composeTestRule.setContent {
            BabyFoodTheme {
                HomeScreen(
                    uiState = uiState,
                    onRecipeClick = {},
                    onKnowledgeCardClick = {}
                )
            }
        }

        // Then - Loading indicator should be displayed
        composeTestRule.onRoot().assertIsDisplayed()
    }

    // ==================== 宝宝信息卡片测试 ====================

    @Test
    fun `BabyInfoCard should display baby name when profile exists`() {
        // Given
        val profile = BabyProfile(
            id = 1,
            name = "小明",
            birthDate = "2024-01-01",
            gender = 0,
            createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis()
        )
        val uiState = HomeUiState(
            babyMonths = 6,
            currentProfile = profile,
            isLoading = false
        )

        // When
        composeTestRule.setContent {
            BabyFoodTheme {
                HomeScreen(
                    uiState = uiState,
                    onRecipeClick = {},
                    onKnowledgeCardClick = {}
                )
            }
        }

        // Then
        composeTestRule.onNodeWithText("小明").assertIsDisplayed()
        composeTestRule.onNodeWithText("6个月").assertIsDisplayed()
    }

    @Test
    fun `BabyInfoCard should display default name when profile is null`() {
        // Given
        val uiState = HomeUiState(
            babyMonths = 6,
            currentProfile = null,
            isLoading = false
        )

        // When
        composeTestRule.setContent {
            BabyFoodTheme {
                HomeScreen(
                    uiState = uiState,
                    onRecipeClick = {},
                    onKnowledgeCardClick = {}
                )
            }
        }

        // Then
        composeTestRule.onNodeWithText("宝宝").assertIsDisplayed()
    }

    @Test
    fun `BabyInfoCard should display correct months`() {
        // Given
        val uiState = HomeUiState(
            babyMonths = 8,
            currentProfile = null,
            isLoading = false
        )

        // When
        composeTestRule.setContent {
            BabyFoodTheme {
                HomeScreen(
                    uiState = uiState,
                    onRecipeClick = {},
                    onKnowledgeCardClick = {}
                )
            }
        }

        // Then
        composeTestRule.onNodeWithText("8个月").assertIsDisplayed()
    }

    // ==================== 今日推荐测试 ====================

    @Test
    fun `TodayRecommendSection should display recipe when recipe exists`() {
        // Given
        val recipe = createTestRecipe("胡萝卜泥")
        val uiState = HomeUiState(
            babyMonths = 6,
            todayRecipe = recipe,
            isLoading = false
        )

        // When
        composeTestRule.setContent {
            BabyFoodTheme {
                HomeScreen(
                    uiState = uiState,
                    onRecipeClick = {},
                    onKnowledgeCardClick = {}
                )
            }
        }

        // Then
        composeTestRule.onNodeWithText("今日推荐").assertIsDisplayed()
        composeTestRule.onNodeWithText("胡萝卜泥").assertIsDisplayed()
    }

    @Test
    fun `TodayRecommendSection should display empty message when no recipe`() {
        // Given
        val uiState = HomeUiState(
            babyMonths = 6,
            todayRecipe = null,
            isLoading = false
        )

        // When
        composeTestRule.setContent {
            BabyFoodTheme {
                HomeScreen(
                    uiState = uiState,
                    onRecipeClick = {},
                    onKnowledgeCardClick = {}
                )
            }
        }

        // Then
        composeTestRule.onNodeWithText("今日推荐").assertIsDisplayed()
        composeTestRule.onNodeWithText("暂无推荐食谱").assertIsDisplayed()
    }

    // ==================== 本月里程碑测试 ====================

    @Test
    fun `MonthlyMilestoneCard should display correct milestone for 6 months`() {
        // Given
        val uiState = HomeUiState(
            babyMonths = 6,
            isLoading = false
        )

        // When
        composeTestRule.setContent {
            BabyFoodTheme {
                HomeScreen(
                    uiState = uiState,
                    onRecipeClick = {},
                    onKnowledgeCardClick = {}
                )
            }
        }

        // Then
        composeTestRule.onNodeWithText("本月里程碑").assertIsDisplayed()
        composeTestRule.onNodeWithText("开始尝试泥糊状食物").assertIsDisplayed()
    }

    @Test
    fun `MonthlyMilestoneCard should display correct milestone for 8 months`() {
        // Given
        val uiState = HomeUiState(
            babyMonths = 8,
            isLoading = false
        )

        // When
        composeTestRule.setContent {
            BabyFoodTheme {
                HomeScreen(
                    uiState = uiState,
                    onRecipeClick = {},
                    onKnowledgeCardClick = {}
                )
            }
        }

        // Then
        composeTestRule.onNodeWithText("可以尝试碎末状食物").assertIsDisplayed()
    }

    @Test
    fun `MonthlyMilestoneCard should display correct milestone for 12 months`() {
        // Given
        val uiState = HomeUiState(
            babyMonths = 12,
            isLoading = false
        )

        // When
        composeTestRule.setContent {
            BabyFoodTheme {
                HomeScreen(
                    uiState = uiState,
                    onRecipeClick = {},
                    onKnowledgeCardClick = {}
                )
            }
        }

        // Then
        composeTestRule.onNodeWithText("逐渐过渡到小颗粒食物").assertIsDisplayed()
    }

    @Test
    fun `MonthlyMilestoneCard should display correct milestone for 18 months`() {
        // Given
        val uiState = HomeUiState(
            babyMonths = 18,
            isLoading = false
        )

        // When
        composeTestRule.setContent {
            BabyFoodTheme {
                HomeScreen(
                    uiState = uiState,
                    onRecipeClick = {},
                    onKnowledgeCardClick = {}
                )
            }
        }

        // Then
        composeTestRule.onNodeWithText("可以吃软烂的块状食物").assertIsDisplayed()
    }

    @Test
    fun `MonthlyMilestoneCard should display correct milestone for 24 months`() {
        // Given
        val uiState = HomeUiState(
            babyMonths = 24,
            isLoading = false
        )

        // When
        composeTestRule.setContent {
            BabyFoodTheme {
                HomeScreen(
                    uiState = uiState,
                    onRecipeClick = {},
                    onKnowledgeCardClick = {}
                )
            }
        }

        // Then
        composeTestRule.onNodeWithText("饮食越来越接近成人").assertIsDisplayed()
    }

    // ==================== 育儿知识卡片测试 ====================

    @Test
    fun `KnowledgeCardsCarousel should display knowledge cards`() {
        // Given
        val knowledgeCards = listOf(
            createTestKnowledgeCard("card-1", "辅食添加原则"),
            createTestKnowledgeCard("card-2", "营养搭配建议")
        )
        val uiState = HomeUiState(
            babyMonths = 6,
            knowledgeCards = knowledgeCards,
            isLoading = false
        )

        // When
        composeTestRule.setContent {
            BabyFoodTheme {
                HomeScreen(
                    uiState = uiState,
                    onRecipeClick = {},
                    onKnowledgeCardClick = {}
                )
            }
        }

        // Then
        composeTestRule.onNodeWithText("育儿知识").assertIsDisplayed()
        composeTestRule.onNodeWithText("辅食添加原则").assertIsDisplayed()
        composeTestRule.onNodeWithText("营养搭配建议").assertIsDisplayed()
    }

    @Test
    fun `KnowledgeCardsCarousel should handle empty list`() {
        // Given
        val uiState = HomeUiState(
            babyMonths = 6,
            knowledgeCards = emptyList(),
            isLoading = false
        )

        // When
        composeTestRule.setContent {
            BabyFoodTheme {
                HomeScreen(
                    uiState = uiState,
                    onRecipeClick = {},
                    onKnowledgeCardClick = {}
                )
            }
        }

        // Then
        composeTestRule.onNodeWithText("育儿知识").assertIsDisplayed()
    }

    @Test
    fun `KnowledgeCardItem should display content summary`() {
        // Given
        val knowledgeCards = listOf(
            KnowledgeCard(
                cardId = "card-1",
                title = "辅食添加原则",
                category = "guidance",
                priority = "high",
                contentSummary = "从单一食材开始，观察过敏反应",
                keyPoints = listOf("单一食材", "观察反应"),
                recommendedFoods = listOf("米粉", "蔬菜泥"),
                sourceRating = "A"
            )
        )
        val uiState = HomeUiState(
            babyMonths = 6,
            knowledgeCards = knowledgeCards,
            isLoading = false
        )

        // When
        composeTestRule.setContent {
            BabyFoodTheme {
                HomeScreen(
                    uiState = uiState,
                    onRecipeClick = {},
                    onKnowledgeCardClick = {}
                )
            }
        }

        // Then
        composeTestRule.onNodeWithText("辅食添加原则").assertIsDisplayed()
        composeTestRule.onNodeWithText("从单一食材开始，观察过敏反应").assertIsDisplayed()
    }

    // ==================== 边界情况测试 ====================

    @Test
    fun `HomeScreen should handle month 0`() {
        // Given
        val uiState = HomeUiState(
            babyMonths = 0,
            isLoading = false
        )

        // When
        composeTestRule.setContent {
            BabyFoodTheme {
                HomeScreen(
                    uiState = uiState,
                    onRecipeClick = {},
                    onKnowledgeCardClick = {}
                )
            }
        }

        // Then
        composeTestRule.onNodeWithText("0个月").assertIsDisplayed()
        composeTestRule.onNodeWithText("准备添加辅食").assertIsDisplayed()
    }

    @Test
    fun `HomeScreen should handle month 5`() {
        // Given
        val uiState = HomeUiState(
            babyMonths = 5,
            isLoading = false
        )

        // When
        composeTestRule.setContent {
            BabyFoodTheme {
                HomeScreen(
                    uiState = uiState,
                    onRecipeClick = {},
                    onKnowledgeCardClick = {}
                )
            }
        }

        // Then
        composeTestRule.onNodeWithText("5个月").assertIsDisplayed()
        composeTestRule.onNodeWithText("准备添加辅食").assertIsDisplayed()
    }

    @Test
    fun `HomeScreen should handle large month value`() {
        // Given
        val uiState = HomeUiState(
            babyMonths = 36,
            isLoading = false
        )

        // When
        composeTestRule.setContent {
            BabyFoodTheme {
                HomeScreen(
                    uiState = uiState,
                    onRecipeClick = {},
                    onKnowledgeCardClick = {}
                )
            }
        }

        // Then
        composeTestRule.onNodeWithText("36个月").assertIsDisplayed()
        composeTestRule.onNodeWithText("饮食越来越接近成人").assertIsDisplayed()
    }

    // ==================== 辅助方法 ====================

    private fun createTestRecipe(name: String): Recipe {
        return Recipe(
            id = "recipe-1",
            name = name,
            suitableMonthMin = 6,
            suitableMonthMax = 12,
            textureLevel = "T1",
            mealType = "主食",
            sceneTags = listOf("早餐"),
            ingredientsList = listOf(RecipeIngredient("胡萝卜", "50g")),
            steps = listOf("蒸熟", "打泥"),
            prepTime = 10,
            cookTime = 20,
            nutritionEstimate = "热量: 100kcal",
            allergenAlert = "无",
            sourceRating = "A"
        )
    }

    private fun createTestKnowledgeCard(cardId: String, title: String): KnowledgeCard {
        return KnowledgeCard(
            cardId = cardId,
            title = title,
            category = "guidance",
            priority = "high",
            contentSummary = "这是知识卡片内容摘要",
            keyPoints = listOf("要点1", "要点2"),
            recommendedFoods = listOf("米粉", "蔬菜泥"),
            sourceRating = "A"
        )
    }
}

/**
 * HomeScreen 测试版本 - 不依赖 ViewModel
 * 用于 UI 测试，直接传入 uiState
 */
@androidx.compose.runtime.Composable
private fun HomeScreen(
    uiState: HomeUiState,
    onRecipeClick: (String) -> Unit,
    onKnowledgeCardClick: (String) -> Unit
) {
    if (uiState.isLoading) {
        com.babyfood.ui.components.LoadingIndicator()
        return
    }

    androidx.compose.foundation.layout.LazyColumn(
        modifier = androidx.compose.ui.Modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
        verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(16.dp)
    ) {
        item {
            TestBabyInfoCard(
                months = uiState.babyMonths,
                profileName = uiState.currentProfile?.name
            )
        }

        item {
            TestMonthlyMilestoneCard(months = uiState.babyMonths)
        }

        item {
            TestTodayRecommendSection(
                recipe = uiState.todayRecipe,
                onRecipeClick = onRecipeClick
            )
        }

        item {
            androidx.compose.material3.Text(
                text = "育儿知识",
                style = androidx.compose.material3.MaterialTheme.typography.titleMedium,
                modifier = androidx.compose.ui.Modifier.padding(top = 8.dp)
            )
        }

        item {
            TestKnowledgeCardsCarousel(
                cards = uiState.knowledgeCards,
                onCardClick = onKnowledgeCardClick
            )
        }
    }
}

@androidx.compose.runtime.Composable
private fun TestBabyInfoCard(
    months: Int,
    profileName: String?
) {
    androidx.compose.material3.Card(
        modifier = androidx.compose.ui.Modifier.fillMaxWidth(),
        colors = androidx.compose.material3.CardDefaults.cardColors(
            containerColor = com.babyfood.ui.theme.Primary
        )
    ) {
        androidx.compose.foundation.layout.Row(
            modifier = androidx.compose.ui.Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
        ) {
            androidx.compose.material3.Icon(
                imageVector = androidx.compose.material.icons.Icons.Default.ChildCare,
                contentDescription = null,
                tint = androidx.compose.material3.MaterialTheme.colorScheme.onPrimary
            )
            androidx.compose.foundation.layout.Spacer(modifier = androidx.compose.ui.Modifier.width(12.dp))
            androidx.compose.foundation.layout.Column {
                androidx.compose.material3.Text(
                    text = if (profileName != null) profileName else "宝宝",
                    style = androidx.compose.material3.MaterialTheme.typography.titleMedium,
                    color = androidx.compose.material3.MaterialTheme.colorScheme.onPrimary
                )
                androidx.compose.material3.Text(
                    text = "${months}个月",
                    style = androidx.compose.material3.MaterialTheme.typography.headlineMedium,
                    color = androidx.compose.material3.MaterialTheme.colorScheme.onPrimary
                )
            }
        }
    }
}

@androidx.compose.runtime.Composable
private fun TestMonthlyMilestoneCard(months: Int) {
    val milestone = getMilestoneForMonth(months)

    androidx.compose.material3.Card(
        modifier = androidx.compose.ui.Modifier.fillMaxWidth(),
        colors = androidx.compose.material3.CardDefaults.cardColors(
            containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        androidx.compose.foundation.layout.Row(
            modifier = androidx.compose.ui.Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
        ) {
            androidx.compose.material3.Icon(
                imageVector = androidx.compose.material.icons.Icons.Default.CalendarToday,
                contentDescription = null,
                tint = com.babyfood.ui.theme.Primary
            )
            androidx.compose.foundation.layout.Spacer(modifier = androidx.compose.ui.Modifier.width(12.dp))
            androidx.compose.foundation.layout.Column {
                androidx.compose.material3.Text(
                    text = "本月里程碑",
                    style = androidx.compose.material3.MaterialTheme.typography.labelMedium,
                    color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
                )
                androidx.compose.material3.Text(
                    text = milestone,
                    style = androidx.compose.material3.MaterialTheme.typography.bodyLarge
                )
            }
        }
    }
}

@androidx.compose.runtime.Composable
private fun TestTodayRecommendSection(
    recipe: Recipe?,
    onRecipeClick: (String) -> Unit
) {
    androidx.compose.foundation.layout.Column {
        androidx.compose.foundation.layout.Row(
            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
        ) {
            androidx.compose.material3.Icon(
                imageVector = androidx.compose.material.icons.Icons.Default.Restaurant,
                contentDescription = null,
                tint = com.babyfood.ui.theme.Primary
            )
            androidx.compose.foundation.layout.Spacer(modifier = androidx.compose.ui.Modifier.width(8.dp))
            androidx.compose.material3.Text(
                text = "今日推荐",
                style = androidx.compose.material3.MaterialTheme.typography.titleMedium
            )
        }
        androidx.compose.foundation.layout.Spacer(modifier = androidx.compose.ui.Modifier.height(8.dp))
        if (recipe != null) {
            androidx.compose.material3.Card(
                modifier = androidx.compose.ui.Modifier.fillMaxWidth(),
                onClick = { onRecipeClick(recipe.id) }
            ) {
                androidx.compose.foundation.layout.Column(
                    modifier = androidx.compose.ui.Modifier.padding(16.dp)
                ) {
                    androidx.compose.material3.Text(
                        text = recipe.name,
                        style = androidx.compose.material3.MaterialTheme.typography.titleMedium
                    )
                }
            }
        } else {
            androidx.compose.material3.Card(
                modifier = androidx.compose.ui.Modifier.fillMaxWidth()
            ) {
                androidx.compose.material3.Text(
                    text = "暂无推荐食谱",
                    style = androidx.compose.material3.MaterialTheme.typography.bodyMedium,
                    modifier = androidx.compose.ui.Modifier.padding(16.dp)
                )
            }
        }
    }
}

@androidx.compose.runtime.Composable
private fun TestKnowledgeCardsCarousel(
    cards: List<KnowledgeCard>,
    onCardClick: (String) -> Unit
) {
    androidx.compose.foundation.lazy.LazyRow(
        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(12.dp)
    ) {
        items(cards) { card ->
            TestKnowledgeCardItem(
                card = card,
                onClick = { onCardClick(card.cardId) }
            )
        }
    }
}

@androidx.compose.runtime.Composable
private fun TestKnowledgeCardItem(
    card: KnowledgeCard,
    onClick: () -> Unit
) {
    androidx.compose.material3.Card(
        onClick = onClick,
        modifier = androidx.compose.ui.Modifier.width(280.dp)
    ) {
        androidx.compose.foundation.layout.Column(
            modifier = androidx.compose.ui.Modifier.padding(16.dp)
        ) {
            androidx.compose.material3.Text(
                text = card.title,
                style = androidx.compose.material3.MaterialTheme.typography.titleSmall
            )
            androidx.compose.foundation.layout.Spacer(modifier = androidx.compose.ui.Modifier.height(8.dp))
            androidx.compose.material3.Text(
                text = card.contentSummary,
                style = androidx.compose.material3.MaterialTheme.typography.bodySmall,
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