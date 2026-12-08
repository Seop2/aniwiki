package link.aniwiki.api.common;

import java.time.Duration;

import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;

/**
 * 캐시 시간을 한 곳에서 정한다. 서버 메모리 캐시(Caffeine)와 CDN 캐시(Cache-Control)가 같은 값을 쓴다.
 * 프론트 lib/queries.ts의 STALE_TIME과 맞춘다.
 */
public final class CacheTtl {

	public static final String LIST = "list";
	public static final long LIST_SECONDS = Duration.ofMinutes(10).toSeconds();

	private CacheTtl() {
	}

	/** CDN이 seconds 동안 캐시하고, 그 뒤 하루 동안은 옛 값을 주면서 뒤에서 새로 받는다 */
	public static <T> ResponseEntity<T> cachedJson(T body, long seconds) {
		return ResponseEntity.ok()
				.header(HttpHeaders.CACHE_CONTROL,
						"public, s-maxage=" + seconds + ", stale-while-revalidate=86400")
				.body(body);
	}
}
