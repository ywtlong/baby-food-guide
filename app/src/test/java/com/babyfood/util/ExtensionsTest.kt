package com.babyfood.util

import androidx.compose.ui.graphics.Color
import com.babyfood.util.toAllergenRiskColor
import com.babyfood.util.toAllergenRiskTextColor
import com.babyfood.util.toDisplayName
import com.babyfood.util.toDisplayNutrition
import com.babyfood.util.toTextureColor
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Extensions 单元测试
 * 测试扩展函数的各种场景
 */
class ExtensionsTest {

    // ==================== toDisplayName 测试 ====================

    @Test
    fun `toDisplayName should return 泥糊 for T1`() {
        // When
        val result = "T1".toDisplayName()

        // Then
        assertEquals("泥糊", result)
    }

    @Test
    fun `toDisplayName should return 碎末 for T2`() {
        // When
        val result = "T2".toDisplayName()

        // Then
        assertEquals("碎末", result)
    }

    @Test
    fun `toDisplayName should return 小颗粒 for T3`() {
        // When
        val result = "T3".toDisplayName()

        // Then
        assertEquals("小颗粒", result)
    }

    @Test
    fun `toDisplayName should return 大颗粒 for T4`() {
        // When
        val result = "T4".toDisplayName()

        // Then
        assertEquals("大颗粒", result)
    }

    @Test
    fun `toDisplayName should return 块状 for T5`() {
        // When
        val result = "T5".toDisplayName()

        // Then
        assertEquals("块状", result)
    }

    @Test
    fun `toDisplayName should return original string for unknown texture`() {
        // When
        val result = "T6".toDisplayName()

        // Then
        assertEquals("T6", result)
    }

    @Test
    fun `toDisplayName should return original string for empty string`() {
        // When
        val result = "".toDisplayName()

        // Then
        assertEquals("", result)
    }

    @Test
    fun `toDisplayName should return original string for random text`() {
        // When
        val result = "random".toDisplayName()

        // Then
        assertEquals("random", result)
    }

    // ==================== toAllergenRiskColor 测试 ====================

    @Test
    fun `toAllergenRiskColor should return green for none risk`() {
        // When
        val result = "none".toAllergenRiskColor()

        // Then
        assertEquals(Color(0xFFE8F5E9), result)
    }

    @Test
    fun `toAllergenRiskColor should return yellow for low risk`() {
        // When
        val result = "low".toAllergenRiskColor()

        // Then
        assertEquals(Color(0xFFFFF9C4), result)
    }

    @Test
    fun `toAllergenRiskColor should return orange for medium risk`() {
        // When
        val result = "medium".toAllergenRiskColor()

        // Then
        assertEquals(Color(0xFFFFE0B2), result)
    }

    @Test
    fun `toAllergenRiskColor should return red for high risk`() {
        // When
        val result = "high".toAllergenRiskColor()

        // Then
        assertEquals(Color(0xFFFFCDD2), result)
    }

    @Test
    fun `toAllergenRiskColor should be case insensitive for none`() {
        // When
        val result = "NONE".toAllergenRiskColor()

        // Then
        assertEquals(Color(0xFFE8F5E9), result)
    }

    @Test
    fun `toAllergenRiskColor should be case insensitive for low`() {
        // When
        val result = "LOW".toAllergenRiskColor()

        // Then
        assertEquals(Color(0xFFFFF9C4), result)
    }

    @Test
    fun `toAllergenRiskColor should be case insensitive for medium`() {
        // When
        val result = "MEDIUM".toAllergenRiskColor()

        // Then
        assertEquals(Color(0xFFFFE0B2), result)
    }

    @Test
    fun `toAllergenRiskColor should be case insensitive for high`() {
        // When
        val result = "HIGH".toAllergenRiskColor()

        // Then
        assertEquals(Color(0xFFFFCDD2), result)
    }

    @Test
    fun `toAllergenRiskColor should return transparent for unknown risk`() {
        // When
        val result = "unknown".toAllergenRiskColor()

        // Then
        assertEquals(Color.Transparent, result)
    }

    @Test
    fun `toAllergenRiskColor should return transparent for empty string`() {
        // When
        val result = "".toAllergenRiskColor()

        // Then
        assertEquals(Color.Transparent, result)
    }

    // ==================== toAllergenRiskTextColor 测试 ====================

    @Test
    fun `toAllergenRiskTextColor should return dark green for none risk`() {
        // When
        val result = "none".toAllergenRiskTextColor()

        // Then
        assertEquals(Color(0xFF4CAF50), result)
    }

    @Test
    fun `toAllergenRiskTextColor should return dark yellow for low risk`() {
        // When
        val result = "low".toAllergenRiskTextColor()

        // Then
        assertEquals(Color(0xFFFBC02D), result)
    }

    @Test
    fun `toAllergenRiskTextColor should return orange for medium risk`() {
        // When
        val result = "medium".toAllergenRiskTextColor()

        // Then
        assertEquals(Color(0xFFFF9800), result)
    }

    @Test
    fun `toAllergenRiskTextColor should return red for high risk`() {
        // When
        val result = "high".toAllergenRiskTextColor()

        // Then
        assertEquals(Color(0xFFF44336), result)
    }

    @Test
    fun `toAllergenRiskTextColor should be case insensitive for none`() {
        // When
        val result = "NONE".toAllergenRiskTextColor()

        // Then
        assertEquals(Color(0xFF4CAF50), result)
    }

