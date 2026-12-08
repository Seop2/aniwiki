package link.aniwiki.api.anime;

import java.util.List;

import link.aniwiki.api.catalog.MediaType;
import link.aniwiki.api.tmdb.TmdbListItem;

/** TMDB 응답을 화면에서 쓰는 모양으로 바꾼다. TV와 극장판의 필드 이름 차이를 여기서 없앤다. */
public final class AnimeMapper {

	private AnimeMapper() {
	}

	public static AnimeItem normalize(TmdbListItem raw, MediaType type) {
		boolean tv = type == MediaType.TV;
		String date = emptyToNull(tv ? raw.firstAirDate() : raw.releaseDate());
		return new AnimeItem(
				raw.id(),
				orEmpty(tv ? raw.name() : raw.title()),
				orEmpty(tv ? raw.originalName() : raw.originalTitle()),
				date,
				date != null && date.length() >= 4 ? date.substring(0, 4) : "—",
				raw.voteAverage() != null ? raw.voteAverage() : 0,
				raw.voteCount() != null ? raw.voteCount() : 0,
				raw.popularity() != null ? raw.popularity() : 0,
				raw.posterPath(),
				raw.originalLanguage(),
				raw.genreIds() != null ? raw.genreIds() : List.of());
	}

	private static String orEmpty(String s) {
		return s != null ? s : "";
	}

	private static String emptyToNull(String s) {
		return s == null || s.isEmpty() ? null : s;
	}
}
