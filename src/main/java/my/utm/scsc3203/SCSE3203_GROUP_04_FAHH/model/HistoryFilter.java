package my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.model;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.domain.TransactionType;

/**
 * The type and date range for the transaction history. Values the page cannot read are ignored,
 * and a range given the wrong way round (From after To) is swapped.
 */
public class HistoryFilter {

	/** One choice in the type drop-down. key "" means all types. */
	public record TypeOption(String key, String text, boolean selected) {}

	private final TransactionType type;
	private final LocalDate from, to;
	private final boolean swapped;

	private HistoryFilter(TransactionType type, LocalDate from, LocalDate to, boolean swapped) {
		this.type = type; this.from = from; this.to = to; this.swapped = swapped;
	}

	public static HistoryFilter of(String type, String from, String to) {
		TransactionType t = Arrays.stream(TransactionType.values())
				.filter(v -> v.name().equalsIgnoreCase(type == null ? "" : type.trim())).findFirst().orElse(null);
		LocalDate f = parse(from).orElse(null), u = parse(to).orElse(null);
		boolean swap = f != null && u != null && f.isAfter(u);
		return swap ? new HistoryFilter(t, u, f, true) : new HistoryFilter(t, f, u, false);
	}

	private static Optional<LocalDate> parse(String s) {
		if (s == null || s.isBlank()) return Optional.empty();
		try { return Optional.of(LocalDate.parse(s.trim())); } catch (DateTimeParseException e) { return Optional.empty(); }
	}

	public TransactionType getType() { return type; }
	public LocalDate getFrom() { return from; }
	public LocalDate getTo() { return to; }
	public boolean isSwapped() { return swapped; }
	public boolean isActive() { return type != null || from != null || to != null; }

	/** Values for the form fields ("" when not set). */
	public String getFromValue() { return from == null ? "" : from.toString(); }
	public String getToValue() { return to == null ? "" : to.toString(); }

	public List<TypeOption> getTypeOptions() {
		List<TypeOption> list = new ArrayList<>();
		list.add(new TypeOption("", "All types", type == null));
		for (TransactionType t : TransactionType.values())
			list.add(new TypeOption(t.name().toLowerCase(), t.getLabel(), t == type));
		return list;
	}
}
