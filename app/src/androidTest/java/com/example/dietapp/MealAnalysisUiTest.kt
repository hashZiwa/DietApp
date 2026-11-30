package com.example.dietapp

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import com.example.dietapp.domain.analysis.MealAnalysisCalculator
import com.example.dietapp.domain.model.MealItemRecord
import com.example.dietapp.domain.model.MealRecord
import com.example.dietapp.domain.model.MealType
import com.example.dietapp.domain.model.NutritionBasis
import com.example.dietapp.ui.analysis.MealAnalysisScreen
import com.example.dietapp.ui.analysis.MealAnalysisUiState
import com.example.dietapp.ui.theme.DietAppTheme
import org.junit.Rule
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

class MealAnalysisUiTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val today = LocalDate.of(2026, 11, 27)

    @Test
    fun mealAnalysisScreen_displaysPeriodSummariesAndMealTypeBreakdown() {
        val sampleMeal = MealRecord(
            eatenAt = LocalDateTime.of(today, LocalTime.of(12, 30)),
            mealType = MealType.LUNCH,
            items = listOf(
                MealItemRecord(
                    name = "돈까스",
                    grams = 100.0,
                    basis = NutritionBasis.PER_100G,
                    kcalPerBasis = 550.0,
                    carbsPerBasis = 45.0,
                    proteinPerBasis = 25.0,
                    fatPerBasis = 20.0,
                ),
            ),
        )

        val result = MealAnalysisCalculator.calculate(listOf(sampleMeal), today = today)

        composeTestRule.setContent {
            DietAppTheme {
                MealAnalysisScreen(
                    state = MealAnalysisUiState(
                        isLoading = false,
                        result = result,
                    ),
                )
            }
        }

        // 1. 화면 및 제목 표시 확인
        composeTestRule.onNodeWithTag("meal_analysis_screen").assertIsDisplayed()
        composeTestRule.onNodeWithText("식사 분석").assertIsDisplayed()

        // 2. 기간별 카드가 표시되는지 확인
        composeTestRule.onNodeWithTag("card_period_day1").assertIsDisplayed()
        composeTestRule.onNodeWithTag("card_period_days7").assertIsDisplayed()
        composeTestRule.onNodeWithTag("card_period_days30").assertIsDisplayed()

        // 3. 최근 1달 끼니 종류별 카드(중식) 표시 확인
        composeTestRule.onNodeWithTag("meal_type_card_lunch").assertIsDisplayed()
        //    '550 kcal'은 기간별 카드에도 나오므로, 중식 카드 안의 글자로 범위를 좁힌다.
        composeTestRule
            .onNode(hasText("550 kcal") and hasAnyAncestor(hasTestTag("meal_type_card_lunch")))
            .assertIsDisplayed()

        // 4. 끼니 카드 안에 탄·단·지 비율 게이지가 보인다
        composeTestRule.onNodeWithTag("macro_bar_lunch").assertIsDisplayed()
    }

    @Test
    fun mealAnalysisScreen_displaysEmptyStateWhenNoData() {
        val emptyResult = MealAnalysisCalculator.calculate(emptyList(), today = today)

        composeTestRule.setContent {
            DietAppTheme {
                MealAnalysisScreen(
                    state = MealAnalysisUiState(
                        isLoading = false,
                        result = emptyResult,
                    ),
                )
            }
        }

        // 데이터가 없을 때 안내 문구 노출 확인
        composeTestRule.onNodeWithText("최근 30일간 기록된 식사가 없습니다").assertIsDisplayed()
    }
}
