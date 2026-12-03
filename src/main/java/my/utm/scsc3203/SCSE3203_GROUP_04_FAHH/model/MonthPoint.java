package my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.model;

import java.math.BigDecimal;
import java.time.YearMonth;

import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.domain.Fmt;

/** One month in the charts: money in, money out, and the balance at the end of the month. */
public class MonthPoint {

	private final YearMonth month;
	private final BigDecimal received, used, endBalance;

	public MonthPoint(YearMonth month, BigDecimal received, BigDecimal used, BigDecimal endBalance) {
		this.month = month; this.received = received; this.used = used; this.endBalance = endBalance;
	}

	public YearMonth getMonth() { return month; }
	public BigDecimal getReceived() { return received; }
	public BigDecimal getUsed() { return used; }
	public BigDecimal getEndBalance() { return endBalance; }

	/** "Nov" */
	public String getShortLabel() { return MonthValue.shortLabel(month); }
	/** "Nov 2026" */
	public String getLabel() { return MonthValue.label(month); }
	public String getReceivedText() { return Fmt.money(received); }
	public String getUsedText() { return Fmt.money(used); }
	public String getEndBalanceText() { return Fmt.money(endBalance); }
	/** "+ RM 500.00" or "- RM 1,200.00" */
	public String getNetText() {
		BigDecimal net = received.subtract(used);
		return (net.signum() < 0 ? "- " : "+ ") + Fmt.money(net.abs());
	}
	public MonthValue getEndBalanceValue() { return new MonthValue(month, endBalance, getEndBalanceText()); }
	public boolean isUsedMore() { return used.compareTo(received) > 0; }
}
