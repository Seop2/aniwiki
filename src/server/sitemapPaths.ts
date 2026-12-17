import "server-only";
import type { MediaType, SortKey } from "@/types";
import { SEEDS } from "@/data/seeds";
import { SORTS } from "@/lib/catalog";
import { detailPath } from "@/lib/paths";
import { discoverAnime, fetchAnimePage, mapLimit, REVALIDATE } from "./tmdb";

// [구분, 정렬, 페이지 수, 한국 OTT에 있는 작품만]
// 한국 OTT 목록은 사이트 랭킹과 같은 작품이고, 조건 없는 목록은 한국 OTT에 없어도 많이 찾는 작품(예: 블랙 클로버)을 담는다.
const LISTS: [MediaType, SortKey, number, boolean][] = [
  ["tv", "rating", 10, true],
  ["tv", "popular", 10, true],
  ["tv", "latest", 3, true],
  ["movie", "rating", 3, true],
  ["movie", "popular", 3, true],
  ["tv", "rating", 5, false],
  ["tv", "popular", 5, false],
  ["movie", "rating", 3, false],
  ["movie", "popular", 2, false],
];

const DAILY = { revalidate: REVALIDATE.daily };
const CONCURRENCY = 8;

async function fetchIds(
  type: MediaType,
  sort: SortKey,
  page: number,
  watchableInKr: boolean,
) {
  const ids = watchableInKr
    ? (await fetchAnimePage({ type, sort, query: "", page }, DAILY)).items
    : (await discoverAnime(type, { page, ...SORTS[sort].params(type) }, DAILY))
        .results;
  return ids.map((item) => detailPath(type, item.id));
}

/** 사이트맵에 넣을 작품 상세 주소. 일부 목록 요청이 실패해도 받은 것만으로 만들고, 전부 실패하면 던진다. */
export async function animePaths() {
  const tasks = LISTS.flatMap(([type, sort, count, watchableInKr]) =>
    Array.from(
      { length: count },
      (_, i) => () => fetchIds(type, sort, i + 1, watchableInKr),
    ),
  );
  const pages = await mapLimit(tasks, CONCURRENCY, (task) =>
    task().catch(() => null),
  );
  const ok = pages.filter((p) => p !== null);
  if (!ok.length) throw new Error("사이트맵 목록을 하나도 받지 못했습니다");
  if (ok.length < pages.length)
    console.warn(
      `사이트맵 목록 ${pages.length - ok.length}개를 받지 못했습니다`,
    );

  const seeds = SEEDS.map((s) => detailPath("tv", s.id));
  return [...new Set([...seeds, ...ok.flat()])];
}
