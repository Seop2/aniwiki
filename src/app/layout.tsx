import "@/styles/tokens.css";
import "@/styles/base.css";
import "@/styles/ui.css";
import { Suspense } from "react";
import type { Metadata, Viewport } from "next";
import PageAnalytics from "@/components/layout/PageAnalytics";
import Shell from "@/components/layout/Shell";
import { DARK } from "@/lib/colors";
import {
  OG_IMAGE,
  OG_TITLE_TEMPLATE,
  SITE_DESCRIPTION,
  SITE_OPEN_GRAPH,
  SITE_TITLE,
  SITE_URL,
  TITLE_TEMPLATE,
} from "@/lib/site";
import { themeInitScript } from "@/lib/theme";
import Providers from "./providers";

export const metadata: Metadata = {
  metadataBase: new URL(SITE_URL),
  title: {
    default: SITE_TITLE,
    template: TITLE_TEMPLATE,
  },
  description: SITE_DESCRIPTION,
  icons: {
    icon: [
      { url: "/favicon.ico", sizes: "16x16 32x32 48x48" },
      { url: "/favicon-192.png", type: "image/png", sizes: "192x192" },
    ],
    apple: "/apple-touch-icon.png",
  },
  verification: {
    other: {
      "naver-site-verification": "f9f68ac304b4c61ce300efb720548d4ef2c3e44f",
    },
  },
  openGraph: { ...SITE_OPEN_GRAPH, title: OG_TITLE_TEMPLATE },
  twitter: {
    card: "summary_large_image",
    title: OG_TITLE_TEMPLATE,
    description: SITE_DESCRIPTION,
    images: [OG_IMAGE.url],
  },
};

export const viewport: Viewport = { themeColor: DARK.bg };

export default function RootLayout({ children, modal }: LayoutProps<"/">) {
  return (
    <html lang="ko" suppressHydrationWarning>
      <head>
        <script dangerouslySetInnerHTML={{ __html: themeInitScript }} />
        <link rel="preconnect" href="https://fonts.googleapis.com" />
        <link
          rel="preconnect"
          href="https://fonts.gstatic.com"
          crossOrigin=""
        />
        <link
          href="https://fonts.googleapis.com/css2?family=Barlow+Condensed:wght@500;600;700&display=swap"
          rel="stylesheet"
        />
        <link
          rel="stylesheet"
          href="https://cdn.jsdelivr.net/gh/orioncactus/pretendard@v1.3.9/dist/web/variable/pretendardvariable-dynamic-subset.min.css"
        />
      </head>
      <body>
        <Providers>
          <Shell>{children}</Shell>
          {modal}
        </Providers>
        <Suspense fallback={null}>
          <PageAnalytics />
        </Suspense>
      </body>
    </html>
  );
}
