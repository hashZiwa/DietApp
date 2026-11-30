package com.example.dietapp.data.meal

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.dietapp.data.food.Food
import com.example.dietapp.data.meal.db.DietDatabase
import com.example.dietapp.domain.model.MealType
import com.example.dietapp.ui.input.MealDraft
import com.example.dietapp.ui.input.MealItemInput
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDateTime

/** 실제 Room DB(메모리 모드)에 저장하고 다시 읽어 오는지 확인한다. */
@RunWith(AndroidJUnit4::class)
class RoomMealRepositoryTest {

    private lateinit var db: DietDatabase
    private lateinit var repository: RoomMealRepository

    private val rice = Food(1, "쌀밥", "밥", kcal = 152.0, carbs = 33.4, protein = 2.7, fat = 0.3, sourceCode = "T", sourceOrigin = "테스트")
    private val stew = Food(2, "김치찌개_돼지고기", "찌개", kcal = 68.0, carbs = 3.2, protein = 5.6, fat = 3.8, sourceCode = "T", sourceOrigin = "테스트")

    @Before
    fun setUp() {
        db = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext(), DietDatabase::class.java).build()
        repository = RoomMealRepository(db.mealDao(), persistPhoto = { "file:///copied/${it.hashCode()}.jpg" })
    }

    @After
    fun tearDown() = db.close()

    private fun draft(at: LocalDateTime, type: MealType, photo: String? = null) = MealDraft(
        eatenAt = at,
        mealType = type,
        photoUri = photo,
        items = listOf(MealItemInput(1, rice, 210.0), MealItemInput(2, stew, 250.0)),
    )

    @Test
    fun addMealDraft_savesMealWithItemsInOrder() = runBlocking {
        val saved = repository.addMealDraft(draft(LocalDateTime.of(2026, 11, 28, 12, 30), MealType.LUNCH))

        val meals = repository.getAllMeals().first()
        assertEquals(1, meals.size)
        assertEquals(saved, meals.first())
        assertEquals(listOf("쌀밥", "김치찌개 (돼지고기)"), meals.first().items.map { it.name })
        // 152 × 2.1 + 68 × 2.5 = 319.2 + 170 = 489.2
        assertEquals(489.2, meals.first().totalKcal!!, 0.001)
    }

    @Test
    fun getAllMeals_returnsLatestFirst() = runBlocking {
        repository.addMealDraft(draft(LocalDateTime.of(2026, 11, 27, 8, 0), MealType.BREAKFAST))
        repository.addMealDraft(draft(LocalDateTime.of(2026, 11, 28, 19, 0), MealType.DINNER))
        repository.addMealDraft(draft(LocalDateTime.of(2026, 11, 28, 12, 0), MealType.LUNCH))

        val types = repository.getAllMeals().first().map { it.mealType }
        assertEquals(listOf(MealType.DINNER, MealType.LUNCH, MealType.BREAKFAST), types)
    }

    @Test
    fun addMealDraft_storesCopiedPhotoUri() = runBlocking {
        val saved = repository.addMealDraft(draft(LocalDateTime.of(2026, 11, 28, 12, 0), MealType.LUNCH, photo = "content://picker/1"))

        val stored = repository.getMealById(saved.id).first()!!
        assertTrue(stored.photoUri!!.startsWith("file:///copied/"))
    }

    @Test
    fun saveMeal_sameId_replacesItems() = runBlocking {
        val saved = repository.addMealDraft(draft(LocalDateTime.of(2026, 11, 28, 12, 0), MealType.LUNCH))
        repository.saveMeal(saved.copy(items = saved.items.take(1)))

        val meals = repository.getAllMeals().first()
        assertEquals(1, meals.size)
        assertEquals(listOf("쌀밥"), meals.first().items.map { it.name })
    }

    @Test
    fun getMealById_unknownId_returnsNull() = runBlocking {
        assertNull(repository.getMealById("nope").first())
    }
}
