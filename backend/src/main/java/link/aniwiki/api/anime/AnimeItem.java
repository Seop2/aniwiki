package link.aniwiki.api.anime;

import java.util.List;

/** 목록의 작품 한 개. 프론트 src/types.ts의 AnimeItem과 필드가 1:1이다. */
public record AnimeItem(
		long id,
		String title,
		String originalTitle,
		String date,
		String year,
		double rating,
		int votes,
		double popularity,
		String poster,
		String originalLanguage,
		List<Integer> genreIds) {
}
