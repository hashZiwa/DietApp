package com.example.dietapp.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.dietapp.R
import com.example.dietapp.ui.navigation.AppTab
import com.example.dietapp.ui.theme.DietAppTheme

/** 입장 화면에서 고를 수 있는 기능 하나. */
data class HomeFeature(
    val tab: AppTab,
    val description: String,
    /** 아직 구현되지 않은 기능이면 "개발 중" 표시를 붙인다. */
    val inDevelopment: Boolean = false,
)

/**
 * 앱 입장 화면. 하단 탭 없이 앱 소개를 보여주고, 고른 기능의 탭으로 들어가게 한다.
 * 기능 화면들과 동등한 탭이 아니라 앱으로 들어가는 창구 역할만 한다.
 */
@Composable
fun HomeScreen(
    features: List<HomeFeature>,
    onFeatureClick: (AppTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    // 탭 화면과 달리 Scaffold가 없으므로 Surface로 테마 배경색과 기본 글자색을 직접 정한다.
    Surface(modifier = modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        HomeContent(features, onFeatureClick)
    }
}

@Composable
private fun HomeContent(
    features: List<HomeFeature>,
    onFeatureClick: (AppTab) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 24.dp)
            .testTag("home_screen"),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(56.dp))
        AppIntro()
        Spacer(Modifier.height(56.dp))

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            features.forEach { feature ->
                EntryCard(feature = feature, onClick = { onFeatureClick(feature.tab) })
            }
        }

        Spacer(Modifier.height(32.dp))
        Text(
            text = "영양 데이터 출처: 식품의약품안전처 식품영양성분 데이터베이스",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.outline,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun AppIntro() {
    Surface(
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.primaryContainer,
        modifier = Modifier.size(96.dp),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                painter = painterResource(R.drawable.ic_restaurant),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.size(48.dp),
            )
        }
    }
    Spacer(Modifier.height(24.dp))
    Text(
        text = "DietApp",
        style = MaterialTheme.typography.displaySmall,
        fontWeight = FontWeight.Bold,
    )
    Spacer(Modifier.height(8.dp))
    Text(
        text = "학생 식당 개인 식단 관리",
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.primary,
    )
    Spacer(Modifier.height(16.dp))
    Text(
        text = "매일 먹은 음식을 사진과 함께 기록하고,\n하루와 한 달의 열량·영양 균형을 확인해 보세요.",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
    )
}

@Composable
private fun EntryCard(feature: HomeFeature, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("home_card_${feature.tab.name.lowercase()}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                painter = painterResource(feature.tab.iconRes),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
            )
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = feature.tab.label,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                    )
                    if (feature.inDevelopment) {
                        Spacer(Modifier.width(8.dp))
                        InDevelopmentBadge()
                    }
                }
                Spacer(Modifier.height(2.dp))
                Text(
                    text = feature.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Icon(
                painter = painterResource(R.drawable.ic_chevron_right),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun InDevelopmentBadge() {
    Surface(
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.surfaceVariant,
    ) {
        Text(
            text = "개발 중",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeScreenPreview() {
    DietAppTheme {
        HomeScreen(
            features = listOf(
                HomeFeature(AppTab.INPUT, "먹은 음식과 섭취량 기록하기"),
                HomeFeature(AppTab.MEALS, "기록한 식사를 날짜별로 보기", inDevelopment = true),
                HomeFeature(AppTab.ANALYSIS, "최근 1달 영양 균형 분석하기", inDevelopment = true),
            ),
            onFeatureClick = {},
        )
    }
}
