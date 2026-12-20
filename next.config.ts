import type { NextConfig } from 'next';

const isDev = process.env.NODE_ENV === 'development';

// Report-Only: 막지 않고 위반만 브라우저 콘솔에 남긴다. 콘솔에 위반이 없으면 키 이름을 Content-Security-Policy로 바꿔 실제로 적용한다.
const csp = [
  "default-src 'self'",
  // 개발 모드의 Vercel Analytics는 va.vercel-scripts.com에서, 배포본은 같은 도메인(/_vercel/insights)에서 스크립트를 받는다.
  `script-src 'self' 'unsafe-inline'${isDev ? " 'unsafe-eval' https://va.vercel-scripts.com" : ''} https://t1.kakaocdn.net`,
  "style-src 'self' 'unsafe-inline' https://fonts.googleapis.com https://cdn.jsdelivr.net",
  "font-src 'self' https://fonts.gstatic.com https://cdn.jsdelivr.net",
  "img-src 'self' data: blob: https://image.tmdb.org https://i.ytimg.com",
  "connect-src 'self' https://*.kakao.com",
  'frame-src https://www.youtube-nocookie.com https://*.kakao.com',
  "object-src 'none'",
  "base-uri 'self'",
  "form-action 'self'",
  "frame-ancestors 'none'",
].join('; ');

const SECURITY_HEADERS = [
  { key: 'Content-Security-Policy-Report-Only', value: csp },
  { key: 'X-Content-Type-Options', value: 'nosniff' },
  { key: 'X-Frame-Options', value: 'DENY' },
  { key: 'Referrer-Policy', value: 'strict-origin-when-cross-origin' },
  { key: 'Permissions-Policy', value: 'camera=(), microphone=(), geolocation=(), browsing-topics=()' },
];

const nextConfig: NextConfig = {
  // TMDB가 이미 크기별(w92 · w342 …) 이미지를 주므로 Vercel 이미지 최적화를 쓰지 않는다. 무료 한도를 넘으면 402가 난다.
  images: { unoptimized: true },
  async redirects() {
    return [{ source: '/', has: [{ type: 'query', key: 'top10' }], destination: '/top10', permanent: true }];
  },
  async headers() {
    return [{ source: '/:path*', headers: SECURITY_HEADERS }];
  },
};

export default nextConfig;
