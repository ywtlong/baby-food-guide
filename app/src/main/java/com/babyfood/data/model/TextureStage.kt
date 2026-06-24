package com.babyfood.data.model

data class TextureStage(
    val stageId: String,
    val stageName: String,
    val stageNameEn: String,
    val monthRange: String,
    val monthRangeEn: String,
    val particleSizeMm: String,
    val softnessDesc: String,
    val judgmentMethod: String,
    val exampleFoods: List<String>,
    val prepMethods: List<String>,
    val progressionCriteria: List<String>,
    val commonMistakes: List<String>,
    val sourceRating: String,
    val sourceRefs: List<String>
) {
    val imagePath: String
        get() = "images/texture/${stageId}_reference.png"
    
    val imagePathWebp: String
        get() = "images/texture/${stageId}_reference.webp"
    
    val monthRangeInt: IntRange
        get() {
            val parts = monthRange.split("-")
            return if (parts.size == 2) {
                IntRange(parts[0].replace("月龄", "").toInt(), parts[1].replace("月龄", "").toInt())
            } else {
                IntRange(6, 36)
            }
        }
}