package com.babyfood.data.model

data class MonthlyGuidance(
    val monthGroup: String,
    val monthGroupEn: String,
    val keyMilestone: String,
    val feedingPrinciple: String,
    val recommendedTexture: String,
    val textureStageId: String,
    val textureDesc: String,
    val dailyMealsCount: Int,
    val dailyMealsNote: String,
    val milkFeedsCount: Int,
    val milkAmountMl: Int,
    val milkNote: String,
    val foodGroupsPriority: List<String>,
    val portionGuidance: String,
    val portionNote: String,
    val warningSigns: List<String>,
    val keyDo: List<String>,
    val keyDont: List<String>,
    val sourceRating: String,
    val sourceRefs: List<String>
) {
    val monthRange: IntRange
        get() {
            val parts = monthGroup.split("-")
            return if (parts.size == 2) {
                IntRange(parts[0].replace("月龄", "").toInt(), parts[1].replace("月龄", "").toInt())
            } else {
                IntRange(6, 36)
            }
        }
}