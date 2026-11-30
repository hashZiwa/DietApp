"""식약처 식품영양성분 DB(음식) 엑셀에서 앱에 넣을 음식 약 120개를 뽑아 CSV로 저장한다.

사용법:
    pip install openpyxl
    python tools/food_db/select_foods.py <식약처 음식DB.xlsx> app/src/main/assets/foods.csv

선정 기준:
    1. 에너지(kcal), 탄수화물, 단백질, 지방 4개 값이 모두 기록되어 있을 것
    2. 영양성분 기준량이 100g일 것 (앱은 섭취량을 g으로 입력받음)
    3. 업체명이 "해당없음"인 일반 음식일 것 (프랜차이즈 메뉴 제외)
    4. 식품기원이 "가정식(분석 함량)" 또는 "외식(분석함량)"일 것 (실측값)
    5. 아래 SELECTED 목록에 있는 일상 음식일 것
       같은 이름이 둘 이상이면 가정식 > 외식 순으로 하나만 고른다.

한 끼 섭취량 제안(servings):
    DB의 "1인(회)분량 참고량" 열은 모두 비어 있어서, 분석에 쓴 1인분 시료 무게인 "식품중량"을 쓴다.
    1. 기본값(1인분) = 고른 행의 식품중량
    2. 같은 대표식품명의 다른 분석 행(가정식·외식) 식품중량까지 보아 범위가 넓으면(최대/최소 ≥ 1.3)
       "적게 / 1인분 / 많이"를 함께 제안한다. 1인분의 0.5~2배를 벗어나는 값은 다른 음식으로 보고 뺀다.
    3. 식품중량이 100g(분석 기준량을 그대로 적은 것으로 보임)이거나 비어 있는 음식은
       SERVING_OVERRIDES에 직접 정한 값을 쓰고, 근거를 serving_note에 남긴다.
"""

import csv
import sys

import openpyxl

# (DB 식품명, 앱 분류) — 학생 식당·일상 식사에서 자주 먹는 음식 위주
SELECTED = [
    # 밥류
    ("쌀밥", "밥"), ("현미밥", "밥"), ("잡곡밥", "밥"), ("보리밥", "밥"), ("콩밥_검정콩", "밥"),
    ("카레라이스", "밥"), ("오므라이스", "밥"), ("비빔밥", "밥"), ("볶음밥_김치", "밥"),
    ("볶음밥_새우", "밥"), ("덮밥_돼지고기(제육)", "밥"), ("덮밥_불고기", "밥"), ("덮밥_닭고기", "밥"),
    ("자장밥", "밥"), ("김밥", "밥"), ("김밥_참치", "밥"), ("삼각김밥_참치마요네즈", "밥"),
    ("초밥_유부초밥", "밥"),
    # 죽
    ("호박죽", "죽"), ("전복죽", "죽"),
    # 국·탕
    ("미역국_소고기", "국"), ("콩나물국", "국"), ("된장국_시금치", "국"), ("된장국_배추", "국"),
    ("북어국", "국"), ("어묵국(어묵탕)", "국"), ("김치국_콩나물", "국"), ("달걀국", "국"),
    ("무국_소고기", "국"), ("육개장", "국"), ("설렁탕", "국"), ("갈비탕", "국"), ("삼계탕", "국"),
    # 찌개
    ("김치찌개_돼지고기", "찌개"), ("김치찌개_참치", "찌개"), ("된장찌개_두부", "찌개"),
    ("순두부찌개_김치", "찌개"), ("부대찌개", "찌개"), ("청국장찌개", "찌개"), ("콩비지찌개", "찌개"),
    ("감자탕", "찌개"),
    # 면·만두
    ("라면", "면"), ("자장면", "면"), ("짬뽕", "면"), ("칼국수", "면"), ("국수_잔치국수", "면"),
    ("국수_비빔국수", "면"), ("냉면_물냉면", "면"), ("냉면_비빔냉면", "면"), ("우동_일식", "면"),
    ("쫄면", "면"), ("스파게티_토마토소스", "면"), ("스파게티_크림소스", "면"), ("떡국", "면"),
    ("떡만두국", "면"), ("만두_고기만두", "면"), ("만두_군만두", "면"),
    # 볶음
    ("돼지고기볶음(제육볶음)", "볶음"), ("오징어볶음", "볶음"), ("어묵볶음", "볶음"), ("멸치볶음", "볶음"),
    ("감자볶음", "볶음"), ("애호박볶음", "볶음"), ("소시지볶음", "볶음"), ("김치볶음", "볶음"),
    ("떡볶이", "볶음"), ("잡채", "볶음"), ("마파두부", "볶음"), ("닭볶음(닭갈비)", "볶음"),
    # 구이
    ("고등어구이_석쇠", "구이"), ("삼치구이", "구이"), ("조기구이", "구이"), ("소불고기", "구이"),
    ("삼겹살구이", "구이"), ("떡갈비", "구이"), ("함박스테이크", "구이"), ("김구이_조미김", "구이"),
    # 튀김
    ("돈가스", "튀김"), ("치킨가스", "튀김"), ("생선까스", "튀김"), ("닭튀김", "튀김"),
    ("닭튀김_양념", "튀김"), ("감자튀김", "튀김"), ("김말이튀김", "튀김"),
    # 조림
    ("장조림_소고기", "조림"), ("두부조림", "조림"), ("감자조림", "조림"), ("고등어조림", "조림"),
    ("어묵조림", "조림"), ("콩조림(콩자반)", "조림"),
    # 전·부침
    ("달걀말이", "전"), ("달걀부침(달걀후라이)", "전"), ("김치전", "전"), ("감자전", "전"),
    ("완자전_소고기", "전"),
    # 찜
    ("달걀찜_달걀만", "찜"), ("닭찜", "찜"), ("순대", "찜"), ("족발", "찜"),
    # 나물·무침·샐러드
    ("시금치나물", "나물"), ("콩나물무침", "나물"), ("숙주나물", "나물"), ("고사리나물무침", "나물"),
    ("무생채", "나물"), ("오이생채", "나물"), ("샐러드_채소", "나물"), ("샐러드_감자", "나물"),
    # 김치·절임
    ("배추김치", "김치"), ("깍두기", "김치"), ("단무지", "김치"),
    # 빵·떡
    ("식빵", "빵"), ("베이글", "빵"), ("햄버거", "빵"), ("피자_치즈피자", "빵"),
    ("샌드위치_햄_달걀", "빵"), ("소보로빵", "빵"), ("도넛_링도넛", "빵"), ("가래떡", "빵"),
    # 음료
    ("커피_아메리카노", "음료"), ("커피_카페라떼", "음료"), ("식혜", "음료"), ("미숫가루", "음료"),
    # 기타
    ("달걀_삶은것", "기타"), ("고구마_찐고구마", "기타"), ("감자_찐감자", "기타"),
]

