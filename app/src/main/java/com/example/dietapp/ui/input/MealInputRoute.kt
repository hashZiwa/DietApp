package com.example.dietapp.ui.input

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier

/** [MealInputViewModel]을 [MealInputScreen]에 연결한다. 저장 결과는 [onSaved]로 넘긴다. */
@Composable
fun MealInputRoute(
    viewModel: MealInputViewModel,
    onSaved: (MealDraft) -> Unit,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                is MealInputEvent.Saved -> onSaved(event.draft)
            }
        }
    }

    val actions = remember(viewModel) {
        MealInputActions(
            onDateChange = viewModel::onDateChange,
            onTimeChange = viewModel::onTimeChange,
            onMealTypeChange = viewModel::onMealTypeChange,
            onPhotoChange = viewModel::onPhotoChange,
            onQueryChange = viewModel::onQueryChange,
            onSelectFood = viewModel::onSelectFood,
            onGramsChange = viewModel::onGramsChange,
            onAddItem = viewModel::onAddItem,
            onRemoveItem = viewModel::onRemoveItem,
            onSave = viewModel::onSave,
        )
    }

    MealInputScreen(state = state, actions = actions, modifier = modifier)
}
