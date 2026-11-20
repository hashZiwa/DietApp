package com.example.dietapp

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.dietapp.ui.components.NutritionFormat
import com.example.dietapp.ui.input.MealInputRoute
import com.example.dietapp.ui.input.MealInputViewModel
import com.example.dietapp.ui.navigation.DietApp
import com.example.dietapp.ui.theme.DietAppTheme

class MainActivity : ComponentActivity() {

    private val mealInputViewModel: MealInputViewModel by viewModels {
        MealInputViewModel.factory((application as DietApplication).container.foodRepository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DietAppTheme {
                DietApp(
                    mealInputContent = { contentModifier ->
                        MealInputRoute(
                            viewModel = mealInputViewModel,
                            onSaved = { draft ->
                                // TODO: 식사 저장소(Room)가 생기면 여기서 저장한다. 지금은 입력 결과만 확인한다.
                                Toast.makeText(
                                    this,
                                    "${draft.mealType.label} · 음식 ${draft.items.size}개 · ${NutritionFormat.kcal(draft.totalNutrition.kcal)} (저장 기능 준비 중)",
                                    Toast.LENGTH_LONG,
                                ).show()
                            },
                            modifier = contentModifier,
                        )
                    },
                )
            }
        }
    }
}
