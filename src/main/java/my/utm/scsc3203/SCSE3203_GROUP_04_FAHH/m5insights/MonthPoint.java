package my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.m5insights;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.shared.Fmt;

/** One month in the charts: money in, money out, and the balance at the end of the month. */
public class MonthPoint {

	private static final DateTimeFormatter SHORT = DateTimeFormatter.ofPattern("MMM", Locale.ENGLISH);
	private static final DateTimeFormatter LONG = DateTimeFormatter.ofPattern("MMM yyyy", Locale.ENGLISH);

	private final YearMonth month;
	private final BigDecimal received, used, endBalance;

	MonthPoint(YearMonth month, BigDecimal received, BigDecimal used, BigDecimal endBalance) {
		this.month = month; this.received = received; this.used = used; this.endBalance = endBalance;
	}

	public YearMonth getMonth() { return month; }
	public BigDecimal getReceived() { return received; }
	public BigDecimal getUsed() { return used; }
	public BigDecimal getEndBalance() { return endBalance; }

	/** "Nov" */
	public String getShortLabel() { return month.format(SHORT); }
	/** "Nov 2026" */
	public String getLabel() { return month.format(LONG); }
	public String getReceivedText() { return Fmt.money(received); }
	public String getUsedText() { return Fmt.money(used); }
	public String getEndBalanceText() { return Fmt.money(endBalance); }
	/** "+ RM 500.00" or "- RM 1,200.00" */
	public String getNetText() {
		BigDecimal net = received.subtract(used);
		return (net.signum() < 0 ? "- " : "+ ") + Fmt.money(net.abs());
	}
	public boolean isUsedMore() { return used.compareTo(received) > 0; }
}
