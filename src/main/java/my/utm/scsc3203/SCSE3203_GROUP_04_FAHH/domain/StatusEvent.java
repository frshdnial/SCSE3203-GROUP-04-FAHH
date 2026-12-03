package my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.domain;

import java.time.LocalDate;

import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.shared.Fmt;

/** One line in a wallet's status history, e.g. "Wallet frozen" with the reason and who did it. */
public class StatusEvent {

	private final LocalDate date;
	private final String title, detail, by;

	public StatusEvent(LocalDate date, String title, String detail, String by) {
		this.date = date; this.title = title; this.detail = detail; this.by = by;
	}

	public LocalDate getDate() { return date; }
	public String getTitle() { return title; }
	public String getDetail() { return detail; }
	public String getBy() { return by; }
	public String getDateText() { return Fmt.date(date); }
}
