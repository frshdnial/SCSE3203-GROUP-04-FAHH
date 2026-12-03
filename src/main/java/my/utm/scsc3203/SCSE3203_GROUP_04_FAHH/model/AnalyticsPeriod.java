package my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.model;

import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.domain.DemoClock;

/**
 * The months the admin analytics cover. Ranges end in the current month (Nov 2026).
 * Anything the page cannot use falls back to the last 6 months. A custom range is kept to 12 months.
 */
public class AnalyticsPeriod {

	public static final int MAX_MONTHS = 12;

	public enum Range {
		THIS_MONTH("this-month", "This month", 1),
		THREE_MONTHS("3-months", "Last 3 months", 3),
		SIX_MONTHS("6-months", "Last 6 months", 6),
		CUSTOM("custom", "Custom", 0);

		private final String key, label;
		private final int months;

		Range(String key, String label, int months) { this.key = key; this.label = label; this.months = months; }

		public String getKey() { return key; }
		public String getLabel() { return label; }

		static Optional<Range> fromKey(String key) {
			return Arrays.stream(values()).filter(r -> r.key.equals(key)).findFirst();
		}
	}

	/** One choice in the range drop-down. */
	public record RangeOption(String key, String text, boolean selected) {}

	private final Range range;
	private final YearMonth from, to;
	private final String note;

	private AnalyticsPeriod(Range range, YearMonth from, YearMonth to, String note) {
		this.range = range; this.from = from; this.to = to; this.note = note;
	}

	public static AnalyticsPeriod of(String rangeKey, String fromText, String toText) {
		YearMonth now = YearMonth.from(DemoClock.today());
		String key = rangeKey == null ? "" : rangeKey.trim();
		Optional<Range> r = Range.fromKey(key);
		if (r.isEmpty()) return lastMonths(Range.SIX_MONTHS, now,
				key.isEmpty() ? "" : "We could not read that range, so this shows the last 6 months.");
		if (r.get() != Range.CUSTOM) return lastMonths(r.get(), now, "");

		Optional<YearMonth> f = parse(fromText), t = parse(toText);
		if (f.isEmpty() || t.isEmpty())
			return lastMonths(Range.SIX_MONTHS, now, "Pick both a From and a To month for a custom range. "
					+ "Until then, this shows the last 6 months.");
		YearMonth a = f.get(), b = t.get();
		List<String> notes = new ArrayList<>();
		if (a.isAfter(b)) { YearMonth x = a; a = b; b = x; notes.add("The months were the wrong way round, so we swapped them."); }
		if (a.isAfter(now))
			return lastMonths(Range.SIX_MONTHS, now, "That range is in the future, so this shows the last 6 months.");
		if (b.isAfter(now)) { b = now; notes.add("The range now ends this month."); }
		if (a.plusMonths(MAX_MONTHS - 1).isBefore(b)) {
			a = b.minusMonths(MAX_MONTHS - 1);
			notes.add("A custom range can cover up to " + MAX_MONTHS + " months, so this shows the last "
					+ MAX_MONTHS + " months of it.");
		}
		return new AnalyticsPeriod(Range.CUSTOM, a, b, String.join(" ", notes));
	}

	private static AnalyticsPeriod lastMonths(Range r, YearMonth now, String note) {
		return new AnalyticsPeriod(r, now.minusMonths(r.months - 1L), now, note);
	}

	private static Optional<YearMonth> parse(String s) {
		if (s == null || s.isBlank()) return Optional.empty();
		try { return Optional.of(YearMonth.parse(s.trim())); } catch (DateTimeParseException e) { return Optional.empty(); }
	}

	public Range getRange() { return range; }
	public YearMonth getFrom() { return from; }
	public YearMonth getTo() { return to; }
	public boolean contains(YearMonth m) { return !m.isBefore(from) && !m.isAfter(to); }

	/** Oldest first. */
	public List<YearMonth> getMonths() {
		List<YearMonth> list = new ArrayList<>();
		for (YearMonth m = from; !m.isAfter(to); m = m.plusMonths(1)) list.add(m);
		return list;
	}

	/** "Jun 2026 to Nov 2026", or "Nov 2026" for one month. */
	public String getLabel() {
		return from.equals(to) ? MonthValue.label(to) : MonthValue.label(from) + " to " + MonthValue.label(to);
	}

	/** "from Jun 2026 to Nov 2026", or "in Nov 2026" for one month. */
	public String getPhrase() {
		return from.equals(to) ? "in " + MonthValue.label(to)
				: "from " + MonthValue.label(from) + " to " + MonthValue.label(to);
	}

	public boolean hasNote() { return !note.isEmpty(); }
	public String getNote() { return note; }

	/** Values for the month fields: always the months shown, so the form matches the page. */
	public String getFromValue() { return from.toString(); }
	public String getToValue() { return to.toString(); }

	public List<RangeOption> getRangeOptions() {
		return Arrays.stream(Range.values()).map(r -> new RangeOption(r.key, r.label, r == range)).toList();
	}
}
