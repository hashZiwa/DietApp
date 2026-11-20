package com.example.dietapp.data.food

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class CsvFoodRepositoryTest {

    private val csv = """
        id,name,category,kcal,carbs,protein,fat,source_code,source_origin
        3,배추김치,김치,38,6.49,1.98,0.43,D3,가정식
        1,김치찌개_돼지고기,찌개,45,1.04,4.25,2.71,D1,가정식
        2,볶음밥_김치,밥,167,15.74,5.32,9.18,D2,가정식
        4,쌀밥,밥,166,37.33,3.36,0.32,D4,외식
    """.trimIndent()

    private fun repository(text: String = csv, onOpen: () -> Unit = {}) =
        CsvFoodRepository(
            openCsv = { onOpen(); text.byteInputStream(Charsets.UTF_8) },
            ioDispatcher = Dispatchers.Unconfined,
        )

    @Test
    fun `전체 목록은 id 순으로 정렬된다`() = runBlocking {
        assertEquals(listOf(1, 2, 3, 4), repository().getAll().map { it.id })
    }

    @Test
    fun `id로 음식을 찾고, 없는 id는 null이다`() = runBlocking {
        val repo = repository()
        assertEquals("쌀밥", repo.getById(4)?.name)
        assertNull(repo.getById(999))
    }

    @Test
    fun `검색은 이름이 검색어로 시작하는 음식을 먼저 보여준다`() = runBlocking {
        val result = repository().search("김치").map { it.name }
        // 김치찌개(시작) → 배추김치, 볶음밥_김치(포함, id 순)
        assertEquals(listOf("김치찌개_돼지고기", "볶음밥_김치", "배추김치"), result)
    }

    @Test
    fun `검색할 때 공백과 밑줄은 무시하고, 빈 검색어는 결과가 없다`() = runBlocking {
        val repo = repository()
        assertEquals(listOf("김치찌개_돼지고기"), repo.search("찌개 돼지").map { it.name })
        assertEquals(listOf("볶음밥_김치"), repo.search("볶음밥김치").map { it.name })
        assertTrue(repo.search("   ").isEmpty())
        assertEquals(1, repo.search("김치", limit = 1).size)
    }

    @Test
    fun `자음 하나만 입력해도 자모 단위로 찾고, 시작하는 음식이 먼저 온다`() = runBlocking {
        // "ㄱ"으로 시작: 김치찌개 / 중간에 ㄱ 포함: 볶음밥_김치, 배추김치 (쌀밥에는 ㄱ이 없음)
        assertEquals(
            listOf("김치찌개_돼지고기", "볶음밥_김치", "배추김치"),
            repository().search("ㄱ").map { it.name },
        )
        assertEquals(listOf("쌀밥"), repository().search("ㅆㅂ").map { it.name })
    }

    @Test
    fun `CSV는 처음 한 번만 읽는다`() = runBlocking {
        var opened = 0
        val repo = repository(onOpen = { opened++ })
        repo.getAll(); repo.getById(1); repo.search("밥")
        assertEquals(1, opened)
    }

    @Test
    fun `표시 이름은 세부 종류를 괄호로 묶는다`() {
        fun food(name: String) = Food(1, name, "", 0.0, 0.0, 0.0, 0.0, "", "")
        assertEquals("쌀밥", food("쌀밥").displayName)
        assertEquals("김치찌개 (돼지고기)", food("김치찌개_돼지고기").displayName)
        assertEquals("샌드위치 (햄, 달걀)", food("샌드위치_햄_달걀").displayName)
    }

    /** 앱에 실제로 들어가는 assets/foods.csv가 올바른지 확인한다. */
    @Test
    fun `실제 foods_csv는 약 120개 음식이 오류 없이 읽힌다`() = runBlocking {
        val file = File("src/main/assets/foods.csv")
        val foods = CsvFoodRepository(openCsv = { file.inputStream() }, ioDispatcher = Dispatchers.Unconfined).getAll()

        assertTrue("음식 수: ${foods.size}", foods.size in 100..150)
        assertEquals(foods.size, foods.map { it.name }.toSet().size)
        // 열량이 탄단지 환산값(4/4/9)과 크게 어긋나지 않아야 한다.
        foods.forEach { f ->
            val estimated = 4 * f.carbs + 4 * f.protein + 9 * f.fat
            assertTrue("${f.name}: ${f.kcal} vs $estimated", kotlin.math.abs(estimated - f.kcal) <= maxOf(2.0, f.kcal * 0.1))
        }
        // 모든 음식에 근거가 있는 한 끼 섭취량 제안이 1~3개 있어야 한다.
        foods.forEach { f ->
            assertTrue("${f.name}: ${f.servings}", f.servings.size in 1..3 && f.servingNote.isNotBlank())
        }
        assertEquals(listOf(105.0, 210.0, 300.0), foods.first { it.name == "쌀밥" }.servings.map { it.grams })
    }
}
