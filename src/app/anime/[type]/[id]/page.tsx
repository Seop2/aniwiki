import { cache } from "react";
import type { Metadata } from "next";
import { notFound } from "next/navigation";
import {
  dehydrate,
  HydrationBoundary,
  QueryClient,
} from "@tanstack/react-query";
import DetailPage from "@/components/detail/DetailPage";
import { ANIMATION_GENRE_ID, genreLabel, posterUrl } from "@/lib/catalog";
import { detailPath, parseDetailParams } from "@/lib/paths";
import { detailQueryKey } from "@/lib/queries";
import { detailMeta, SITE_URL } from "@/lib/site";
import {
  fetchAnimeDetail,
  fetchRecommendations,
  TmdbError,
} from "@/server/tmdb";

export const revalidate = 600;
export const generateStaticParams = async () => [];

const SIMILAR_MAX = 8;

const load = cache(async (rawType: string, rawId: string) => {
  const params = parseDetailParams(rawType, rawId);
  if (!params) notFound();
  try {
    return { ...params, data: await fetchAnimeDetail(params) };
  } catch (e) {
    if (e instanceof TmdbError && e.status === 404) notFound();
    throw e;
  }
});

export async function generateMetadata({
  params,
}: PageProps<"/anime/[type]/[id]">): Promise<Metadata> {
  const { type: rawType, id: rawId } = await params;
  const { type, id, data } = await load(rawType, rawId);
  const { title, description } = detailMeta(data);
  const image =
    posterUrl(data.backdrop, "w780") ?? posterUrl(data.poster, "w500");
  const images = image ? [{ url: image, alt: data.title }] : undefined;
  return {
    title,
    description,
    alternates: { canonical: detailPath(type, id) },
    openGraph: {
      type: type === "movie" ? "video.movie" : "video.tv_show",
      url: detailPath(type, id),
      title,
      description,
      images,
    },
    twitter: { title, description, images: image ? [image] : undefined },
  };
}

/**
 * 작품 상세 페이지
 * @param param0
 * @returns
 */
export default async function Page({
  params,
}: PageProps<"/anime/[type]/[id]">) {
  const { type: rawType, id: rawId } = await params;
  const { type, id, data } = await load(rawType, rawId);
  const similar = await fetchRecommendations({ type, id })
    .then((items) =>
      items
        .filter((item) => item.genreIds.includes(ANIMATION_GENRE_ID))
        .slice(0, SIMILAR_MAX),
    )
    .catch(() => []);

  const queryClient = new QueryClient();
  queryClient.setQueryData(detailQueryKey(type, id), data);

  const jsonLd = {
    "@context": "https://schema.org",
    "@type": type === "movie" ? "Movie" : "TVSeries",
    name: data.title,
    alternateName:
      data.originalTitle && data.originalTitle !== data.title
        ? data.originalTitle
        : undefined,
    url: SITE_URL + detailPath(type, id),
    image: posterUrl(data.poster, "w500") ?? undefined,
    datePublished: data.date ?? undefined,
    genre: data.genres.map((g) => genreLabel(type, g)),
    description: data.overview || undefined,
    numberOfSeasons: data.seasons ?? undefined,
    numberOfEpisodes: data.episodes ?? undefined,
  };

  return (
    <HydrationBoundary state={dehydrate(queryClient)}>
      <script
        type="application/ld+json"
        dangerouslySetInnerHTML={{
          __html: JSON.stringify(jsonLd).replace(/</g, "\\u003c"),
        }}
      />
      <DetailPage type={type} id={id} similar={similar} />
    </HydrationBoundary>
  );
}
