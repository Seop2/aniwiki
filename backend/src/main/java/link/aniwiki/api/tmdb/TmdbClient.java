package link.aniwiki.api.tmdb;

import java.net.URI;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;

import link.aniwiki.api.catalog.MediaType;

/** TMDB API 요청. 토큰을 붙이고, 실패하면 TmdbException을 던진다. */
@Component
public class TmdbClient {

	public static final int ANIMATION_GENRE_ID = 16;

	private static final String BASE_URL = "https://api.themoviedb.org/3";

	private final RestClient http;
	private final TmdbProperties props;

	public TmdbClient(RestClient.Builder builder, TmdbProperties props) {
		this.http = builder.build();
		this.props = props;
	}

	public <T> T get(String path, Map<String, ?> params, Class<T> type) {
		if (!props.hasToken() && !props.hasApiKey())
			throw new MissingTokenException();

		Map<String, Object> query = new LinkedHashMap<>();
		query.put("language", "ko-KR");
		if (!props.hasToken())
			query.put("api_key", props.apiKey());
		query.putAll(params);

		return http.get()
				.uri(buildUri(path, query))
				.headers(h -> {
					h.set(HttpHeaders.ACCEPT, "application/json");
					if (props.hasToken())
						h.setBearerAuth(props.token());
				})
				.retrieve()
				.onStatus(HttpStatusCode::isError, (req, res) -> {
					throw new TmdbException(res.getStatusCode().value(), path);
				})
				.body(type);
	}

	/** 애니메이션 장르로 고정한 discover 요청 */
	public TmdbList discover(MediaType type, Map<String, ?> params) {
		Map<String, Object> all = new HashMap<>(params);
		all.put("with_genres", ANIMATION_GENRE_ID);
		return get("/discover/" + type.key(), all, TmdbList.class);
	}

	/** 지정한 한국 OTT에서 볼 수 있는 작품만 거르는 조건 */
	public static Map<String, Object> watchParams(List<Integer> ids, String monetization) {
		return Map.of(
				"watch_region", "KR",
				"with_watch_providers", String.join("|", ids.stream().map(String::valueOf).toList()),
				"with_watch_monetization_types", monetization);
	}

	/**
	 * 값은 {템플릿 변수}로 넣어서 엄격하게 인코딩한다. 그냥 붙이면 검색어의 "+"가 공백으로 바뀐다.
	 * 값이 null이거나 빈 문자열이면 빼는 것도 TS의 tmdbGet과 같다.
	 */
	private static URI buildUri(String path, Map<String, Object> query) {
		UriComponentsBuilder b = UriComponentsBuilder.fromUriString(BASE_URL + path);
		Map<String, Object> vars = new HashMap<>();
		query.forEach((key, value) -> {
			if (value == null || value.toString().isEmpty())
				return;
			String var = "v" + vars.size();
			b.queryParam(key, "{" + var + "}");
			vars.put(var, value);
		});
		return b.encode().buildAndExpand(vars).toUri();
	}
}
