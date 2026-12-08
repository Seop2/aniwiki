package link.aniwiki.api.tmdb;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/** TMDB 목록의 작품 한 개. TV는 name · first_air_date, 극장판은 title · release_date를 쓴다. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record TmdbListItem(
		long id,
		String name,
		String title,
		@JsonProperty("original_name") String originalName,
		@JsonProperty("original_title") String originalTitle,
		@JsonProperty("first_air_date") String firstAirDate,
		@JsonProperty("release_date") String releaseDate,
		@JsonProperty("vote_average") Double voteAverage,
		@JsonProperty("vote_count") Integer voteCount,
		Double popularity,
		@JsonProperty("poster_path") String posterPath,
		@JsonProperty("original_language") String originalLanguage,
		@JsonProperty("genre_ids") List<Integer> genreIds) {
}
