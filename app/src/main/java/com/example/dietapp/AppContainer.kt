package com.example.dietapp

import android.content.Context
import com.example.dietapp.data.food.CsvFoodRepository
import com.example.dietapp.data.food.FoodRepository
import com.example.dietapp.data.meal.MealPhotoStore
import com.example.dietapp.data.meal.MealRepository
import com.example.dietapp.data.meal.RoomMealRepository
import com.example.dietapp.data.meal.db.DietDatabase

/**
 * 앱 전체에서 함께 쓰는 객체(저장소 등)를 만들어 두는 곳. (수동 의존성 주입)
 *
 * 화면이나 ViewModel에서는 `(application as DietApplication).container`로 꺼내 쓴다.
 * 테스트에서는 가짜 저장소를 직접 넘기면 된다.
 */
class AppContainer(context: Context) {
    private val appContext = context.applicationContext

    val foodRepository: FoodRepository by lazy {
        CsvFoodRepository(openCsv = { appContext.assets.open(CsvFoodRepository.ASSET_FILE) })
    }

    private val database: DietDatabase by lazy { DietDatabase.create(appContext) }

    /** 식사 기록은 기기 DB(Room)에 저장해서 앱을 다시 켜도 남는다. 사진은 앱 안으로 복사해 둔다. */
    val mealRepository: MealRepository by lazy {
        val photoStore = MealPhotoStore(appContext)
        RoomMealRepository(database.mealDao(), persistPhoto = photoStore::persist)
    }
}