# 식품중량이 100g이거나 비어 있어 1인분으로 보기 어려운 음식: (제안 목록, 근거)
# 제안 목록은 "이름:g" — 앱에서 섭취량 칩으로 보여준다.
SERVING_OVERRIDES = {
    "쌀밥": ("반 공기:105|한 공기:210|곱빼기:300", "추정: 밥 한 공기 210g"),
    "식빵": ("1장:35|2장:70|3장:105", "추정: 식빵 1장 약 35g"),
    "커피_아메리카노": ("작은 잔:355|보통 잔:473|큰 잔:591", "식약처 DB 프랜차이즈 커피 행에 많은 용량(355·473·591)"),
    "커피_카페라떼": ("작은 잔:355|보통 잔:473|큰 잔:591", "식약처 DB 프랜차이즈 커피 행에 많은 용량(355·473·591)"),
    "달걀_삶은것": ("1개:50|2개:100|3개:150", "추정: 달걀 1개 약 50g"),
    "배추김치": ("적게:25|1인분:40|많이:60", "추정: 반찬 1회 약 40g"),
    "돈가스": ("1인분:200|많이:300", "식약처 DB 같은 음식 외식 분석 행 200~319g"),
    "달걀말이": ("적게:30|1인분:60|많이:100", "추정: 반찬 1회"),
    "달걀찜_달걀만": ("적게:100|1인분:150", "식약처 DB 같은 음식 행 100~150g"),
    "감자볶음": ("적게:30|1인분:50|많이:80", "추정: 반찬 1회 약 50g"),
    "김치볶음": ("적게:30|1인분:50|많이:80", "추정: 반찬 1회 약 50g"),
    "장조림_소고기": ("적게:30|1인분:50|많이:80", "식약처 DB 같은 음식 행 50g"),
    "고등어조림": ("1토막:100|2토막:200", "추정: 1토막 약 100g"),
    "도넛_링도넛": ("1개:70|2개:140", "식약처 DB 같은 음식 행 70g"),
    "가래떡": ("적게:50|1인분:100|많이:150", "추정"),
    "김말이튀김": ("2개:50|4개:100|6개:150", "추정: 1개 약 25g (DB 식품중량 없음)"),
}

ALLOWED_ORIGINS = ("가정식(분석 함량)", "외식(분석함량)")

COL_CODE, COL_NAME, COL_ORIGIN, COL_BASIS = "식품코드", "식품명", "식품기원명", "영양성분함량기준량"
COL_KCAL, COL_CARB, COL_PROT, COL_FAT = "에너지(kcal)", "탄수화물(g)", "단백질(g)", "지방(g)"
COL_MAKER, COL_REF_DATE = "업체명", "데이터기준일자"
COL_REP, COL_WEIGHT = "대표식품명", "식품중량"


