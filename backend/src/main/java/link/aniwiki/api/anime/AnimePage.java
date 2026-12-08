package link.aniwiki.api.anime;

import java.util.List;

/** 랭킹 · 검색 한 페이지. 프론트 src/types.ts의 AnimePage와 같다. */
public record AnimePage(List<AnimeItem> items, int page, int totalPages, int totalResults) {
}
