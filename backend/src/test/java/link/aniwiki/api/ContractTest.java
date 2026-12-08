package link.aniwiki.api;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.io.InputStream;
import java.util.Map;
import java.util.TreeMap;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import link.aniwiki.api.anime.AnimePage;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/**
 * Next.js 시절 운영 API 응답(fixtures/*.json)과 Java 응답 타입의 "모양"이 같은지 본다.
 * fixture를 Java 타입으로 읽었다가 다시 JSON으로 쓰고, 필드 이름 · 타입 · null 여부를 비교한다.
 * 값(평점, 순위)은 TMDB에서 매일 바뀌므로 비교하지 않는다.
 */
class ContractTest {

	private final JsonMapper json = JsonMapper.builder().build();

	@ParameterizedTest
	@ValueSource(strings = { "tv-rating-1", "movie-popular-2", "tv-latest-netflix-jp", "search-tv" })
	void 목록_응답(String name) throws IOException {
		JsonNode fixture = read(name);

		JsonNode ours = json.valueToTree(json.treeToValue(fixture, AnimePage.class));

		assertThat(shape(ours)).isEqualTo(shape(fixture));
	}

	private JsonNode read(String name) throws IOException {
		try (InputStream in = getClass().getResourceAsStream("/fixtures/" + name + ".json")) {
			return json.readTree(in);
		}
	}

	/** JSON을 "구조만 남긴 모양"으로 바꾼다. 배열은 첫 원소의 모양만 본다. 숫자는 정수 · 실수를 구분하지 않는다. */
	static Object shape(JsonNode node) {
		if (node.isObject()) {
			Map<String, Object> out = new TreeMap<>();
			node.properties().forEach(e -> out.put(e.getKey(), shape(e.getValue())));
			return out;
		}
		if (node.isArray())
			return node.isEmpty() ? "[]" : java.util.List.of(shape(node.get(0)));
		if (node.isNumber())
			return "number";
		if (node.isString())
			return "string";
		if (node.isBoolean())
			return "boolean";
		return "null";
	}
}
