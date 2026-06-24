package com.babyfood.util

import androidx.compose.ui.graphics.Color

fun String.toDisplayName(): String {
    return when (this) {
        "T1" -> "泥糊"
        "T2" -> "碎末"
        "T3" -> "小颗粒"
        "T4" -> "大颗粒"
        "T5" -> "块状"
        else -> this
    }
}

fun String.toAllergenRiskColor(): Color {
    return when (this.lowercase()) {
        "none" -> Color(0xFFE8F5E9)
        "low" -> Color(0xFFFFF9C4)
        "medium" -> Color(0xFFFFE0B2)
        "high" -> Color(0xFFFFCDD2)
        else -> Color.Transparent
    }
}

fun String.toAllergenRiskTextColor(): Color {
    return when (this.lowercase()) {
        "none" -> Color(0xFF4CAF50)
        "low" -> Color(0xFFFBC02D)
        "medium" -> Color(0xFFFF9800)
        "high" -> Color(0xFFF44336)
        else -> Color.Gray
    }
}

fun String.toTextureColor(): Color {
    return when (this) {
        "T1" -> Color(0xFF81D4FA)
        "T2" -> Color(0xFF4FC3F7)
        "T3" -> Color(0xFF29B6F6)
        "T4" -> Color(0xFF03A9F4)
        "T5" -> Color(0xFF0288D1)
        else -> Color.Gray
    }
}

fun Float.toDisplayNutrition(): String {
    return when {
        this >= 1000 -> String.format("%.1f", this / 1000) + "g"
        else -> String.format("%.1f", this) + "mg"
    }
}