    @Test
    fun `toAllergenRiskTextColor should be case insensitive for low`() {
        // When
        val result = "LOW".toAllergenRiskTextColor()

        // Then
        assertEquals(Color(0xFFFBC02D), result)
    }

    @Test
    fun `toAllergenRiskTextColor should be case insensitive for medium`() {
        // When
        val result = "MEDIUM".toAllergenRiskTextColor()

        // Then
        assertEquals(Color(0xFFFF9800), result)
    }

    @Test
    fun `toAllergenRiskTextColor should be case insensitive for high`() {
        // When
        val result = "HIGH".toAllergenRiskTextColor()

        // Then
        assertEquals(Color(0xFFF44336), result)
    }

    @Test
    fun `toAllergenRiskTextColor should return gray for unknown risk`() {
        // When
        val result = "unknown".toAllergenRiskTextColor()

        // Then
        assertEquals(Color.Gray, result)
    }

    @Test
    fun `toAllergenRiskTextColor should return gray for empty string`() {
        // When
        val result = "".toAllergenRiskTextColor()

        // Then
        assertEquals(Color.Gray, result)
    }

    // ==================== toTextureColor 测试 ====================

    @Test
    fun `toTextureColor should return correct color for T1`() {
        // When
        val result = "T1".toTextureColor()

        // Then
        assertEquals(Color(0xFF81D4FA), result)
    }

    @Test
    fun `toTextureColor should return correct color for T2`() {
        // When
        val result = "T2".toTextureColor()

        // Then
        assertEquals(Color(0xFF4FC3F7), result)
    }

    @Test
    fun `toTextureColor should return correct color for T3`() {
        // When
        val result = "T3".toTextureColor()

        // Then
        assertEquals(Color(0xFF29B6F6), result)
    }

    @Test
    fun `toTextureColor should return correct color for T4`() {
        // When
        val result = "T4".toTextureColor()

        // Then
        assertEquals(Color(0xFF03A9F4), result)
    }

    @Test
    fun `toTextureColor should return correct color for T5`() {
        // When
        val result = "T5".toTextureColor()

        // Then
        assertEquals(Color(0xFF0288D1), result)
    }

    @Test
    fun `toTextureColor should return gray for unknown texture`() {
        // When
        val result = "T6".toTextureColor()

        // Then
        assertEquals(Color.Gray, result)
    }

    @Test
    fun `toTextureColor should return gray for empty string`() {
        // When
        val result = "".toTextureColor()

        // Then
        assertEquals(Color.Gray, result)
    }

    @Test
    fun `toTextureColor should return gray for random text`() {
        // When
        val result = "random".toTextureColor()

        // Then
        assertEquals(Color.Gray, result)
    }

    // ==================== toDisplayNutrition 测试 ====================

    @Test
    fun `toDisplayNutrition should return mg for small values`() {
        // When
        val result = 500f.toDisplayNutrition()

        // Then
        assertEquals("500.0mg", result)
    }

    @Test
    fun `toDisplayNutrition should return g for values greater than or equal to 1000`() {
        // When
        val result = 1500f.toDisplayNutrition()

        // Then
        assertEquals("1.5g", result)
    }

    @Test
    fun `toDisplayNutrition should return g for exactly 1000`() {
        // When
        val result = 1000f.toDisplayNutrition()

        // Then
        assertEquals("1.0g", result)
    }

    @Test
    fun `toDisplayNutrition should handle zero`() {
        // When
        val result = 0f.toDisplayNutrition()

        // Then
        assertEquals("0.0mg", result)
    }

    @Test
    fun `toDisplayNutrition should handle small decimal values`() {
        // When
        val result = 0.5f.toDisplayNutrition()

        // Then
        assertEquals("0.5mg", result)
    }

    @Test
    fun `toDisplayNutrition should handle large values`() {
        // When
        val result = 5000f.toDisplayNutrition()

        // Then
        assertEquals("5.0g", result)
    }

    @Test
    fun `toDisplayNutrition should handle values just below 1000`() {
        // When
        val result = 999.9f.toDisplayNutrition()

        // Then
        assertEquals("999.9mg", result)
    }

    @Test
    fun `toDisplayNutrition should handle values just above 1000`() {
        // When
        val result = 1000.1f.toDisplayNutrition()

        // Then
        assertEquals("1.0g", result)
    }

    @Test
    fun `toDisplayNutrition should format with one decimal place`() {
        // When
        val result = 1234.56f.toDisplayNutrition()

        // Then
        assertEquals("1.2g", result)
    }

    // ==================== 边界情况测试 ====================

    @Test
    fun `toAllergenRiskColor should handle mixed case`() {
        // When
        val result = "NoNe".toAllergenRiskColor()

        // Then
        assertEquals(Color(0xFFE8F5E9), result)
    }

    @Test
    fun `toAllergenRiskTextColor should handle mixed case`() {
        // When
        val result = "LoW".toAllergenRiskTextColor()

        // Then
        assertEquals(Color(0xFFFBC02D), result)
    }

    @Test
    fun `toDisplayName should handle lowercase input`() {
        // When
        val result = "t1".toDisplayName()

        // Then
        assertEquals("t1", result) // 小写不匹配，返回原值
    }

    @Test
    fun `toTextureColor should be case sensitive`() {
        // When
        val result = "t1".toTextureColor()

        // Then
        assertEquals(Color.Gray, result) // 小写不匹配，返回灰色
    }
}