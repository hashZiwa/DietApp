package com.example.dietapp

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.espresso.Espresso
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

        // 화면은 한 번만 띄우고, 선택 상태는 Compose 상태로 들고 있어 클릭하면 바로 상세로 바뀐다.
        var selectedMealId by mutableStateOf<String?>(null)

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

        // 2. 식사 카드를 클릭하면 상세 화면으로 바뀐다
        composeTestRule.onNodeWithTag("meal_card_test_meal_1").performClick()
        composeTestRule.waitForIdle()

        // 3. 상세 화면 및 영양소 누락 항목('정보 없음') 표시 확인
        //    '정보 없음'은 합계와 음식 항목 양쪽에 나올 수 있어 첫 번째 노드로 확인한다.
        composeTestRule.onNodeWithTag("meal_detail_screen").assertIsDisplayed()
        composeTestRule.onNodeWithText("100g당 기준").assertIsDisplayed()
        composeTestRule.onAllNodesWithText("정보 없음").onFirst().assertIsDisplayed()

        // 4. 뒤로 가기 버튼을 누르면 목록으로 돌아온다
        composeTestRule.onNodeWithTag("btn_back").assertIsDisplayed().performClick()
        composeTestRule.onNodeWithTag("meal_list_screen").assertIsDisplayed()
    }

    @Test
    fun mealDetail_systemBack_returnsToMealList() {
        val meal = MealRecord(
            id = "back_meal",
            eatenAt = LocalDateTime.of(2026, 11, 28, 12, 0),
            mealType = MealType.LUNCH,
            items = listOf(MealItemRecord(name = "쌀밥", grams = 210.0, kcalPerBasis = 166.0)),
        )
        var selectedMealId by mutableStateOf<String?>("back_meal")

        composeTestRule.setContent {
            DietAppTheme {
                MealListScreen(
                    state = MealListUiState(isLoading = false, meals = listOf(meal), selectedMealId = selectedMealId),
                    onMealClick = { selectedMealId = it },
                    onDismissDetail = { selectedMealId = null },
                )
            }
        }
        composeTestRule.onNodeWithTag("meal_detail_screen").assertIsDisplayed()

        // 기기 뒤로 가기 → 앱이 닫히거나 메인으로 가지 않고 식사 목록으로 돌아온다
        Espresso.pressBack()
        composeTestRule.onNodeWithTag("meal_list_screen").assertIsDisplayed()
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
