package com.example.dietapp.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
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
import androidx.annotation.DrawableRes
import com.example.dietapp.R
import com.example.dietapp.ui.theme.DietAppTheme

/**
 * 아직 구현되지 않은 탭에 임시로 보여주는 화면.
 * 실제 화면이 완성되면 [com.example.dietapp.ui.navigation.DietApp]에서 이 화면 대신 그 화면을 연결한다.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UnderDevelopmentScreen(
    title: String,
    @DrawableRes iconRes: Int,
    plannedFeatures: List<String>,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.testTag("under_development"),
        // 식사 입력 화면 헤더와 같은 크기·굵기로 맞춘다.
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold) },
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = null,
                modifier = Modifier.size(56.dp),
                tint = MaterialTheme.colorScheme.outline,
            )
            Spacer(Modifier.height(16.dp))
            Text(
                text = "아직 개발 중이에요",
                style = MaterialTheme.typography.titleLarge,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "곧 이런 기능이 들어올 예정이에요.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(16.dp))
            plannedFeatures.forEach { feature ->
                Text(
                    text = "· $feature",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun UnderDevelopmentScreenPreview() {
    DietAppTheme {
        UnderDevelopmentScreen(
            title = "식사 분석",
            iconRes = R.drawable.ic_tab_analysis,
            plannedFeatures = listOf("최근 1달 칼로리 총량", "끼니 종류별 영양소 분석"),
        )
    }
}
