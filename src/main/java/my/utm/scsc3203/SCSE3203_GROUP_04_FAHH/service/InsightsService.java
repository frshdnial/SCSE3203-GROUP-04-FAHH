package my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Service;

import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.domain.Transaction;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.domain.TransactionType;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.domain.Wallet;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.model.User;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.domain.DemoClock;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.domain.Fmt;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.model.BarChart;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.model.CustomerInsights;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.model.HistoryFilter;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.model.Kpi;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.model.LineChart;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.model.MonthPoint;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.model.SplitSegment;

/** M5: analytics for the signed-in customer's wallet (W001 in this prototype). Read only. */
@Service
public class InsightsService {

	public static final int MONTHS = 6;

	/** Width of the split bar's viewBox, and the gap left between its parts. */
	static final double SPLIT_WIDTH = 1000, SPLIT_GAP = 4;

	private final MockDataService data;

	public InsightsService(MockDataService data) { this.data = data; }

	public CustomerInsights insights(User customer, String type, String from, String to) {
		Wallet w = data.walletOf(customer);
		HistoryFilter filter = HistoryFilter.of(type, from, to);
		List<MonthPoint> months = lastMonths(w);
		LineChart balance = new LineChart(months.stream().map(MonthPoint::getEndBalanceValue).toList(), false,
				balanceSummary(months));
		BarChart flow = new BarChart(months.stream().map(m -> new BarChart.MonthBars(m.getMonth(), List.of(
				new BarChart.BarValue("Received", m.getReceived(), m.getReceivedText(), "s-in"),
				new BarChart.BarValue("Used", m.getUsed(), m.getUsedText(), "s-out")))).toList(), flowSummary(months));
		return new CustomerInsights(w, kpis(w), split(w), splitSummary(w), months, balance, flow, filter,
				history(w, filter));
	}

	// ---------------------------------------------------------------- KPIs

	private List<Kpi> kpis(Wallet w) {
		return List.of(
				new Kpi("Total received", w.getTotalReceivedText(), count(w, TransactionType.PAYOUT, "payout"), "s-in"),
				new Kpi("Current balance", w.getBalanceText(), "As of " + Fmt.date(DemoClock.today()), "s-left"),
				new Kpi("Withdrawn", Fmt.money(total(w, TransactionType.WITHDRAWAL)),
						count(w, TransactionType.WITHDRAWAL, "withdrawal") + " to your bank", "s-wd"),
				new Kpi("Reinvested", Fmt.money(total(w, TransactionType.REINVESTMENT)),
						count(w, TransactionType.REINVESTMENT, "reinvestment"), "s-re"),
				new Kpi("Donated", Fmt.money(total(w, TransactionType.DONATION)),
						count(w, TransactionType.DONATION, "donation"), "s-do"));
	}

	private static BigDecimal total(Wallet w, TransactionType t) {
		return w.getTransactions().stream().filter(x -> x.getType() == t).map(Transaction::getAmount)
				.reduce(BigDecimal.ZERO, BigDecimal::add);
	}

	/** "3 withdrawals" */
	private static String count(Wallet w, TransactionType t, String noun) {
		long n = w.getTransactions().stream().filter(x -> x.getType() == t).count();
		return n + " " + noun + (n == 1 ? "" : "s");
	}

	// ---------------------------------------------------------------- where the money went

	/**
	 * Withdrawn, donated, reinvested and still in wallet, as shares of everything received.
	 * Donated sits between withdrawn and reinvested so the blue and purple parts never touch
	 * (they are hard to tell apart for colour-blind readers).
	 */
	private List<SplitSegment> split(Wallet w) {
		BigDecimal received = w.getTotalReceived();
		List<Part> parts = List.of(
				new Part("Withdrawn", total(w, TransactionType.WITHDRAWAL), "s-wd"),
				new Part("Donated", total(w, TransactionType.DONATION), "s-do"),
				new Part("Reinvested", total(w, TransactionType.REINVESTMENT), "s-re"),
				new Part("Still in wallet", w.getBalance().max(BigDecimal.ZERO), "s-left"));
		List<SplitSegment> list = new ArrayList<>();
		double x = 0;
		for (Part p : parts) {
			double share = received.signum() == 0 ? 0
					: p.amount().divide(received, 6, RoundingMode.HALF_UP).doubleValue();
			double width = share * SPLIT_WIDTH;
			double drawn = Math.max(width - SPLIT_GAP, width > 0 ? 2 : 0);
			list.add(new SplitSegment(p.label(), p.amount(), share, x, drawn, p.seriesClass()));
			x += width;
		}
		return list;
	}

