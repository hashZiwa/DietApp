package com.example.dietapp.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.dietapp.domain.Nutrition
import com.example.dietapp.ui.theme.CarbsColor
import com.example.dietapp.ui.theme.FatColor
import com.example.dietapp.ui.theme.ProteinColor

/**
 * 열량과 탄·단·지를 보여주는 카드. 입력 화면의 합계와 상세 화면에서 함께 쓸 수 있다.
 * 막대는 3대 영양소 열량 비율(4·4·9 kcal/g)이다.
 */
@Composable
fun NutritionSummaryCard(
    title: String,
    nutrition: Nutrition,
    modifier: Modifier = Modifier,
    testTagPrefix: String = "nutrition",
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(
                title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
            )
            Text(
                NutritionFormat.kcal(nutrition.kcal),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.testTag("${testTagPrefix}_kcal"),
            )
            Spacer(Modifier.height(12.dp))
            MacroRatioBar(nutrition)
            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                MacroValue("탄수화물", nutrition.carbs, CarbsColor, Modifier.testTag("${testTagPrefix}_carbs"))
                MacroValue("단백질", nutrition.protein, ProteinColor, Modifier.testTag("${testTagPrefix}_protein"))
                MacroValue("지방", nutrition.fat, FatColor, Modifier.testTag("${testTagPrefix}_fat"))
            }
        }
    }
}

/** 한 줄로 짧게 보여주는 영양소 요약. 예: "탄 12.3g · 단 4g · 지 2.1g" */
@Composable
fun MacroInline(nutrition: Nutrition, modifier: Modifier = Modifier) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        MacroDotText("탄", nutrition.carbs, CarbsColor)
        Spacer(Modifier.width(10.dp))
        MacroDotText("단", nutrition.protein, ProteinColor)
        Spacer(Modifier.width(10.dp))
        MacroDotText("지", nutrition.fat, FatColor)
    }
}

@Composable
private fun MacroDotText(label: String, grams: Double, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(8.dp).clip(CircleShape).background(color))
        Spacer(Modifier.width(4.dp))
        Text("$label ${NutritionFormat.grams(grams)}", style = MaterialTheme.typography.bodySmall)
    }
}

/** 탄·단·지가 3대 영양소 열량(4·4·9 kcal/g)에서 차지하는 비율 막대. 섭취량이 0이면 빈 막대. */
@Composable
fun MacroRatioBar(nutrition: Nutrition, modifier: Modifier = Modifier) {
    val (c, p, f) = nutrition.macroEnergyRatio
    Row(
        modifier
            .fillMaxWidth()
            .height(10.dp)
            .clip(RoundedCornerShape(5.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant),
    ) {
        listOf(c to CarbsColor, p to ProteinColor, f to FatColor).forEach { (ratio, color) ->
            if (ratio > 0.0) Box(Modifier.weight(ratio.toFloat()).fillMaxHeight().background(color))
        }
    }
}

@Composable
private fun MacroValue(label: String, grams: Double, color: Color, modifier: Modifier = Modifier) {
    Column(modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(8.dp).clip(CircleShape).background(color))
            Spacer(Modifier.width(6.dp))
            Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSecondaryContainer)
        }
        Text(
            NutritionFormat.grams(grams),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
        )
    }
}
