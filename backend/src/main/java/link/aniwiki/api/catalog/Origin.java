package link.aniwiki.api.catalog;

import java.util.Arrays;
import java.util.Optional;

/** 제작 국가 필터 */
public enum Origin {
	JP("jp", "JP"),
	WEST("west", "US|GB|FR|CA|DE|ES|IT|BE|IE|AU");

	private final String key;
	private final String countries;

	Origin(String key, String countries) {
		this.key = key;
		this.countries = countries;
	}

	public String key() {
		return key;
	}

	public String countries() {
		return countries;
	}

	public static Optional<Origin> from(String key) {
		return Arrays.stream(values()).filter(o -> o.key.equals(key)).findFirst();
	}
}
