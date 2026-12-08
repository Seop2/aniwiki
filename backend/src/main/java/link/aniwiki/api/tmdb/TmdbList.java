package link.aniwiki.api.tmdb;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/** TMDB discover · search · recommendations 응답 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record TmdbList(
		int page,
		List<TmdbListItem> results,
		@JsonProperty("total_pages") int totalPages,
		@JsonProperty("total_results") int totalResults) {
}
