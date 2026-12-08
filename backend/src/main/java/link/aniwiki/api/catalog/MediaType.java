package link.aniwiki.api.catalog;

import java.util.Arrays;
import java.util.Optional;

import com.fasterxml.jackson.annotation.JsonValue;

/** TV 시리즈 / 극장판. TMDB는 둘의 필드 이름이 달라서 여기서 짝을 맞춘다. */
public enum MediaType {
	TV("tv", "first_air_date"),
	MOVIE("movie", "primary_release_date");

	private final String key;
	private final String dateParam;

	MediaType(String key, String dateParam) {
		this.key = key;
		this.dateParam = dateParam;
	}

	@JsonValue
	public String key() {
		return key;
	}

	/** discover 요청에서 날짜로 정렬 · 필터할 때 쓰는 파라미터 이름 */
	public String dateParam() {
		return dateParam;
	}

	public static Optional<MediaType> from(String key) {
		return Arrays.stream(values()).filter(t -> t.key.equals(key)).findFirst();
	}
}
