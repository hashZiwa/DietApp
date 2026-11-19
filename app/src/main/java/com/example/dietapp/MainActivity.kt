package com.example.dietapp

import android.os.Bundle
import android.util.Log
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.dietapp.ui.theme.DietAppTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        logFoodDataLoaded()
        enableEdgeToEdge()
        setContent {
            DietAppTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Greeting(
                        name = "Android",
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }

    /** 음식 데이터가 정상적으로 읽히는지 logcat(태그 `DietApp`)으로 확인한다. 입력 화면이 생기면 지운다. */
    private fun logFoodDataLoaded() {
        val repository = (application as DietApplication).container.foodRepository
        lifecycleScope.launch {
            runCatching { repository.getAll() }
                .onSuccess { foods -> Log.i("DietApp", "음식 데이터 ${foods.size}개 로드됨 (첫 항목: ${foods.firstOrNull()?.displayName})") }
                .onFailure { e -> Log.e("DietApp", "음식 데이터 로드 실패", e) }
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    DietAppTheme {
        Greeting("Android")
    }
}