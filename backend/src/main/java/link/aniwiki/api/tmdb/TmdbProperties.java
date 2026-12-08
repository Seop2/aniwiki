package link.aniwiki.api.tmdb;

import org.springframework.boot.context.properties.ConfigurationProperties;

/** application.properties의 tmdb.* 값. 토큰은 서버에만 있고 응답에는 절대 넣지 않는다. */
@ConfigurationProperties("tmdb")
public record TmdbProperties(String token, String apiKey) {

	boolean hasToken() {
		return token != null && !token.isBlank();
	}

	boolean hasApiKey() {
		return apiKey != null && !apiKey.isBlank();
	}
}
