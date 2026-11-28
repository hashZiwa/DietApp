package com.example.dietapp.data.meal

import com.example.dietapp.data.meal.db.MealDao
import com.example.dietapp.data.meal.db.toEntity
import com.example.dietapp.data.meal.db.toItemEntities
import com.example.dietapp.data.meal.db.toRecord
import com.example.dietapp.domain.model.MealRecord
import com.example.dietapp.domain.model.toMealRecord
import com.example.dietapp.ui.input.MealDraft
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * 식사 기록을 기기 안의 DB(Room)에 저장하는 저장소. 앱을 껐다 켜도 기록이 남는다.
 *
 * @param persistPhoto 사진 선택기에서 받은 URI를 앱 안의 파일로 복사하고, 그 파일의 URI를 돌려준다.
 *   선택기 URI는 앱을 다시 켜면 읽을 수 없게 될 수 있어서 저장할 때 복사해 둔다.
 */
class RoomMealRepository(
    private val dao: MealDao,
    private val persistPhoto: suspend (String) -> String = { it },
) : MealRepository {

    override fun getAllMeals(): Flow<List<MealRecord>> =
        dao.observeAll().map { rows -> rows.map { it.toRecord() } }

    override fun getMealById(id: String): Flow<MealRecord?> =
        dao.observeById(id).map { it?.toRecord() }

    override suspend fun saveMeal(meal: MealRecord) {
        dao.saveMealWithItems(meal.toEntity(), meal.toItemEntities())
    }

    override suspend fun addMealDraft(draft: MealDraft): MealRecord {
        val photo = draft.photoUri?.let { persistPhoto(it) }
        val record = draft.toMealRecord().copy(photoUri = photo)
        saveMeal(record)
        return record
    }
}
