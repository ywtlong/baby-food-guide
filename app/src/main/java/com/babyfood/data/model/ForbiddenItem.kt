package com.babyfood.data.model

data class ForbiddenItem(
    val itemId: String,
    val itemName: String,
    val itemNameEn: String,
    val forbiddenAgeMaxMonth: Int,
    val forbiddenAgeNote: String,
    val reason: String,
    val riskType: String,
    val riskLevel: String,
    val severityDesc: String,
    val exceptionNote: String?,
    val relatedSymptoms: List<String>,
    val sourceRating: String,
    val sourceRefs: List<String>
) {
    val riskLevelColor: String
        get() = when (riskLevel) {
            "critical" -> "#FF0000"
            "high" -> "#FF6600"
            "medium" -> "#FFCC00"
            else -> "#00FF00"
        }
    
    val riskLevelText: String
        get() = when (riskLevel) {
            "critical" -> "严重"
            "high" -> "高风险"
            "medium" -> "中等风险"
            else -> "低风险"
        }
}