def to_float(v):
    try:
        return float(v)
    except (TypeError, ValueError):
        return None


def grams(v):
    """'400g' -> 400.0, 그 밖(ml, 빈 값)은 None"""
    v = str(v or "").strip()
    return to_float(v[:-1]) if v.endswith("g") else None


def fmt(g):
    return f"{g:g}"


def suggest_servings(base, others):
    """식품중량 기본값과 같은 대표식품의 다른 행 중량으로 제안 목록을 만든다."""
    near = [g for g in others if g != 100 and base * 0.5 <= g <= base * 2]  # 100g은 기준량일 수 있어 뺀다
    lo, hi = min(near + [base]), max(near + [base])
    if hi / lo < 1.3:
        return f"1인분:{fmt(base)}", "식약처 DB 1인분 중량"
    parts = []
    if lo < base:
        parts.append(f"적게:{fmt(lo)}")
    parts.append(f"1인분:{fmt(base)}")
    if hi > base:
        parts.append(f"많이:{fmt(hi)}")
    return "|".join(parts), f"식약처 DB 1인분 중량 (같은 음식 {fmt(lo)}~{fmt(hi)}g)"


def main(xlsx_path, out_path):
    ws = openpyxl.load_workbook(xlsx_path, read_only=True).worksheets[0]
    rows = ws.iter_rows(values_only=True)
    header = list(next(rows))
    idx = {name: header.index(name) for name in (
        COL_CODE, COL_NAME, COL_ORIGIN, COL_BASIS, COL_KCAL, COL_CARB, COL_PROT, COL_FAT,
        COL_MAKER, COL_REF_DATE, COL_REP, COL_WEIGHT)}

    wanted = {name for name, _ in SELECTED}
    found = {}  # 식품명 -> 행
    weights_by_rep = {}  # 대표식품명 -> 분석 행들의 식품중량(g)
    for r in rows:
        if r[idx[COL_MAKER]] == "해당없음" and r[idx[COL_ORIGIN]] in ALLOWED_ORIGINS:
            g = grams(r[idx[COL_WEIGHT]])
            if g:
                weights_by_rep.setdefault(r[idx[COL_REP]], []).append(g)
        name = r[idx[COL_NAME]]
        if name not in wanted:
            continue
        if r[idx[COL_ORIGIN]] not in ALLOWED_ORIGINS or r[idx[COL_BASIS]] != "100g":
            continue
        if r[idx[COL_MAKER]] != "해당없음":
            continue
        if any(to_float(r[idx[c]]) is None for c in (COL_KCAL, COL_CARB, COL_PROT, COL_FAT)):
            continue
        prev = found.get(name)
        # 가정식(분석)을 외식(분석)보다 우선
        if prev is None or (prev[idx[COL_ORIGIN]] != ALLOWED_ORIGINS[0]
                            and r[idx[COL_ORIGIN]] == ALLOWED_ORIGINS[0]):
            found[name] = r

    missing = [n for n, _ in SELECTED if n not in found]
    if missing:
        sys.exit(f"조건에 맞는 행을 찾지 못함: {missing}")

    with open(out_path, "w", encoding="utf-8", newline="") as f:
        w = csv.writer(f, lineterminator="\n")
        w.writerow(["id", "name", "category", "kcal", "carbs", "protein", "fat", "source_code", "source_origin",
                    "servings", "serving_note"])
        for i, (name, category) in enumerate(SELECTED, start=1):
            r = found[name]
            base = grams(r[idx[COL_WEIGHT]])
            if name in SERVING_OVERRIDES:
                servings, note = SERVING_OVERRIDES[name]
            elif base is None or base == 100:
                sys.exit(f"{name}: 식품중량({r[idx[COL_WEIGHT]]})을 1인분으로 쓰기 어려움 → SERVING_OVERRIDES에 추가")
            else:
                servings, note = suggest_servings(base, weights_by_rep.get(r[idx[COL_REP]], []))
            w.writerow([
                i, name, category,
                *(f"{to_float(r[idx[c]]):g}" for c in (COL_KCAL, COL_CARB, COL_PROT, COL_FAT)),
                r[idx[COL_CODE]], r[idx[COL_ORIGIN]], servings, note,
            ])

    ref_dates = {str(found[n][idx[COL_REF_DATE]])[:10] for n in found}
    print(f"{len(SELECTED)}개 음식을 {out_path}에 저장함 (데이터기준일자: {', '.join(sorted(ref_dates))})")


if __name__ == "__main__":
    if len(sys.argv) != 3:
        sys.exit(__doc__)
    main(sys.argv[1], sys.argv[2])
