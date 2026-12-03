package my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.shared;

import java.time.LocalDate;

/** Fixed "today" for the prototype, so every date, day count and total always matches the sample data. */
public final class DemoClock {

	public static final LocalDate TODAY = LocalDate.of(2026, 11, 30);

	private DemoClock() { }

	public static LocalDate today() { return TODAY; }
}
