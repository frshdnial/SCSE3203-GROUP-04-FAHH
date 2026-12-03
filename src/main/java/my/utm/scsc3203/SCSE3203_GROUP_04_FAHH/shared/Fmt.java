package my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.shared;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Display formats shared by M1 and M5 pages. */
public final class Fmt {

	private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("d MMM yyyy", Locale.US);

	private Fmt() { }

	/** 12450 -> "RM 12,450.00" */
	public static String money(BigDecimal amount) {
		DecimalFormat f = new DecimalFormat("#,##0.00", DecimalFormatSymbols.getInstance(Locale.US));
		return "RM " + f.format(amount);
	}

	/** 2026-11-30 -> "30 Nov 2026" */
	public static String date(LocalDate date) {
		return date == null ? "" : DATE.format(date);
	}

	/** "010203017765" -> "010203-**-****" */
	public static String maskNric(String nric) {
		return nric.substring(0, 6) + "-**-****";
	}
}
