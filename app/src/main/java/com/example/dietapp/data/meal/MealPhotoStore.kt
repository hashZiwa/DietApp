package com.example.dietapp.data.meal

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

/**
 * 식사 사진을 앱 전용 저장소(files/meal_photos)에 복사해 둔다.
 * 복사에 실패하면 원래 URI를 그대로 돌려준다. (그 경우 앱을 다시 켜면 사진이 안 보일 수 있다)
 */
class MealPhotoStore(context: Context) {
    private val appContext = context.applicationContext

    suspend fun persist(uri: String): String = withContext(Dispatchers.IO) {
        if (uri.startsWith("file:")) return@withContext uri // 이미 앱 안의 파일
        runCatching {
            val dir = File(appContext.filesDir, "meal_photos").apply { mkdirs() }
            val target = File(dir, "${UUID.randomUUID()}.jpg")
            val input = requireNotNull(appContext.contentResolver.openInputStream(Uri.parse(uri))) { "사진을 열 수 없음" }
            input.use { source -> target.outputStream().use { source.copyTo(it) } }
            Uri.fromFile(target).toString()
        }.getOrDefault(uri)
    }
}
