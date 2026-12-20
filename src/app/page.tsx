import type { Metadata } from "next";
import {
  dehydrate,
  HydrationBoundary,
  QueryClient,
} from "@tanstack/react-query";
import Home from "@/components/Home";
import { parseHomeParams, toSearchParams } from "@/lib/paths";
import { listQueryKey } from "@/lib/queries";
import {
  pageTitle,
  SITE_DESCRIPTION,
  SITE_OPEN_GRAPH,
  SITE_URL,
} from "@/lib/site";
import { fetchAnimePage } from "@/server/tmdb";

const homeParams = async (searchParams: PageProps<"/">["searchParams"]) =>
  parseHomeParams(toSearchParams(await searchParams));

export async function generateMetadata({
  searchParams,
}: PageProps<"/">): Promise<Metadata> {
  const { q } = await homeParams(searchParams);
  return {
    ...(q && { title: { absolute: pageTitle(`“${q}” 검색 결과`) } }),
    alternates: { canonical: "/" },
    openGraph: { ...SITE_OPEN_GRAPH, url: "/" },
  };
}

const jsonLd = {
  "@context": "https://schema.org",
  "@graph": [
    {
      "@type": "WebSite",
      "@id": `${SITE_URL}/#website`,
      url: SITE_URL,
      name: "ANIWIKI",
      alternateName: "애니위키",
      description: SITE_DESCRIPTION,
      inLanguage: "ko-KR",
      publisher: { "@id": `${SITE_URL}/#organization` },
      potentialAction: {
        "@type": "SearchAction",
        target: `${SITE_URL}/?q={search_term_string}`,
        "query-input": "required name=search_term_string",
      },
    },
    {
      "@type": "Organization",
      "@id": `${SITE_URL}/#organization`,
      name: "ANIWIKI",
      url: SITE_URL,
      logo: `${SITE_URL}/favicon-192.png`,
    },
  ],
};

export default async function Page({ searchParams }: PageProps<"/">) {
  const { type, sort, q, original, origin, genre } =
    await homeParams(searchParams);

  //서버 QueryClient 생성
  const queryClient = new QueryClient();

  if (q || !original) {
    try {
      //랭킹 1페이지 받음
      const page = await fetchAnimePage({
        type,
        sort,
        query: q,
        page: 1,
        origin,
        genre,
      });

      //임시 캐시에 저장
      queryClient.setQueryData(listQueryKey(type, q, sort, [], origin, genre), {
        pages: [page],
        pageParams: [1],
      });
    } catch {}
  }

  return (
    //캐시를 JSON으로 바꿔 브라우저로
    <HydrationBoundary state={dehydrate(queryClient)}>
      <script
        type="application/ld+json"
        dangerouslySetInnerHTML={{ __html: JSON.stringify(jsonLd) }}
      />
      <Home />
    </HydrationBoundary>
  );
}
