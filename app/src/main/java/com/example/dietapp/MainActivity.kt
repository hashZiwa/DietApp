package com.example.dietapp

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.lifecycle.lifecycleScope
import com.example.dietapp.ui.analysis.MealAnalysisRoute
import com.example.dietapp.ui.analysis.MealAnalysisViewModel
import com.example.dietapp.ui.input.MealInputRoute
import com.example.dietapp.ui.input.MealInputViewModel
import com.example.dietapp.ui.meals.MealListRoute
import com.example.dietapp.ui.meals.MealListViewModel
import com.example.dietapp.ui.navigation.DietApp
import com.example.dietapp.ui.theme.DietAppTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val mealInputViewModel: MealInputViewModel by viewModels {
        MealInputViewModel.factory((application as DietApplication).container.foodRepository)
    }

    private val mealListViewModel: MealListViewModel by viewModels {
        MealListViewModel.factory((application as DietApplication).container.mealRepository)
    }

    private val mealAnalysisViewModel: MealAnalysisViewModel by viewModels {
        MealAnalysisViewModel.factory((application as DietApplication).container.mealRepository)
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
                                lifecycleScope.launch {
                                    val container = (application as DietApplication).container
                                    container.mealRepository.addMealDraft(draft)
                                    Toast.makeText(
                                        this@MainActivity,
                                        "${draft.mealType.label} 기록이 저장되었습니다!",
                                        Toast.LENGTH_SHORT,
                                    ).show()
                                }
                            },
                            modifier = contentModifier,
                        )
                    },
                    mealListContent = { contentModifier ->
                        MealListRoute(
                            viewModel = mealListViewModel,
                            modifier = contentModifier,
                        )
                    },
                    mealAnalysisContent = { contentModifier ->
                        MealAnalysisRoute(
                            viewModel = mealAnalysisViewModel,
                            modifier = contentModifier,
                        )
                    },
                )
            }
        }
    }
}
