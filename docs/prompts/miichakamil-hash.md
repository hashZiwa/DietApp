# AI 프롬프트 로그 — @miichakamil-hash

> 담당: **식사 보여주기** + **식사 분석하기**
> 사용 도구: Android Studio AI Agent
> 기록 형식은 [README의 AI 프롬프트 로그](../../README.md#ai-프롬프트-로그-배점-20점)를 따릅니다.

---

## 1. 2026-11-25 · Android Studio AI Agent · 식사 보여주기 (목록 및 상세 화면) 구현

**프롬프트**
> 식사 보여주기
> 식사 기록을 날짜별로 묶고, 최신 날짜와 최신 식사가 먼저 보이게 정렬해줘.
> 각 기록에서 사진과 식사 날짜를 확인할 수 있게 해줘. 사진이 없거나 불러오기에 실패하면 기본 이미지를 보여줘.
> 기록을 누르면 상세 화면으로 이동하게 해줘. 상세 화면에는 저장된 음식·반찬 이름, 섭취량(g), 항목별 열량 및 영양소, 해당 식사의 합계를 표시해줘.
> 저장된 값이 100g 기준이면 ‘100g당 값 × 섭취량(g) ÷ 100’으로 계산해줘. 이미 실제 섭취량 기준으로 저장된 값은 그대로 사용해줘. 영양소가 누락된 항목은 0으로 표시하지 말고 ‘정보 없음’으로 구분해줘.

**결과 / 메모**
- `NutritionBasis` 및 `MealRecord` / `MealItemRecord` 데이터 모델 정의 (100g당 기준, 실제 섭취량 기준, null 항목 '정보 없음' 처리)
- `MealRepository` 및 샘플 데이터가 포함된 `InMemoryMealRepository` 구현
- 사진이 없거나 로드할 수 없을 때 기본 이미지 플레이스홀더를 보여주는 `MealPhoto` 컴포넌트 구현
- 날짜별 그룹화 및 최신순 정렬 기능이 포함된 `MealListUiState`, `MealListViewModel`, `MealListScreen` 구현
- 음식별 섭취량, 계산 기준, 영양 성분 및 '정보 없음' 구별 표시가 적용된 `MealDetailScreen` 구현
- `DietApp.kt` 탭 연결 및 `MainActivity.kt` 식사 입력 연동
- 로직 및 UI 검증을 위한 단위 테스트(`MealRecordTest`) 4개 및 Compose UI 테스트(`MealListUiTest`) 작성 완료
