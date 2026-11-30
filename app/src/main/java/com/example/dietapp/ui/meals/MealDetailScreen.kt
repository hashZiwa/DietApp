package com.example.dietapp.ui.meals

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.dietapp.R
import com.example.dietapp.domain.model.MealItemRecord
import com.example.dietapp.domain.model.MealRecord
import com.example.dietapp.ui.components.NutritionFormat
import com.example.dietapp.ui.theme.CarbsColor
import com.example.dietapp.ui.theme.FatColor
import com.example.dietapp.ui.theme.ProteinColor
import java.time.format.DateTimeFormatter
import java.util.Locale

private val DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy년 M월 d일 (E)", Locale.KOREAN)
private val TIME_FORMATTER = DateTimeFormatter.ofPattern("a h:mm", Locale.KOREAN)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MealDetailScreen(
    meal: MealRecord,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.testTag("meal_detail_screen"),
        topBar = {
            TopAppBar(
                title = { Text("식사 상세", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick, modifier = Modifier.testTag("btn_back")) {
                        Icon(painterResource(R.drawable.ic_arrow_back), contentDescription = "뒤로 가기")
                    }
                },
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // 식사 이미지 (사진이 없거나 불러오지 못하면 기본 이미지)
            MealPhoto(
                photoUri = meal.photoUri,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .testTag("detail_meal_photo"),
            )

            // 식사 기본 정보 (날짜, 시간, 끼니 종류)
            MealHeaderCard(meal)

            // 식사 합계 요약
            MealTotalSummaryCard(meal)

            // 저장된 음식 및 반찬 세부 목록
            Text(
                text = "음식 및 반찬 목록 (${meal.items.size}개)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )

            meal.items.forEachIndexed { index, item ->
                MealItemCard(item = item, index = index)
            }
        }
    }
}

@Composable
private fun MealHeaderCard(meal: MealRecord) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column {
                Text(
                    text = meal.eatenAt.format(DATE_FORMATTER),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = meal.eatenAt.format(TIME_FORMATTER),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.primaryContainer,
            ) {
                Text(
                    text = meal.mealType.label,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                )
            }
        }
    }
}

@Composable
private fun MealTotalSummaryCard(meal: MealRecord) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(
                "식사 합계 영양소",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
            )
            Spacer(Modifier.height(4.dp))
            val kcalText = meal.totalKcal?.let { NutritionFormat.kcal(it) } ?: "정보 없음"
            Text(
                kcalText,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.testTag("detail_total_kcal"),
            )

            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                MacroSummaryItem("탄수화물", meal.totalCarbs, CarbsColor)
                MacroSummaryItem("단백질", meal.totalProtein, ProteinColor)
                MacroSummaryItem("지방", meal.totalFat, FatColor)
            }
        }
    }
}

@Composable
private fun MacroSummaryItem(label: String, valueGrams: Double?, color: androidx.compose.ui.graphics.Color) {
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(8.dp).clip(RoundedCornerShape(4.dp)).background(color))
            Spacer(Modifier.width(6.dp))
            Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSecondaryContainer)
        }
        val text = valueGrams?.let { NutritionFormat.grams(it) } ?: "정보 없음"
        Text(
            text,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
        )
    }
}

@Composable
private fun MealItemCard(item: MealItemRecord, index: Int) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("detail_item_$index"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = item.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                Surface(
                    shape = RoundedCornerShape(4.dp),
                    color = MaterialTheme.colorScheme.outlineVariant,
                ) {
                    Text(
                        text = item.basis.label,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                    )
                }
            }

            Spacer(Modifier.height(4.dp))
            Text(
                text = "섭취량: ${NutritionFormat.grams(item.grams)}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(Modifier.height(12.dp))

            // 영양소 상세 항목 (누락 시 '정보 없음')
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                NutrientDetailText("열량", item.calculatedKcal?.let { NutritionFormat.kcal(it) })
                NutrientDetailText("탄수화물", item.calculatedCarbs?.let { NutritionFormat.grams(it) })
                NutrientDetailText("단백질", item.calculatedProtein?.let { NutritionFormat.grams(it) })
                NutrientDetailText("지방", item.calculatedFat?.let { NutritionFormat.grams(it) })
            }
        }
    }
}

@Composable
private fun NutrientDetailText(label: String, formattedValue: String?) {
    Column {
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            formattedValue ?: "정보 없음",
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (formattedValue != null) FontWeight.SemiBold else FontWeight.Normal,
            color = if (formattedValue != null) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.outline,
        )
    }
}
