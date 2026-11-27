package com.example.dietapp

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.dietapp.domain.model.MealItemRecord
import com.example.dietapp.domain.model.MealRecord
import com.example.dietapp.domain.model.MealType
import com.example.dietapp.domain.model.NutritionBasis
import com.example.dietapp.ui.meals.MealListScreen
import com.example.dietapp.ui.meals.MealListUiState
import com.example.dietapp.ui.theme.DietAppTheme
import org.junit.Rule
import org.junit.Test
import java.time.LocalDateTime

class MealListUiTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun mealListScreen_displaysMealsAndNavigatesToDetail() {
        val sampleMeal = MealRecord(
            id = "test_meal_1",
            eatenAt = LocalDateTime.of(2026, 11, 25, 12, 30),
            mealType = MealType.LUNCH,
            photoUri = null,
            items = listOf(
                MealItemRecord(
                    id = "item_1",
                    name = "김치찌개",
                    grams = 200.0,
                    basis = NutritionBasis.PER_100G,
                    kcalPerBasis = 100.0,
                    carbsPerBasis = null, // 영양소 누락 ('정보 없음' 확인용)
                    proteinPerBasis = 8.0,
                    fatPerBasis = 4.0,
                ),
            ),
        )

        var selectedMealId: String? = null

        composeTestRule.setContent {
            DietAppTheme {
                MealListScreen(
                    state = MealListUiState(
                        isLoading = false,
                        meals = listOf(sampleMeal),
                        selectedMealId = selectedMealId,
                    ),
                    onMealClick = { selectedMealId = it },
                    onDismissDetail = { selectedMealId = null },
                )
            }
        }

        // 1. 식사 목록 화면에 식사 카드가 표시되는지 확인
        composeTestRule.onNodeWithTag("meal_list_screen").assertIsDisplayed()
        composeTestRule.onNodeWithText("김치찌개").assertIsDisplayed()
        composeTestRule.onNodeWithText("중식").assertIsDisplayed()

        // 2. 식사 카드를 클릭
        composeTestRule.onNodeWithTag("meal_card_test_meal_1").performClick()

        // 3. UI 재구성하여 상세 화면 노출
        composeTestRule.setContent {
            DietAppTheme {
                MealListScreen(
                    state = MealListUiState(
                        isLoading = false,
                        meals = listOf(sampleMeal),
                        selectedMealId = "test_meal_1",
                    ),
                    onMealClick = { selectedMealId = it },
                    onDismissDetail = { selectedMealId = null },
                )
            }
        }

        // 4. 상세 화면 및 영양소 누락 항목('정보 없음') 표시 확인
        composeTestRule.onNodeWithTag("meal_detail_screen").assertIsDisplayed()
        composeTestRule.onNodeWithText("100g당 기준").assertIsDisplayed()
        composeTestRule.onNodeWithText("정보 없음").assertIsDisplayed()

        // 5. 뒤로 가기 버튼 확인
        composeTestRule.onNodeWithTag("btn_back").assertIsDisplayed()
    }

    @Test
    fun mealListScreen_displaysEmptyStateWhenNoMeals() {
        composeTestRule.setContent {
            DietAppTheme {
                MealListScreen(
                    state = MealListUiState(
                        isLoading = false,
                        meals = emptyList(),
                        selectedMealId = null,
                    ),
                    onMealClick = {},
                    onDismissDetail = {},
                )
            }
        }

        // 식사 기록이 없을 때 빈 화면 안내 문구 노출 확인
        composeTestRule.onNodeWithText("기록된 식사가 없습니다").assertIsDisplayed()
    }
}
