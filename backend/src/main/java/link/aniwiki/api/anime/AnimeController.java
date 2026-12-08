package link.aniwiki.api.anime;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import link.aniwiki.api.catalog.MediaType;
import link.aniwiki.api.catalog.Origin;
import link.aniwiki.api.catalog.Provider;
import link.aniwiki.api.catalog.SortKey;
import link.aniwiki.api.common.BadRequestException;
import link.aniwiki.api.common.CacheTtl;

@RestController
public class AnimeController {

	static final int MAX_QUERY = 100;

	private final AnimeService service;

	public AnimeController(AnimeService service) {
		this.service = service;
	}

	/** 랭킹 · 검색 목록. 잘못된 값이 하나라도 있으면 400이다. 모르는 OTT 키는 조용히 버린다. */
	@GetMapping("/api/anime")
	public ResponseEntity<AnimePage> list(
			@RequestParam(required = false) String type,
			@RequestParam(defaultValue = "rating") String sort,
			@RequestParam(defaultValue = "") String query,
			@RequestParam(defaultValue = "") String origin,
			@RequestParam(required = false) String page,
			@RequestParam(defaultValue = "") String providers) {
		String q = query.strip();
		if (q.length() > MAX_QUERY)
			throw new BadRequestException();

		ListQuery listQuery = new ListQuery(
				MediaType.from(type).orElseThrow(BadRequestException::new),
				SortKey.from(sort).orElseThrow(BadRequestException::new),
				q,
				parsePage(page),
				parseProviders(providers),
				origin.isEmpty() ? null : Origin.from(origin).orElseThrow(BadRequestException::new));

		return CacheTtl.cachedJson(service.page(listQuery), CacheTtl.LIST_SECONDS);
	}

	/** 없으면 1. 정수이고 1~500 사이여야 한다("2.0"처럼 정수와 같은 값은 허용, JS의 Number()와 같다). */
	static int parsePage(String value) {
		if (value == null)
			return 1;
		try {
			BigDecimal n = new BigDecimal(value.strip());
			int page = n.intValueExact();
			if (page >= 1 && page <= AnimeService.MAX_PAGE)
				return page;
		} catch (NumberFormatException | ArithmeticException ignored) {
			// 숫자가 아니거나 소수면 아래에서 400
		}
		throw new BadRequestException();
	}

	private static List<Provider> parseProviders(String value) {
		return Arrays.stream(value.split(","))
				.map(Provider::from)
				.flatMap(Optional::stream)
				.toList();
	}
}
