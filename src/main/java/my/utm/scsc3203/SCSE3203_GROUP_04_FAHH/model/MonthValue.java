package my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.model;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** One month and one number for a chart, with the text to show for it ("RM 4,224.05" or "3 wallets"). */
public record MonthValue(YearMonth month, BigDecimal value, String valueText) {

	private static final DateTimeFormatter SHORT = DateTimeFormatter.ofPattern("MMM", Locale.ENGLISH);
	private static final DateTimeFormatter LONG = DateTimeFormatter.ofPattern("MMM yyyy", Locale.ENGLISH);

	/** "Nov" */
	public String getShortLabel() { return month.format(SHORT); }
	/** "Nov 2026" */
	public String getLabel() { return month.format(LONG); }
	public String getValueText() { return valueText; }

	public static String label(YearMonth m) { return m.format(LONG); }
	static String shortLabel(YearMonth m) { return m.format(SHORT); }
}
