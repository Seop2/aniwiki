package link.aniwiki.api.common;

/** 요청 값이 잘못됐을 때. ApiExceptionHandler가 400 {"error":"BAD_REQUEST"}로 바꾼다. */
public class BadRequestException extends RuntimeException {

	public BadRequestException() {
		super("BAD_REQUEST");
	}
}
