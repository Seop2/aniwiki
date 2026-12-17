import type { MetadataRoute } from "next";
import { PHASE_PRODUCTION_BUILD } from "next/constants";
import { SITE_URL } from "@/lib/site";
import { animePaths } from "@/server/sitemapPaths";

const STATIC_PATHS = ["/", "/discover"];

export const revalidate = 86400;

export default async function sitemap(): Promise<MetadataRoute.Sitemap> {
  let anime: string[] = [];
  try {
    anime = await animePaths();
  } catch (e) {
    if (process.env.NEXT_PHASE !== PHASE_PRODUCTION_BUILD) throw e;
    console.warn(
      `작품 주소 없이 sitemap.xml을 만듭니다 (${(e as Error).message})`,
    );
  }
  return [...STATIC_PATHS, ...anime].map((p) => ({ url: `${SITE_URL}${p}` }));
}
