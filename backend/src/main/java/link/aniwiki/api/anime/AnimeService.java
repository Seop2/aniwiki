package link.aniwiki.api.anime;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import link.aniwiki.api.catalog.Provider;
import link.aniwiki.api.common.CacheTtl;
import link.aniwiki.api.tmdb.TmdbClient;
import link.aniwiki.api.tmdb.TmdbList;

@Service
public class AnimeService {

	/** TMDB는 500페이지까지만 준다 */
	public static final int MAX_PAGE = 500;

	private final TmdbClient tmdb;

	public AnimeService(TmdbClient tmdb) {
		this.tmdb = tmdb;
	}

	/** 랭킹(discover) 또는 검색(search) 한 페이지 */
	@Cacheable(cacheNames = CacheTtl.LIST, sync = true)
	public AnimePage page(ListQuery q) {
		boolean search = !q.query().isEmpty();
		TmdbList data = search
				? tmdb.get("/search/" + q.type().key(), Map.of("query", q.query(), "page", q.page()), TmdbList.class)
				: tmdb.discover(q.type(), discoverParams(q));

		var results = data.results().stream()
				// search는 장르로 거를 수 없어서 받은 뒤에 애니메이션만 남긴다
				.filter(r -> !search || (r.genreIds() != null && r.genreIds().contains(TmdbClient.ANIMATION_GENRE_ID)))
				.map(r -> AnimeMapper.normalize(r, q.type()))
				.toList();

		return new AnimePage(results, data.page(), Math.min(data.totalPages(), MAX_PAGE), data.totalResults());
	}

	private static Map<String, Object> discoverParams(ListQuery q) {
		Map<String, Object> params = new HashMap<>();
		params.put("page", q.page());
		params.putAll(q.sort().params(q.type()));
		params.putAll(providerParams(q.providers()));
		if (q.origin() != null)
			params.put("with_origin_country", q.origin().countries());
		return params;
	}

	/** 고른 OTT가 없으면 4개 OTT 전체에서 볼 수 있는 작품으로 거른다 */
	private static Map<String, Object> providerParams(List<Provider> picked) {
		List<Provider> providers = picked.isEmpty() ? List.of(Provider.values()) : picked;
		List<Integer> ids = providers.stream().flatMap(p -> p.ids().stream()).toList();
		return TmdbClient.watchParams(ids, "flatrate|free|ads");
	}
}
