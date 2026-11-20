package com.example.dietapp.data.food

import com.example.dietapp.domain.HangulSearch
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.InputStream

/** 음식 영양 데이터 조회. 입력 화면의 음식 검색과 영양소 계산에서 쓴다. */
interface FoodRepository {
    /** 전체 음식 목록 (id 순) */
    suspend fun getAll(): List<Food>

    suspend fun getById(id: Int): Food?

    /**
     * 이름으로 음식을 찾는다. 한글 자모 단위로 비교하므로 "ㄱ", "기", "ㄱㅂ"으로도 "김밥"을 찾는다.
     * 공백과 `_`는 무시한다. ([HangulSearch])
     * 이름이 검색어로 **시작하는** 음식을 먼저, 그 다음 검색어를 **포함하는** 음식을 보여준다.
     * 검색어가 비어 있으면 빈 목록을 돌려준다.
     */
    suspend fun search(query: String, limit: Int = 20): List<Food>
}

/**
 * CSV에서 음식 데이터를 읽어 메모리에 들고 있는 저장소.
 *
 * 음식 데이터는 앱과 함께 배포되는 읽기 전용 데이터(125개)라서 Room 같은 DB에 넣지 않고,
 * 처음 조회할 때 한 번만 읽어 메모리에 둔다.
 *
 * @param openCsv CSV 내용을 여는 함수. 앱에서는 `assets/foods.csv`, 테스트에서는 문자열을 넘긴다.
 */
class CsvFoodRepository(
    private val openCsv: () -> InputStream,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : FoodRepository {

    private val mutex = Mutex()
    @Volatile private var cache: List<Food>? = null
    @Volatile private var byId: Map<Int, Food> = emptyMap()

    private suspend fun foods(): List<Food> {
        cache?.let { return it }
        return mutex.withLock {
            cache ?: withContext(ioDispatcher) {
                openCsv().bufferedReader(Charsets.UTF_8).use(FoodCsvParser::parse)
            }.sortedBy { it.id }.also { loaded ->
                byId = loaded.associateBy { it.id }
                cache = loaded
            }
        }
    }

    override suspend fun getAll(): List<Food> = foods()

    override suspend fun getById(id: Int): Food? {
        foods()
        return byId[id]
    }

    override suspend fun search(query: String, limit: Int): List<Food> {
        if (HangulSearch.normalize(query).isEmpty()) return emptyList()
        return foods()
            .mapNotNull { food -> HangulSearch.matchRank(food.name, query)?.let { rank -> rank to food } }
            .sortedBy { (rank, _) -> rank } // 정렬이 안정적이라 같은 순위 안에서는 id 순서가 유지된다.
            .map { (_, food) -> food }
            .take(limit)
    }

    companion object {
        const val ASSET_FILE = "foods.csv"
    }
}
