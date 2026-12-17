import type { MediaType } from "@/types";
import { MEDIA } from "./media";
import { NETFLIX_PROVIDERS } from "./netflix";

export { MEDIA };

export const ANIMATION_GENRE_ID = 16;

export const PROVIDERS = [
  { key: "netflix", label: "넷플릭스", ids: NETFLIX_PROVIDERS },
  { key: "disney", label: "디즈니+", ids: [337] },
  { key: "tving", label: "티빙", ids: [1883] },
  { key: "watcha", label: "왓챠", ids: [97] },
] as const;

export const ORIGINS = {
  jp: { label: "일본", countries: "JP", langs: ["ja"] },
  west: {
    label: "서양",
    countries: "US|GB|FR|CA|DE|ES|IT|BE|IE|AU",
    langs: ["en", "fr", "de", "es", "it"],
  },
} satisfies Record<
  string,
  { label: string; countries: string; langs: string[] }
>;

export const GENRES = {
  action: { label: "액션", ids: { tv: 10759, movie: 28 } },
  adventure: { label: "모험", ids: { tv: null, movie: 12 } },
  fantasy: { label: "판타지/SF", ids: { tv: 10765, movie: 14 } },
  sf: { label: "SF", ids: { tv: null, movie: 878 } },
  comedy: { label: "코미디", ids: { tv: 35, movie: 35 } },
  drama: { label: "드라마", ids: { tv: 18, movie: 18 } },
  romance: { label: "로맨스", ids: { tv: null, movie: 10749 } },
  mystery: { label: "미스터리", ids: { tv: 9648, movie: 9648 } },
  crime: { label: "범죄", ids: { tv: 80, movie: 80 } },
  thriller: { label: "스릴러", ids: { tv: null, movie: 53 } },
  family: { label: "가족", ids: { tv: 10751, movie: 10751 } },
  kids: { label: "키즈", ids: { tv: 10762, movie: null } },
  music: { label: "음악", ids: { tv: null, movie: 10402 } },
  war: { label: "전쟁", ids: { tv: 10768, movie: 10752 } },
} satisfies Record<
  string,
  { label: string; ids: Record<MediaType, number | null> }
>;

export const genreKeyOf = (type: MediaType, genreId: number) =>
  (Object.keys(GENRES) as (keyof typeof GENRES)[]).find(
    (key) => GENRES[key].ids[type] === genreId,
  );

export const genreLabel = (
  type: MediaType,
  genre: { id: number; name: string },
) => {
  const key = genreKeyOf(type, genre.id);
  return key ? GENRES[key].label : genre.name;
};

export const posterUrl = (path: string | null | undefined, size = "w92") =>
  path ? `https://image.tmdb.org/t/p/${size}${path}` : null;

export const today = () => new Date().toISOString().slice(0, 10);

export const releasedParams = (type: MediaType) => ({
  [`${MEDIA[type].dateParam}.lte`]: today(),
});

interface Sortable {
  rating: number;
  popularity: number;
  votes: number;
  date: string | null;
}

export const SORTS = {
  rating: {
    label: "평점순",
    params: () => ({ sort_by: "vote_average.desc", "vote_count.gte": 200 }),
    compare: (a, b) => b.rating - a.rating,
  },
  popular: {
    label: "인기순",
    params: () => ({ sort_by: "popularity.desc" }),
    compare: (a, b) => b.popularity - a.popularity,
  },
  votes: {
    label: "투표수순",
    params: () => ({ sort_by: "vote_count.desc" }),
    compare: (a, b) => b.votes - a.votes,
  },
  latest: {
    label: "최신순",
    params: (type) => ({
      sort_by: `${MEDIA[type].dateParam}.desc`,
      ...releasedParams(type),
      "vote_count.gte": 10,
    }),
    compare: (a, b) => (b.date ?? "").localeCompare(a.date ?? ""),
  },
} satisfies Record<
  string,
  {
    label: string;
    params: (type: MediaType) => Record<string, string | number>;
    compare: (a: Sortable, b: Sortable) => number;
  }
>;
