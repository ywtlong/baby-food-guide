package com.babyfood.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.babyfood.util.toAllergenRiskColor
import com.babyfood.util.toAllergenRiskTextColor

@Composable
fun AllergenRiskBadge(
    risk: String,
    modifier: Modifier = Modifier
) {
    val backgroundColor = risk.toAllergenRiskColor()
    val textColor = risk.toAllergenRiskTextColor()
    val text = when (risk.lowercase()) {
        "none" -> "无风险"
        "low" -> "低风险"
        "medium" -> "中风险"
        "high" -> "高风险"
        else -> risk
    }

    Box(
        modifier = modifier
            .background(
                color = backgroundColor,
                shape = RoundedCornerShape(4.dp)
            )
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = textColor
        )
    }
}
