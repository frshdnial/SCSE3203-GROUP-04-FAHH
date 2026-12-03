package my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.function.Predicate;

import org.springframework.stereotype.Service;

import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.domain.PayoutType;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.domain.Transaction;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.domain.TransactionType;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.domain.Wallet;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.domain.DemoClock;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.domain.Fmt;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.model.AdminAnalytics;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.model.AnalyticsPeriod;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.model.BarChart;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.model.DormantRow;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.model.HBar;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.model.Kpi;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.model.LineChart;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.model.MonthValue;

/** M5: wallet analytics across every customer, for admins. Read only. */
@Service
public class AnalyticsService {

	/** The earliest month a custom range can start (the first sample wallet opened in May 2025). */
	public static final YearMonth FIRST_MONTH = YearMonth.of(2025, 5);

	private final MockDataService data;

	public AnalyticsService(MockDataService data) { this.data = data; }

	public static YearMonth thisMonth() { return YearMonth.from(DemoClock.today()); }

	public AdminAnalytics analytics(String range, String type, String from, String to) {
		AnalyticsPeriod period = AnalyticsPeriod.of(range, from, to);
		PayoutType payoutType = Arrays.stream(PayoutType.values())
				.filter(t -> t.name().equalsIgnoreCase(type == null ? "" : type.trim())).findFirst().orElse(null);
		List<Wallet> wallets = data.allWallets();
		List<Transaction> inPeriod = wallets.stream().flatMap(w -> w.getTransactions().stream())
				.filter(t -> period.contains(YearMonth.from(t.getDate()))).toList();
		Predicate<Transaction> isPayout = t -> t.getType() == TransactionType.PAYOUT
				&& (payoutType == null || t.getPayoutType() == payoutType);
		List<Transaction> payouts = inPeriod.stream().filter(isPayout).toList();

		List<MonthValue> opened = period.getMonths().stream().map(m -> {
			long n = wallets.stream().filter(w -> YearMonth.from(w.getOpenedDate()).equals(m)).count();
			return new MonthValue(m, BigDecimal.valueOf(n), n + (n == 1 ? " wallet" : " wallets"));
		}).toList();
		long openedTotal = opened.stream().mapToLong(v -> v.value().longValue()).sum();

		List<AdminAnalytics.PayoutMonth> payoutMonths = new ArrayList<>();
		List<BarChart.MonthBars> bars = new ArrayList<>();
		for (YearMonth m : period.getMonths()) {
			List<Transaction> month = payouts.stream().filter(t -> YearMonth.from(t.getDate()).equals(m)).toList();
			BigDecimal sum = sum(month);
			payoutMonths.add(new AdminAnalytics.PayoutMonth(MonthValue.label(m), month.size(), Fmt.money(sum)));
			bars.add(new BarChart.MonthBars(m, List.of(new BarChart.BarValue("Paid out", sum, Fmt.money(sum), "s-in"))));
		}

		return new AdminAnalytics(period, payoutType, kpis(wallets, period, payouts, payoutType),
				new LineChart(opened, true, newWalletsSummary(opened, openedTotal, period)), openedTotal > 0,
				new BarChart(bars, payoutSummary(payouts, payoutMonths, period)), payoutMonths, !payouts.isEmpty(),
				payoutsByType(payouts, payoutType), moneyUsed(inPeriod), moneyUsedSummary(inPeriod, period),
				dormant());
	}

	// ---------------------------------------------------------------- KPIs

	private List<Kpi> kpis(List<Wallet> wallets, AnalyticsPeriod period, List<Transaction> payouts, PayoutType type) {
		long active = wallets.stream().filter(Wallet::isActive).count();
		long frozen = wallets.stream().filter(Wallet::isFrozen).count();
		long closed = wallets.stream().filter(Wallet::isClosed).count();
		long dormant = wallets.stream().filter(Wallet::isDormant).count();
		BigDecimal held = wallets.stream().map(Wallet::getBalance).reduce(BigDecimal.ZERO, BigDecimal::add);
		long withMoney = wallets.stream().filter(w -> w.getBalance().signum() > 0).count();
		String kind = type == null ? "payout" : type.getLabel().toLowerCase() + " payout";
		return List.of(
				new Kpi("Total wallets", String.valueOf(wallets.size()),
						active + " active, " + frozen + " frozen, " + closed + " closed", "s-ink"),
				new Kpi("Active wallets", String.valueOf(active), percent(active, wallets.size()) + " of all wallets", "s-in"),
				new Kpi("Dormant wallets", String.valueOf(dormant),
						"Active, no activity for over " + Wallet.DORMANT_AFTER_DAYS + " days", "s-out"),
				new Kpi("Total funds held", Fmt.money(held), "Across " + withMoney + " wallets with money", "s-left"),
				new Kpi("Paid out this period", Fmt.money(sum(payouts)),
						payouts.size() + " " + kind + (payouts.size() == 1 ? "" : "s") + ", " + period.getLabel(),
						"s-wd"));
	}

	private static String percent(long part, long whole) {
		return whole == 0 ? "0%" : Math.round(part * 100.0 / whole) + "%";
	}

