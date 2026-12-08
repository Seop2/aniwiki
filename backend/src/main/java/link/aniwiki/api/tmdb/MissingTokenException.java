package link.aniwiki.api.tmdb;

/** TMDB_TOKEN과 TMDB_API_KEY가 둘 다 없을 때 */
public class MissingTokenException extends RuntimeException {

	public MissingTokenException() {
		super("MISSING_TOKEN");
	}
}
