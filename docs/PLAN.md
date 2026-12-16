# 기능 계획

## 1. 장르 필터

랭킹 화면의 정렬 · 국가 · 시청처 필터 옆에 장르를 추가한다. 별도 페이지가 아니라 필터로 만든다(`?genre=action`).

### 작업

1. `lib/catalog.ts`에 `GENRES` 상수를 추가한다. `GenreKey` 타입은 이 상수에서 자동으로 나온다.
2. `parseHomeParams`에서 `genre`를 읽는다.
3. `listQueryKey`에 `genre`를 넣는다. 빠지면 SSR로 받은 데이터와 브라우저의 쿼리 키가 달라 같은 요청을 다시 보낸다.
4. `server/tmdb.ts`의 `fetchAnimePage`에서 `with_genres`를 `16,<장르 ID>`로 보낸다(`,` = AND, `|` = OR).
5. `Filters.tsx`에 장르 칩을 추가한다.
6. Spring 백엔드(`backend/`)의 `ListQuery` · `catalog`에도 같은 파라미터를 추가한다. 계약 테스트 fixture도 함께 갱신한다.

### 주의

- **TV와 영화의 장르 ID가 다르다.** 상수에 타입별 ID를 둔다. TV에는 로맨스 · 공포 장르가 없으니 TV를 볼 때는 그 칩을 숨긴다.

  ```ts
  export const GENRES = {
    action:  { label: "액션",   ids: { tv: "10759", movie: "28" } },
    fantasy: { label: "판타지", ids: { tv: "10765", movie: "14|878" } },
    comedy:  { label: "코미디", ids: { tv: "35",    movie: "35" } },
    drama:   { label: "드라마", ids: { tv: "18",    movie: "18" } },
    mystery: { label: "미스터리", ids: { tv: "9648", movie: "9648" } },
    romance: { label: "로맨스", ids: { tv: null,    movie: "10749" } },
  } satisfies Record<string, { label: string; ids: Record<MediaType, string | null> }>;
  ```

  ID는 구현 전에 TMDB `/genre/tv/list` · `/genre/movie/list`에서 다시 확인한다.
- **검색 모드**(`/search`)는 장르 조건을 받지 않는다. 검색어가 있으면 장르 필터를 숨긴다.
- **넷플릭스 오리지널 목록**은 discover가 아니라 미리 만든 목록이다. 장르로 거르려면 `netflixOriginals.ts`가 버리는 `genreIds`를 남겨야 한다.
- 이세계 · 스포츠 · 아이돌처럼 애니다운 분류는 TMDB 장르에 없다(키워드 `with_keywords`로 가능). 1차에서는 제외한다.

## 2. 2027년 예정작

아직 공개되지 않은, 2027년에 방영 · 개봉 예정인 작품 목록을 보여준다.

### 형태

랭킹의 정렬 옵션에 「예정작」을 추가하는 방식을 우선 검토한다(`?sort=upcoming`). 화면 · 쿼리 · SSR을 그대로 재사용할 수 있다. 행 모양(평점 · 투표 수 칸)이 맞지 않으면 `/upcoming` 페이지로 분리한다.

### 작업

1. `lib/catalog.ts`의 `SORTS`에 `upcoming`을 추가한다.
   - 조건: 공개일 `gte` 내일, `lte` 2027-12-31 (TV `first_air_date`, 영화 `primary_release_date`, `MEDIA[type].dateParam` 사용)
   - 정렬: `popularity.desc` (예정작은 평점 · 투표 수가 없다)
   - 화면 안 정렬(`compare`): 공개일이 빠른 순
2. 행에 평점 대신 공개 예정일(또는 "2027년 봄" 같은 표기)을 보여준다.
3. Spring 백엔드 `SortKey`에도 추가하고 계약 테스트를 갱신한다.
4. README 「주요 기능」에 추가한다.

### 주의

- **시청처 필터를 끄고 보내야 한다.** 지금 `providerParams`는 시청처를 고르지 않아도 전체 OTT 조건을 항상 붙인다. 공개 전 작품은 한국 시청처 정보가 없어서 그대로 두면 결과가 비어 버린다. 예정작일 때는 시청처 조건을 빼고 시청처 칩도 숨긴다.
- **`releasedParams`(공개일 ≤ 오늘)와 섞이면 안 된다.** 최신순 정렬에서 쓰는 조건이라 예정작 params에는 넣지 않는다.
- **새 시즌은 잡히지 않는다.** TV의 `first_air_date`는 1기 첫 방영일이라, 「○○ 2기」처럼 기존 작품의 2027년 새 시즌은 discover로 찾을 수 없다. 1차에서는 신작만 다루고, 새 시즌은 `/tv/on_the_air` · 시즌별 `air_date` 확인 같은 별도 방법으로 나중에 검토한다.
- **연도를 하드코딩하지 않는다.** 2027-12-31은 "다음 해 말"로 계산하거나 상수 한 곳에 둔다. 2027년 1월 1일 이후에는 "올해 남은 예정작"이 되니, 라벨을 「2027 예정작」처럼 연도가 보이게 둔다.
- 날짜가 연도만 정해진 작품은 TMDB에 12-31 같은 임시 날짜로 들어 있는 경우가 있다. 표기할 때 그대로 믿지 않는다.

## 순서

1. 장르 필터 (Next.js → Spring 백엔드)
2. 예정작 (같은 순서)

장르 필터에서 `catalog` 상수 → 쿼리 키 → 필터 UI → 백엔드로 이어지는 흐름을 한 번 만들어 두면, 예정작은 같은 흐름에 정렬 키 하나를 더하는 작업이 된다.
