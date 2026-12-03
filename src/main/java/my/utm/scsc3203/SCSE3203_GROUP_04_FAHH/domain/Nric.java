package my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.domain;

import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.Optional;

/** Malaysian NRIC (MyKad number) helpers. Format YYMMDD-PB-###G, stored as 12 digits. */
public final class Nric {

	private Nric() { }

	/** "010203-01-7765" or "010203 01 7765" -> "010203017765". Null becomes "". */
	public static String normalize(String raw) {
		return raw == null ? "" : raw.replaceAll("[\\s-]", "");
	}

	public static boolean isTwelveDigits(String digits) {
		return digits != null && digits.matches("\\d{12}");
	}

	/**
	 * Birth date from the first 6 digits. Years after the current two-digit year belong to the 1900s.
	 * Empty if the digits are not a real date.
	 */
	public static Optional<LocalDate> birthDate(String digits) {
		if (!isTwelveDigits(digits)) return Optional.empty();
		int yy = Integer.parseInt(digits.substring(0, 2));
		int century = yy > DemoClock.today().getYear() % 100 ? 1900 : 2000;
		try {
			return Optional.of(LocalDate.of(century + yy, Integer.parseInt(digits.substring(2, 4)),
					Integer.parseInt(digits.substring(4, 6))));
		} catch (DateTimeException e) {
			return Optional.empty();
		}
	}
}
