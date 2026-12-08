package link.aniwiki.api.anime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

import link.aniwiki.api.catalog.MediaType;
import link.aniwiki.api.catalog.Origin;
import link.aniwiki.api.catalog.Provider;
import link.aniwiki.api.catalog.SortKey;
import link.aniwiki.api.tmdb.MissingTokenException;
import link.aniwiki.api.tmdb.TmdbException;

/** 컨트롤러만 띄우고 서비스는 가짜(mock)로 바꿔서, 입력 검증과 응답 모양만 본다 */
@WebMvcTest(AnimeController.class)
class AnimeControllerTest {

	@Autowired
	MockMvcTester mvc;

	@MockitoBean
	AnimeService service;

	@Test
	void 정상_요청은_캐시_헤더와_함께_200() {
		given(service.page(any())).willReturn(new AnimePage(List.of(), 1, 1, 0));

		assertThat(mvc.get().uri("/api/anime?type=tv"))
				.hasStatusOk()
				.hasHeader("Cache-Control", "public, s-maxage=600, stale-while-revalidate=86400")
				.bodyJson().isLenientlyEqualTo("""
						{"items": [], "page": 1, "totalPages": 1, "totalResults": 0}
						""");
	}

	@Test
	void 쿼리_값을_검증된_조건으로_바꾼다() {
		given(service.page(any())).willReturn(new AnimePage(List.of(), 2, 1, 0));

		mvc.get().uri("/api/anime?type=movie&sort=latest&page=2&origin=jp&providers=netflix,unknown,tving&query=")
				.exchange();

		var captor = ArgumentCaptor.forClass(ListQuery.class);
		verify(service).page(captor.capture());
		assertThat(captor.getValue()).isEqualTo(new ListQuery(
				MediaType.MOVIE, SortKey.LATEST, "", 2, List.of(Provider.NETFLIX, Provider.TVING), Origin.JP));
	}

	@ParameterizedTest
	@ValueSource(strings = {
			"/api/anime",
			"/api/anime?type=ova",
			"/api/anime?type=tv&sort=best",
			"/api/anime?type=tv&origin=kr",
			"/api/anime?type=tv&page=0",
			"/api/anime?type=tv&page=501",
			"/api/anime?type=tv&page=1.5",
			"/api/anime?type=tv&page=abc",
			"/api/anime?type=tv&page=",
	})
	void 잘못된_값은_400(String uri) {
		assertThat(mvc.get().uri(uri))
				.hasStatus(400)
				.bodyJson().isStrictlyEqualTo("""
						{"error": "BAD_REQUEST"}
						""");
	}

	@Test
	void 검색어가_100자를_넘으면_400() {
		assertThat(mvc.get().uri("/api/anime?type=tv&query=" + "가".repeat(101))).hasStatus(400);
	}

	@Test
	void TMDB_404는_404() {
		given(service.page(any())).willThrow(new TmdbException(404, "/search/tv"));

		assertThat(mvc.get().uri("/api/anime?type=tv"))
				.hasStatus(404)
				.bodyJson().isStrictlyEqualTo("""
						{"error": "TMDB 404"}
						""");
	}

	@Test
	void TMDB의_다른_오류는_502() {
		given(service.page(any())).willThrow(new TmdbException(500, "/discover/tv"));

		assertThat(mvc.get().uri("/api/anime?type=tv"))
				.hasStatus(502)
				.bodyJson().isStrictlyEqualTo("""
						{"error": "TMDB 500"}
						""");
	}

	@Test
	void 토큰이_없으면_500_MISSING_TOKEN() {
		given(service.page(any())).willThrow(new MissingTokenException());

		assertThat(mvc.get().uri("/api/anime?type=tv"))
				.hasStatus(500)
				.bodyJson().isStrictlyEqualTo("""
						{"error": "MISSING_TOKEN"}
						""");
	}
}
