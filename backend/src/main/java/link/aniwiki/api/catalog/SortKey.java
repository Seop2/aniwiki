package link.aniwiki.api.catalog;

import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Arrays;
import java.util.Map;
import java.util.Optional;

/** 랭킹 정렬. 프론트 lib/catalog.ts의 SORTS와 키가 같아야 한다. */
public enum SortKey {
	RATING("rating"),
	POPULAR("popular"),
	VOTES("votes"),
	LATEST("latest");

	private final String key;

	SortKey(String key) {
		this.key = key;
	}

	public String key() {
		return key;
	}

	/** TMDB discover에 넘길 정렬 · 필터 파라미터 */
	public Map<String, Object> params(MediaType type) {
		return switch (this) {
			case RATING -> Map.of("sort_by", "vote_average.desc", "vote_count.gte", 200);
			case POPULAR -> Map.of("sort_by", "popularity.desc");
			case VOTES -> Map.of("sort_by", "vote_count.desc");
			case LATEST -> Map.of(
					"sort_by", type.dateParam() + ".desc",
					type.dateParam() + ".lte", today(),
					"vote_count.gte", 10);
		};
	}

	/** 아직 공개되지 않은 작품을 빼는 조건. JS의 toISOString()처럼 UTC 날짜를 쓴다. */
	public static String today() {
		return LocalDate.now(ZoneOffset.UTC).toString();
	}

	public static Optional<SortKey> from(String key) {
		return Arrays.stream(values()).filter(s -> s.key.equals(key)).findFirst();
	}
}
