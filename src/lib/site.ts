import type { AnimeDetail } from "@/types";
import { PROVIDERS } from "./catalog";

export const SITE_HOST = "aniwiki.link";
export const SITE_URL = `https://www.${SITE_HOST}`;

const TITLE_SUFFIX = " - ANIWIKI";
export const TITLE_TEMPLATE = `%s${TITLE_SUFFIX}`;
export const pageTitle = (title: string) => title + TITLE_SUFFIX;

const WATCH_GROUPS = ["구독", "무료", "광고 포함 무료"];
const DESCRIPTION_MAX = 160;

const PROVIDER_NAMES: Record<string, string> = {
  wavve: "웨이브",
  "Coupang Play": "쿠팡플레이",
  Laftel: "라프텔",
  "Amazon Prime Video": "프라임 비디오",
};

const providerLabel = (id: number, name: string) =>
  PROVIDERS.find((p) => (p.ids as readonly number[]).includes(id))?.label ??
  PROVIDER_NAMES[name] ??
  name;

/** 작품 상세의 검색 결과용 제목 · 설명. 사람들이 검색하는 "평점", "어디서 볼까", OTT 이름을 넣는다. */
export function detailMeta(d: AnimeDetail) {
  const where = [
    ...new Set(
      (d.providers?.groups ?? [])
        .filter((g) => WATCH_GROUPS.includes(g.label))
        .flatMap((g) => g.items.map((p) => providerLabel(p.id, p.name))),
    ),
  ];
  const rating = d.votes > 0 ? `평점 ${d.rating.toFixed(1)}` : "";

  const title = `${d.title}${rating && ` ${rating}`} · ${
    where.length ? `${where.slice(0, 2).join(", ")}에서 보기` : "어디서 볼까"
  }`;

  const original =
    d.originalTitle && d.originalTitle !== d.title ? `${d.originalTitle}, ` : "";
  const description = [
    `${d.title}(${original}${d.year})`,
    rating && `TMDB ${rating}(${d.votes.toLocaleString("ko-KR")}표).`,
    where.length
      ? `한국에서는 ${where.join(", ")}에서 볼 수 있어요.`
      : "한국 시청처 정보가 아직 없어요.",
    d.netflixOriginal && "넷플릭스 오리지널.",
    d.overview,
  ]
    .filter(Boolean)
    .join(" ");

  return {
    title,
    description:
      description.length > DESCRIPTION_MAX
        ? `${description.slice(0, DESCRIPTION_MAX)}…`
        : description,
  };
}
