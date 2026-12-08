package link.aniwiki.api.tmdb;

/** TMDB가 2xx가 아닌 상태 코드를 돌려줬을 때 */
public class TmdbException extends RuntimeException {

	private final int status;

	public TmdbException(int status, String path) {
		super("TMDB " + status + " " + path);
		this.status = status;
	}

	public int status() {
		return status;
	}
}
