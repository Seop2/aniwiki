package link.aniwiki.api.anime;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;

import link.aniwiki.api.catalog.MediaType;
import link.aniwiki.api.tmdb.TmdbListItem;

class AnimeMapperTest {

	@Test
	void TV는_name과_first_air_date를_쓴다() {
		var raw = item("진격의 거인", "進撃の巨人", "2013-04-07", null);

		AnimeItem item = AnimeMapper.normalize(raw, MediaType.TV);

		assertThat(item.title()).isEqualTo("진격의 거인");
		assertThat(item.originalTitle()).isEqualTo("進撃の巨人");
		assertThat(item.date()).isEqualTo("2013-04-07");
		assertThat(item.year()).isEqualTo("2013");
	}

	@Test
	void 극장판은_title과_release_date를_쓴다() {
		var raw = new TmdbListItem(1, null, "너의 이름은.", null, "君の名は。", null, "2016-08-26",
				8.5, 100, 10.0, "/p.jpg", "ja", List.of(16));

		AnimeItem item = AnimeMapper.normalize(raw, MediaType.MOVIE);

		assertThat(item.title()).isEqualTo("너의 이름은.");
		assertThat(item.year()).isEqualTo("2016");
	}

	@Test
	void 날짜가_비어_있으면_null이고_연도는_대시다() {
		AnimeItem item = AnimeMapper.normalize(item("제목", "title", "", null), MediaType.TV);

		assertThat(item.date()).isNull();
		assertThat(item.year()).isEqualTo("—");
	}

	@Test
	void 없는_값은_빈_문자열이나_0으로_채운다() {
		AnimeItem item = AnimeMapper.normalize(item(null, null, null, null), MediaType.TV);

		assertThat(item.title()).isEmpty();
		assertThat(item.originalTitle()).isEmpty();
		assertThat(item.rating()).isZero();
		assertThat(item.votes()).isZero();
		assertThat(item.genreIds()).isEmpty();
	}

	private static TmdbListItem item(String name, String originalName, String firstAirDate, List<Integer> genres) {
		return new TmdbListItem(1, name, null, originalName, null, firstAirDate, null,
				null, null, null, null, "ja", genres);
	}
}
