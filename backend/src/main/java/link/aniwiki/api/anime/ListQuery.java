package link.aniwiki.api.anime;

import java.util.List;

import link.aniwiki.api.catalog.MediaType;
import link.aniwiki.api.catalog.Origin;
import link.aniwiki.api.catalog.Provider;
import link.aniwiki.api.catalog.SortKey;

/**
 * 검증을 마친 목록 요청 조건. record라서 equals · hashCode가 자동으로 생겨 캐시 키로 그대로 쓴다.
 *
 * @param query  빈 문자열이면 랭킹, 아니면 검색
 * @param origin 없으면 null
 */
public record ListQuery(
		MediaType type,
		SortKey sort,
		String query,
		int page,
		List<Provider> providers,
		Origin origin) {
}
