package link.aniwiki.api.catalog;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

/** 한국 OTT 시청처. ids는 TMDB watch provider ID다. */
public enum Provider {
	NETFLIX("netflix", List.of(Provider.NETFLIX_ID, Provider.NETFLIX_ADS_ID)),
	DISNEY("disney", List.of(337)),
	TVING("tving", List.of(1883)),
	WATCHA("watcha", List.of(97));

	public static final int NETFLIX_ID = 8;
	public static final int NETFLIX_ADS_ID = 1796;

	private final String key;
	private final List<Integer> ids;

	Provider(String key, List<Integer> ids) {
		this.key = key;
		this.ids = ids;
	}

	public String key() {
		return key;
	}

	public List<Integer> ids() {
		return ids;
	}

	public static Optional<Provider> from(String key) {
		return Arrays.stream(values()).filter(p -> p.key.equals(key)).findFirst();
	}
}
