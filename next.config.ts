import type { NextConfig } from 'next';

const nextConfig: NextConfig = {
  // TMDB가 이미 크기별(w92 · w342 …) 이미지를 주므로 Vercel 이미지 최적화를 쓰지 않는다. 무료 한도를 넘으면 402가 난다.
  images: { unoptimized: true },
  async redirects() {
    return [{ source: '/', has: [{ type: 'query', key: 'top10' }], destination: '/top10', permanent: true }];
  },
};

export default nextConfig;