	private static BigDecimal sum(List<Transaction> list) {
		return list.stream().map(Transaction::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
	}

	// ---------------------------------------------------------------- chart summaries

	private static String newWalletsSummary(List<MonthValue> opened, long total, AnalyticsPeriod period) {
		if (total == 0) return "No wallets were opened " + period.getPhrase() + ".";
		String opened1 = total + (total == 1 ? " new wallet was" : " new wallets were") + " opened " + period.getPhrase() + ".";
		MonthValue busiest = opened.stream().max(Comparator.comparing(MonthValue::value)).orElseThrow();
		long tied = opened.stream().filter(v -> v.value().compareTo(busiest.value()) == 0).count();
		if (total == 1 || tied > 1) return opened1;
		return opened1 + " The busiest month was " + busiest.getLabel() + " (" + busiest.valueText() + ").";
	}

	private static String payoutSummary(List<Transaction> payouts, List<AdminAnalytics.PayoutMonth> months,
			AnalyticsPeriod period) {
		if (payouts.isEmpty()) return "No payouts were made " + period.getPhrase() + ".";
		BigDecimal best = BigDecimal.ZERO;
		YearMonth bestMonth = period.getFrom();
		for (YearMonth m : period.getMonths()) {
			BigDecimal s = sum(payouts.stream().filter(t -> YearMonth.from(t.getDate()).equals(m)).toList());
			if (s.compareTo(best) > 0) { best = s; bestMonth = m; }
		}
		String total = Fmt.money(sum(payouts)) + " was paid into wallets in " + payouts.size()
				+ (payouts.size() == 1 ? " payout " : " payouts ") + period.getPhrase() + ".";
		if (months.size() == 1) return total;
		return total + " The highest month was " + MonthValue.label(bestMonth) + " (" + Fmt.money(best) + ").";
	}

	// ---------------------------------------------------------------- horizontal bars

	private List<HBar> payoutsByType(List<Transaction> payouts, PayoutType only) {
		BigDecimal total = sum(payouts);
		List<PayoutType> types = only == null ? List.of(PayoutType.values()) : List.of(only);
		List<BigDecimal> sums = types.stream()
				.map(t -> sum(payouts.stream().filter(x -> x.getPayoutType() == t).toList())).toList();
		BigDecimal max = sums.stream().max(Comparator.naturalOrder()).orElse(BigDecimal.ZERO);
		List<HBar> list = new ArrayList<>();
		for (int i = 0; i < types.size(); i++) {
			PayoutType t = types.get(i);
			long n = payouts.stream().filter(x -> x.getPayoutType() == t).count();
			list.add(new HBar(t.getLabel(), Fmt.money(sums.get(i)),
					n + (n == 1 ? " payout" : " payouts") + ", " + share(sums.get(i), total) + " of the total",
					length(sums.get(i), max), "s-in"));
		}
		return list;
	}

	/** Withdrawn, reinvested and donated in the period. Empty when nothing was used. */
	private List<HBar> moneyUsed(List<Transaction> inPeriod) {
		List<TransactionType> types = List.of(TransactionType.WITHDRAWAL, TransactionType.REINVESTMENT,
				TransactionType.DONATION);
		List<String> labels = List.of("Withdrawn", "Reinvested", "Donated");
		List<String> classes = List.of("s-wd", "s-re", "s-do");
		List<BigDecimal> sums = types.stream()
				.map(t -> sum(inPeriod.stream().filter(x -> x.getType() == t).toList())).toList();
		BigDecimal total = sums.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
		if (total.signum() == 0) return List.of();
		BigDecimal max = sums.stream().max(Comparator.naturalOrder()).orElseThrow();
		List<HBar> list = new ArrayList<>();
		for (int i = 0; i < types.size(); i++) {
			TransactionType t = types.get(i);
			long n = inPeriod.stream().filter(x -> x.getType() == t).count();
			list.add(new HBar(labels.get(i), Fmt.money(sums.get(i)), n + (n == 1 ? " time" : " times") + ", "
					+ share(sums.get(i), total) + " of money used", length(sums.get(i), max), classes.get(i)));
		}
		return list;
	}

	private static String moneyUsedSummary(List<Transaction> inPeriod, AnalyticsPeriod period) {
		BigDecimal used = sum(inPeriod.stream().filter(t -> !t.isCredit()).toList());
		return "Customers moved " + Fmt.money(used) + " out of their wallets " + period.getPhrase()
				+ ". The payout type filter does not change this list.";
	}

	private static String share(BigDecimal part, BigDecimal total) {
		if (total.signum() == 0) return "0%";
		return part.multiply(BigDecimal.valueOf(100)).divide(total, 0, RoundingMode.HALF_UP) + "%";
	}

	private static double length(BigDecimal part, BigDecimal max) {
		return max.signum() == 0 ? 0 : part.divide(max, 4, RoundingMode.HALF_UP).doubleValue();
	}

	// ---------------------------------------------------------------- dormant wallets

	/** Longest inactive first (MockDataService already sorts them). */
	private List<DormantRow> dormant() { return data.dormantWallets().stream().map(DormantRow::new).toList(); }
}
