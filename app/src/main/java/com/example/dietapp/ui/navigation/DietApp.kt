package com.example.dietapp.ui.navigation

import android.os.SystemClock
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import com.example.dietapp.ui.components.UnderDevelopmentScreen
import com.example.dietapp.ui.home.HomeFeature
import com.example.dietapp.ui.home.HomeScreen

/**
 * 입장 화면에 보이는 기능 목록.
 * 팀원 화면이 완성되면 해당 항목의 inDevelopment를 false로 바꾼다.
 */
private val homeFeatures = listOf(
    HomeFeature(tab = AppTab.INPUT, description = "먹은 음식과 섭취량 기록하기"),
    HomeFeature(tab = AppTab.MEALS, description = "기록한 식사를 날짜별로 보기", inDevelopment = true),
    HomeFeature(tab = AppTab.ANALYSIS, description = "최근 1달 영양 균형 분석하기", inDevelopment = true),
)

/** 두 번째 뒤로 가기가 이 시간(ms) 안에 눌려야 앱이 종료된다. */
private const val EXIT_CONFIRM_WINDOW_MS = 2_000L

/**
 * 입장 화면에서 뒤로 가기를 한 번 누르면 안내 메시지만 띄우고,
 * [EXIT_CONFIRM_WINDOW_MS] 안에 한 번 더 누르면 앱을 종료한다.
 */
@Composable
private fun PressBackTwiceToExit() {
    val context = LocalContext.current
    val activity = LocalActivity.current
    var lastBackPressedAt by remember { mutableLongStateOf(0L) }
    var exitToast by remember { mutableStateOf<Toast?>(null) }

    BackHandler {
        val now = SystemClock.elapsedRealtime()
        if (now - lastBackPressedAt < EXIT_CONFIRM_WINDOW_MS) {
            exitToast?.cancel()
            activity?.finish()
        } else {
            lastBackPressedAt = now
            exitToast = Toast.makeText(context, "한 번 더 누르면 앱이 종료됩니다", Toast.LENGTH_SHORT)
                .also { it.show() }
        }
    }
}

/**
 * 앱 최상위 화면.
 *
 * 처음에는 하단 탭 없는 입장 화면([HomeScreen])을 보여주고, 기능을 고르면 그 탭이 선택된 탭 화면으로 들어간다.
 * 탭 화면에서 뒤로 가기를 누르면 입장 화면으로 돌아온다.
 *
 * @param mealInputContent 식사 입력 탭 내용. 받은 Modifier(탭 바 여백)를 그대로 적용해야 한다.
 */
@Composable
fun DietApp(
    mealInputContent: @Composable (Modifier) -> Unit,
    modifier: Modifier = Modifier,
) {
    // null이면 입장 화면, 아니면 그 탭이 선택된 탭 화면.
    var selectedTab by rememberSaveable { mutableStateOf<AppTab?>(null) }
    val tabStateHolder = rememberSaveableStateHolder()

    BackHandler(enabled = selectedTab != null) { selectedTab = null }

    val currentTab = selectedTab
    if (currentTab == null) {
        PressBackTwiceToExit()
        HomeScreen(
            features = homeFeatures,
            onFeatureClick = { selectedTab = it },
            modifier = modifier,
        )
        return
    }

    Scaffold(
        modifier = modifier,
        bottomBar = {
            NavigationBar {
                AppTab.entries.forEach { tab ->
                    NavigationBarItem(
                        selected = tab == currentTab,
                        onClick = { selectedTab = tab },
                        icon = { Icon(painterResource(tab.iconRes), contentDescription = null) },
                        label = { Text(tab.label) },
                        modifier = Modifier.testTag(tab.testTag),
                    )
                }
            }
        },
    ) { innerPadding ->
        // 탭 바와 시스템 바 여백은 여기서 처리했으므로, 안쪽 화면이 같은 여백을 또 넣지 않게 소비 처리한다.
        val contentModifier = Modifier
            .padding(innerPadding)
            .consumeWindowInsets(innerPadding)

        // 탭을 오가거나 입장 화면에 다녀와도 각 탭의 입력 값·스크롤 위치가 유지되게 한다.
        tabStateHolder.SaveableStateProvider(currentTab.name) {
            when (currentTab) {
                AppTab.INPUT -> mealInputContent(contentModifier)

                // TODO(@miichakamil-hash): 식사 목록 화면이 완성되면 여기에 연결한다.
                AppTab.MEALS -> UnderDevelopmentScreen(
                    title = AppTab.MEALS.label,
                    iconRes = AppTab.MEALS.iconRes,
                    plannedFeatures = listOf(
                        "식사 사진과 날짜 목록",
                        "식사 상세 내용과 영양소·열량",
                        "날짜별 열량과 끼니 수 요약",
                    ),
                    modifier = contentModifier,
                )

                // TODO(@miichakamil-hash): 식사 분석 화면이 완성되면 여기에 연결한다.
                AppTab.ANALYSIS -> UnderDevelopmentScreen(
                    title = AppTab.ANALYSIS.label,
                    iconRes = AppTab.ANALYSIS.iconRes,
                    plannedFeatures = listOf(
                        "최근 1달 칼로리 총량",
                        "조식·중식·석식·간식별 영양소 분석",
                    ),
                    modifier = contentModifier,
                )
            }
        }
    }
}
