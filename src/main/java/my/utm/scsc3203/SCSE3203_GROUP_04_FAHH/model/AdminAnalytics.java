package my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.model;

import java.util.ArrayList;
import java.util.List;

import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.domain.PayoutType;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.service.AnalyticsService;

/** Everything the admin analytics page shows. Built by AnalyticsService; read only. */
public class AdminAnalytics {

	/** One choice in the payout type drop-down. key "" means all types. */
	public record TypeOption(String key, String text, boolean selected) {}

	/** One month in the payout table. */
	public record PayoutMonth(String label, long count, String amountText) {}

	private final AnalyticsPeriod period;
	private final PayoutType type;
	private final List<Kpi> kpis;
	private final LineChart newWallets;
	private final boolean hasNewWallets;
	private final BarChart payouts;
	private final List<PayoutMonth> payoutMonths;
	private final boolean hasPayouts;
	private final List<HBar> payoutsByType;
	private final List<HBar> moneyUsed;
	private final String moneyUsedSummary;
	private final List<DormantRow> dormant;

	public AdminAnalytics(AnalyticsPeriod period, PayoutType type, List<Kpi> kpis, LineChart newWallets, boolean hasNewWallets,
			BarChart payouts, List<PayoutMonth> payoutMonths, boolean hasPayouts, List<HBar> payoutsByType,
			List<HBar> moneyUsed, String moneyUsedSummary, List<DormantRow> dormant) {
		this.period = period; this.type = type; this.kpis = kpis; this.newWallets = newWallets;
		this.hasNewWallets = hasNewWallets; this.payouts = payouts; this.payoutMonths = payoutMonths;
		this.hasPayouts = hasPayouts; this.payoutsByType = payoutsByType; this.moneyUsed = moneyUsed;
		this.moneyUsedSummary = moneyUsedSummary; this.dormant = dormant;
	}

	public AnalyticsPeriod getPeriod() { return period; }
	public List<Kpi> getKpis() { return kpis; }
	public LineChart getNewWallets() { return newWallets; }
	public boolean isHasNewWallets() { return hasNewWallets; }
	public BarChart getPayouts() { return payouts; }
	public List<PayoutMonth> getPayoutMonths() { return payoutMonths; }
	public boolean isHasPayouts() { return hasPayouts; }
	public List<HBar> getPayoutsByType() { return payoutsByType; }
	public List<HBar> getMoneyUsed() { return moneyUsed; }
	public boolean isHasMoneyUsed() { return !moneyUsed.isEmpty(); }
	public String getMoneyUsedSummary() { return moneyUsedSummary; }
	public List<DormantRow> getDormant() { return dormant; }
	public boolean isHasDormant() { return !dormant.isEmpty(); }

	public boolean isFiltered() { return type != null || period.getRange() != AnalyticsPeriod.Range.SIX_MONTHS; }

	/** "Showing Jun 2026 to Nov 2026, all payout types." */
	public String getResultLine() {
		return "Showing " + period.getLabel() + ", " + (type == null ? "all payout types" : type.getLabel().toLowerCase()
				+ " payouts only") + ".";
	}

	/** "Payouts by type" or "Medical claim payouts" */
	public String getPayoutTypeTitle() { return type == null ? "Payouts by type" : type.getLabel() + " payouts"; }

	public List<TypeOption> getTypeOptions() {
		List<TypeOption> list = new ArrayList<>();
		list.add(new TypeOption("", "All payout types", type == null));
		for (PayoutType t : PayoutType.values()) list.add(new TypeOption(t.name().toLowerCase(), t.getLabel(), t == type));
		return list;
	}

	public String getMinMonth() { return AnalyticsService.FIRST_MONTH.toString(); }
	public String getMaxMonth() { return AnalyticsService.thisMonth().toString(); }
}
