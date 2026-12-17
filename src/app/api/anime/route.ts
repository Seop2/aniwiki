import type { NextRequest } from "next/server";
import type { GenreKey, OriginKey, ProviderKey } from "@/types";
import { GENRES, MEDIA, ORIGINS, PROVIDERS, SORTS } from "@/lib/catalog";
import { isKey, MAX_QUERY } from "@/lib/paths";
import { badRequest, cachedJson, errorJson, parsePage } from "@/server/respond";
import { fetchAnimePage, REVALIDATE } from "@/server/tmdb";

export async function GET(request: NextRequest) {
  const params = request.nextUrl.searchParams;
  const type = params.get("type");
  const sort = params.get("sort") ?? "rating";
  const query = (params.get("query") ?? "").trim();
  const origin = params.get("origin") ?? "";
  const genre = params.get("genre") ?? "";
  const page = parsePage(params.get("page"));
  const providers = (params.get("providers") ?? "")
    .split(",")
    .filter((k): k is ProviderKey => PROVIDERS.some((p) => p.key === k));

  if (
    !isKey(MEDIA, type) ||
    !isKey(SORTS, sort) ||
    (origin && !isKey(ORIGINS, origin)) ||
    (genre && !(isKey(GENRES, genre) && GENRES[genre].ids[type])) ||
    !page ||
    query.length > MAX_QUERY
  )
    return badRequest();

  try {
    return cachedJson(
      await fetchAnimePage({
        type,
        sort,
        query,
        page,
        providers,
        origin: origin as OriginKey | "",
        genre: genre as GenreKey | "",
      }),
      REVALIDATE.list,
    );
  } catch (e) {
    return errorJson(e);
  }
}
