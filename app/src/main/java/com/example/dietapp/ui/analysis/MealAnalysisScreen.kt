package com.example.dietapp.ui.analysis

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.dietapp.R
import com.example.dietapp.domain.analysis.MealAnalysisResult
import com.example.dietapp.domain.analysis.MealTypeAnalysis
import com.example.dietapp.domain.analysis.PeriodSummary
import com.example.dietapp.domain.Nutrition
import com.example.dietapp.ui.components.MacroRatioBar
import com.example.dietapp.ui.components.NutritionFormat
import com.example.dietapp.ui.theme.CarbsColor
import com.example.dietapp.ui.theme.FatColor
import com.example.dietapp.ui.theme.ProteinColor
import java.time.format.DateTimeFormatter
import java.util.Locale

private val DATE_RANGE_FORMATTER = DateTimeFormatter.ofPattern("yyyy.MM.dd", Locale.KOREAN)

@Composable
fun MealAnalysisRoute(
    viewModel: MealAnalysisViewModel,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.state.collectAsState()
    MealAnalysisScreen(state = state, modifier = modifier)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MealAnalysisScreen(
    state: MealAnalysisUiState,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.fillMaxSize().testTag("meal_analysis_screen"),
        topBar = {
            TopAppBar(
                title = { Text("식사 분석", fontWeight = FontWeight.Bold) },
            )
        },
    ) { innerPadding ->
        Surface(
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            color = MaterialTheme.colorScheme.background,
        ) {
            when {
                state.isLoading -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(modifier = Modifier.testTag("analysis_loading"))
                    }
                }

                state.result == null || !state.hasData -> {
                    EmptyAnalysisView()
                }

                else -> {
                    MealAnalysisContent(result = state.result)
                }
            }
        }
    }
}

@Composable
private fun MealAnalysisContent(result: MealAnalysisResult) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        // 1. 기간별 총 열량 (최근 하루, 최근 1주일, 최근 1달)
        Text(
            text = "기간별 총 열량",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            PeriodSummaryCard(
                summary = result.day1Summary,
                modifier = Modifier.weight(1f).testTag("card_period_day1"),
            )
            PeriodSummaryCard(
                summary = result.days7Summary,
                modifier = Modifier.weight(1f).testTag("card_period_days7"),
            )
            PeriodSummaryCard(
                summary = result.days30Summary,
                modifier = Modifier.weight(1f).testTag("card_period_days30"),
            )
        }

        Spacer(Modifier.height(8.dp))

        // 2. 최근 30일 끼니 종류별 영양소 분석
        Text(
            text = "최근 1달 끼니 종류별 영양소 분석",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
        )

        result.mealTypeAnalyses.forEach { analysis ->
            MealTypeAnalysisCard(analysis = analysis)
        }
    }
}

@Composable
private fun PeriodSummaryCard(
    summary: PeriodSummary,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.Start,
        ) {
            Text(
                text = summary.period.label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )

            val rangeText = "${summary.startDate.format(DATE_RANGE_FORMATTER)} ~ ${summary.endDate.format(DATE_RANGE_FORMATTER)}"
            Text(
                text = rangeText,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f),
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = NutritionFormat.kcal(summary.totalKcal),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )

            Text(
                text = "${summary.mealCount}회 식사",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
            )
        }
    }
}

@Composable
private fun MealTypeAnalysisCard(analysis: MealTypeAnalysis) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("meal_type_card_${analysis.mealType.name.lowercase()}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.secondaryContainer,
                    ) {
                        Text(
                            text = analysis.mealType.label,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "${analysis.mealCount}회 기록",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                Text(
                    text = NutritionFormat.kcal(analysis.totalKcal),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                )
            }

            Spacer(Modifier.height(12.dp))

            // 탄·단·지 열량 비율 게이지 (입력·상세 화면의 합계 카드와 같은 막대)
            MacroRatioBar(
                nutrition = Nutrition(
                    kcal = analysis.totalKcal,
                    carbs = analysis.totalCarbs,
                    protein = analysis.totalProtein,
                    fat = analysis.totalFat,
                ),
                modifier = Modifier.testTag("macro_bar_${analysis.mealType.name.lowercase()}"),
            )

            Spacer(Modifier.height(12.dp))

            // 영양소 합계 (탄, 단, 지)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                MacroDetailValue("탄수화물", analysis.totalCarbs, CarbsColor)
                MacroDetailValue("단백질", analysis.totalProtein, ProteinColor)
                MacroDetailValue("지방", analysis.totalFat, FatColor)
            }
        }
    }
}

@Composable
private fun MacroDetailValue(label: String, grams: Double, color: Color) {
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(8.dp).clip(CircleShape).background(color))
            Spacer(Modifier.width(4.dp))
            Text(
                label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Text(
            NutritionFormat.grams(grams),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
private fun EmptyAnalysisView() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_tab_analysis),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.outline,
            modifier = Modifier.size(64.dp),
        )
        Spacer(Modifier.height(16.dp))
        Text(
            text = "최근 30일간 기록된 식사가 없습니다",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "'식사 입력' 탭에서 음식을 기록하면 영양 분석이 표시됩니다.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.outline,
        )
    }
}
