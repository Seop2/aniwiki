package link.aniwiki.api.common;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import link.aniwiki.api.tmdb.MissingTokenException;
import link.aniwiki.api.tmdb.TmdbException;

/** 예외를 {"error": "..."} 응답으로 바꾼다. 프론트 lib/apiClient.ts가 이 error 값을 읽는다. */
@RestControllerAdvice
public class ApiExceptionHandler {

	@ExceptionHandler(BadRequestException.class)
	public ResponseEntity<Map<String, String>> badRequest() {
		return error(HttpStatus.BAD_REQUEST, "BAD_REQUEST");
	}

	@ExceptionHandler(MissingTokenException.class)
	public ResponseEntity<Map<String, String>> missingToken() {
		return error(HttpStatus.INTERNAL_SERVER_ERROR, "MISSING_TOKEN");
	}

	/** TMDB 404는 그대로 404, 나머지는 "우리 쪽이 아니라 TMDB 문제"라는 뜻으로 502 */
	@ExceptionHandler(TmdbException.class)
	public ResponseEntity<Map<String, String>> tmdb(TmdbException e) {
		HttpStatus status = e.status() == 404 ? HttpStatus.NOT_FOUND : HttpStatus.BAD_GATEWAY;
		return error(status, "TMDB " + e.status());
	}

	private static ResponseEntity<Map<String, String>> error(HttpStatus status, String code) {
		return ResponseEntity.status(status).body(Map.of("error", code));
	}
}
