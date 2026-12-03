package my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.domain;

import java.time.LocalDate;

import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.shared.Fmt;

/** One line in a wallet's status history, e.g. "Wallet frozen" with the reason and who did it. */
public class StatusEvent {

	private final LocalDate date;
	private final String title, detail, by, tone;

	/** tone is a colour class from m1m5.css: t-ok, t-bad, t-mute or t-info. */
	public StatusEvent(LocalDate date, String title, String detail, String by, String tone) {
		this.date = date; this.title = title; this.detail = detail; this.by = by; this.tone = tone;
	}

	public StatusEvent(LocalDate date, String title, String detail, String by) {
		this(date, title, detail, by, "t-info");
	}

	public LocalDate getDate() { return date; }
	public String getTitle() { return title; }
	public String getDetail() { return detail; }
	public String getBy() { return by; }
	public String getTone() { return tone; }
	public String getDateText() { return Fmt.date(date); }
	/** "10 May 2026 - Nurul Izzati" */
	public String getMetaText() { return getDateText() + " - " + by; }
}