	private record Part(String label, BigDecimal amount, String seriesClass) {}

	private String splitSummary(Wallet w) {
		BigDecimal received = w.getTotalReceived();
		if (received.signum() == 0) return "No money has been paid into this wallet yet.";
		int usedPct = w.getTotalUsed().multiply(BigDecimal.valueOf(100)).divide(received, 0, RoundingMode.HALF_UP)
				.intValue();
		if (w.getTotalUsed().signum() == 0)
			return "Of the " + w.getTotalReceivedText() + " you received, you have not used any yet. It is all still in your wallet.";
		List<String> used = new ArrayList<>();
		addPart(used, w, TransactionType.WITHDRAWAL, " withdrawn");
		addPart(used, w, TransactionType.REINVESTMENT, " reinvested");
		addPart(used, w, TransactionType.DONATION, " donated");
		return "Of the " + w.getTotalReceivedText() + " you received, you used " + usedPct + "%: " + joinAnd(used) + ". "
				+ w.getBalanceText() + " (" + (100 - usedPct) + "%) is still in your wallet.";
	}

	/** Adds "RM 1,000.00 withdrawn" only when the amount is above zero, so the sentence skips empty parts. */
	private void addPart(List<String> parts, Wallet w, TransactionType type, String verb) {
		BigDecimal amount = total(w, type);
		if (amount.signum() > 0) parts.add(Fmt.money(amount) + verb);
	}

	/** "a", "a and b", "a, b and c". */
	private static String joinAnd(List<String> parts) {
		if (parts.size() == 1) return parts.get(0);
		return String.join(", ", parts.subList(0, parts.size() - 1)) + " and " + parts.get(parts.size() - 1);
	}

	// ---------------------------------------------------------------- monthly figures

	/** The last 6 months up to today, oldest first. */
	private List<MonthPoint> lastMonths(Wallet w) {
		YearMonth last = YearMonth.from(DemoClock.today());
		List<MonthPoint> list = new ArrayList<>();
		for (int i = MONTHS - 1; i >= 0; i--) {
			YearMonth m = last.minusMonths(i);
			BigDecimal in = BigDecimal.ZERO, out = BigDecimal.ZERO, balance = BigDecimal.ZERO;
			for (Transaction t : w.getTransactions()) {
				YearMonth tm = YearMonth.from(t.getDate());
				BigDecimal signed = t.isCredit() ? t.getAmount() : t.getAmount().negate();
				if (!tm.isAfter(m)) balance = balance.add(signed);
				if (tm.equals(m)) {
					if (t.isCredit()) in = in.add(t.getAmount());
					else out = out.add(t.getAmount());
				}
			}
			list.add(new MonthPoint(m, in, out, balance));
		}
		return list;
	}

	private static String balanceSummary(List<MonthPoint> months) {
		MonthPoint high = months.stream().max(Comparator.comparing(MonthPoint::getEndBalance)).orElseThrow();
		MonthPoint low = months.stream().min(Comparator.comparing(MonthPoint::getEndBalance)).orElseThrow();
		MonthPoint last = months.get(months.size() - 1);
		return "Your balance was highest at the end of " + high.getLabel() + " (" + high.getEndBalanceText()
				+ ") and lowest at the end of " + low.getLabel() + " (" + low.getEndBalanceText() + "). It ended "
				+ last.getLabel() + " at " + last.getEndBalanceText() + ".";
	}

	private static String flowSummary(List<MonthPoint> months) {
		MonthPoint most = months.stream().max(Comparator.comparing(MonthPoint::getReceived)).orElseThrow();
		long usedMore = months.stream().filter(MonthPoint::isUsedMore).count();
		String received = "You received the most in " + most.getLabel() + " (" + most.getReceivedText() + "). ";
		if (usedMore == 0) return received + "In each of the last " + months.size() + " months, you used no more than you received.";
		return received + "You used more than you received in " + usedMore + " of the last " + months.size() + " months.";
	}

	// ---------------------------------------------------------------- history table

	private List<Transaction> history(Wallet w, HistoryFilter f) {
		return w.getTransactions().stream()
				.filter(t -> f.getType() == null || t.getType() == f.getType())
				.filter(t -> f.getFrom() == null || !t.getDate().isBefore(f.getFrom()))
				.filter(t -> f.getTo() == null || !t.getDate().isAfter(f.getTo()))
				.toList();
	}
}
