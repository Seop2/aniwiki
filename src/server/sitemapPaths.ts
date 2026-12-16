import "server-only";
import type { MediaType, SortKey } from "@/types";
import { SEEDS } from "@/data/seeds";
import { SORTS } from "@/lib/catalog";
import { detailPath } from "@/lib/paths";
import { discoverAnime, fetchAnimePage, REVALIDATE } from "./tmdb";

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

async function fetchIds(
  type: MediaType,
  sort: SortKey,
  page: number,
  watchableInKr: boolean,
) {
  const ids = watchableInKr
    ? (await fetchAnimePage({ type, sort, query: "", page })).items
    : (
        await discoverAnime(
          type,
          { page, ...SORTS[sort].params(type) },
          { revalidate: REVALIDATE.daily },
        )
      ).results;
  return ids.map((item) => detailPath(type, item.id));
}

export async function animePaths() {
  const pages = LISTS.flatMap(([type, sort, count, watchableInKr]) =>
    Array.from({ length: count }, (_, i) =>
      fetchIds(type, sort, i + 1, watchableInKr),
    ),
  );
  const seeds = SEEDS.map((s) => detailPath("tv", s.id));
  return [...new Set([...seeds, ...(await Promise.all(pages)).flat()])];
}
