package com.babyfood.navigation

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object Recipe : Screen("recipe")
    object RecipeDetail : Screen("recipe/{recipeId}") {
        fun createRoute(recipeId: String) = "recipe/$recipeId"
    }
    object Query : Screen("query")
    object IngredientDetail : Screen("ingredient/{ingredientId}") {
        fun createRoute(ingredientId: String) = "ingredient/$ingredientId"
    }
    object Record : Screen("record")
    object AddRecord : Screen("record/add")
    object Profile : Screen("profile")
    object Settings : Screen("settings")
}
