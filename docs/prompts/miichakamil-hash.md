# AI 프롬프트 로그 — @miichakamil-hash

> 담당: **식사 보여주기** + **식사 분석하기**
> 사용 도구: Android Studio AI Agent
> 팀원별 주요 프롬프트 목록은 [README의 팀원별 vibe coding 사용 목록](../../README.md#팀원별-vibe-coding-사용-목록)에도 정리되어 있습니다.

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

## 2. 2026-11-27 · Android Studio AI Agent · 식사 분석하기 (기간별 칼로리 및 끼니별 영양소 분석) 구현

**프롬프트**
> 분석 화면에서는 최근 1달, 최근 1주일, 최근 하루 동안 기록한 식사의 총 열량을 kcal단위로 보여주고, 집계 시작일과 종료일을 함께 표시해줘. 기간 기준은 오늘을 포함한 최근 30일을 사용하고, 같은 기간의 기록을 조식, 중식, 석식, 간식 및 음료로 묶어 각 종류의 열량과 탄수화물 단백질 지방 합계를 비교할 수 있게 해줘. 기록이 없는 기간은 빈상태를 표시해줘.

**결과 / 메모**
- `PeriodSummary`, `MealTypeAnalysis`, `MealAnalysisResult` 분석 데이터 모델 생성
- `MealAnalysisCalculator` 도메인 로직 구현 (오늘 포함 1일, 7일, 30일 기간계산, 시작일~종료일, 끼니별 열량 및 탄·단·지 합계 계산)
- `MealAnalysisUiState`, `MealAnalysisViewModel`, `MealAnalysisScreen` 구현 (기간별 총 열량 카드, 최근 1달 끼니 종류별 영양소 비교 카드, 빈 상태 뷰)
- `DietApp.kt` 식사 분석 탭 연결 및 `MainActivity.kt` `MealAnalysisViewModel` 주입
- `MealAnalysisCalculatorTest` 단위 테스트 4개 및 `MealAnalysisUiTest` Compose UI 테스트 작성 완료 (전체 51개 단위 테스트 통과)

## 3. 2026-11-27 · Android Studio AI Agent · 코루틴 및 Flow 기반 식사 조회/분석 실시간 상태 갱신 리팩토링

**프롬프트**
> kotlin 코루틴을 저장된 식사 조회와 화면 상태 갱신에 실제로 사용해줘. Android ViewModel을 쓰는 프로젝트라면 viewModelScope를 사용하고, 저장소가 Flow를 제공하면 새 식사 기록이 목록과 분석에 반영되도록 연결해줘.

**결과 / 메모**
- `MealListViewModel` 및 `MealAnalysisViewModel`에서 `viewModelScope`와 `SharingStarted.WhileSubscribed(5000)` 기반 `stateIn` / `combine` / `map` 리액티브 코루틴 파이프라인 리팩토링
- `MealRepository`의 `getAllMeals()` `Flow` 스트림 변화 발생 시, 목록 화면과 분석 화면이 실시간으로 동시에 갱신되도록 보장
- `MainActivity`에서 `lifecycleScope.launch`를 활용한 식사 저장 기능 검증

## 4. 2026-11-27 · Android Studio AI Agent · 단위 테스트 및 UI 테스트 검증

**프롬프트**
> 단위 테스트로 날짜별 총열량·끼니 수, 섭취량 환산, 최근 1달 집계 경계, 끼니 종류별 영양소 합계를 확인해줘. UI 테스트로 목록에서 상세로 이동하는 흐름, 분석 탭에서 집계 결과를 보는 흐름, 기록이 없을 때의 화면을 확인해줘.

**결과 / 메모**
- 단위 테스트 검증 항목 확정:
  - 날짜별 총열량 및 끼니 수, 그룹화 및 최신순 정렬 (`MealRecordTest.kt`)
  - 섭취량 환산 공식 (100g당 기준, 실제 섭취량 기준, null '정보 없음' 처리)
  - 최근 1달 (오늘 포함 30일) 집계 경계 및 30일 초과 데이터 제외 (`MealAnalysisCalculatorTest.kt`)
  - 조식·중식·석식·간식/음료 끼니 종류별 열량 및 탄·단·지 합계 계산
- Compose UI 테스트 검증 항목 확정:
  - 목록 카드 클릭 ➔ 상세 화면 이동 ➔ 영양 정보 및 뒤로 가기 (`MealListUiTest.kt`)
  - 식사 기록 비어있을 때 빈 화면 렌더링 (`MealListUiTest.kt`)
  - 분석 탭 기간별 총 열량 카드, 집계 범위, 끼니별 카카오/열량 카드 렌더링 (`MealAnalysisUiTest.kt`)
  - 식사 기록 없을 때 분석 탭 빈 화면 렌더링 (`MealAnalysisUiTest.kt`)
