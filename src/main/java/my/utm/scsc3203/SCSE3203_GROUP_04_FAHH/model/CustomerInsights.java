package my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.model;

import java.time.LocalDate;
import java.util.List;

import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.domain.Transaction;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.domain.Wallet;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.domain.DemoClock;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.domain.Fmt;

/** Everything the customer Insights page shows. Built by InsightsService; read-only. */
public class CustomerInsights {

	private final Wallet wallet;
	private final List<Kpi> kpis;
	private final List<SplitSegment> split;
	private final String splitSummary;
	private final List<MonthPoint> months;
	private final LineChart balanceChart;
	private final BarChart flowChart;
	private final HistoryFilter filter;
	private final List<Transaction> rows;

	public CustomerInsights(Wallet wallet, List<Kpi> kpis, List<SplitSegment> split, String splitSummary,
			List<MonthPoint> months, LineChart balanceChart, BarChart flowChart, HistoryFilter filter, List<Transaction> rows) {
		this.wallet = wallet; this.kpis = kpis; this.split = split; this.splitSummary = splitSummary;
		this.months = months;
		this.balanceChart = balanceChart; this.flowChart = flowChart; this.filter = filter; this.rows = rows;
	}

	public Wallet getWallet() { return wallet; }
	public List<Kpi> getKpis() { return kpis; }
	public List<SplitSegment> getSplit() { return split; }
	public String getSplitSummary() { return splitSummary; }
	/** The last 6 months, for the chart tables. */
	public List<MonthPoint> getMonths() { return months; }
	public LineChart getBalanceChart() { return balanceChart; }
	public BarChart getFlowChart() { return flowChart; }
	public HistoryFilter getFilter() { return filter; }
	public List<Transaction> getRows() { return rows; }
	public boolean hasRows() { return !rows.isEmpty(); }

	/** "Wallet W001 - read-only. Today is 30 Nov 2026." */
	public String getSubtitle() {
		return "Where your wallet money came from and where it went. Wallet " + wallet.getId() + ", read only.";
	}

	/** Latest day a date filter may pick. */
	public String getMaxDate() { return DemoClock.today().toString(); }
	public String getMinDate() { return wallet.getOpenedDate().toString(); }

	/** "5 of 15 transactions, 1 Oct 2026 to 30 Nov 2026" (plus the type when one is chosen). */
	public String getResultLine() {
		LocalDate from = filter.getFrom() == null ? wallet.getOpenedDate() : filter.getFrom();
		LocalDate to = filter.getTo() == null ? DemoClock.today() : filter.getTo();
		int total = wallet.getTransactions().size();
		String type = filter.getType() == null ? "" : " (" + filter.getType().getLabel() + ")";
		return rows.size() + " of " + total + (total == 1 ? " transaction" : " transactions") + type + ", "
				+ Fmt.date(from) + " to " + Fmt.date(to);
	}
}
