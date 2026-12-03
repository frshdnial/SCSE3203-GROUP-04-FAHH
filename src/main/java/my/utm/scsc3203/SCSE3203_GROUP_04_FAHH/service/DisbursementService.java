package my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.stereotype.Service;

import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.domain.Disbursement.Status;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.domain.DemoClock;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.domain.Attempt;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.domain.Disbursement;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.domain.Fmt;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.model.Kpi;

/**
 * M6: Disbursement &amp; Performance Analytics. Front end only: sample payouts kept in memory, so the pages
 * can show the whole flow (system processing, automatic retries, failed queue, manual retry, dashboard).
 */
@Service
public class DisbursementService {

	/** Target: money should reach the wallet within this many minutes of approval. */
	public static final int SLA_MINUTES = 30;
	/** The system tries this many times before a payout goes to the failed queue. */
	public static final int MAX_AUTO_ATTEMPTS = 3;
	/** The prototype's "now": 30 Nov 2026, 5:30 pm. */
	public static final LocalDateTime NOW = DemoClock.TODAY.atTime(17, 30);

	static final String SYSTEM = "Etiqa+ system";
	static final String TIMEOUT = "Bank gateway timeout";
	static final String UNAVAILABLE = "Bank service unavailable";
	static final String REJECTED = "Account details rejected by bank";

	private final List<Disbursement> all = new ArrayList<>();
	private LocalDateTime clock = NOW;

	public DisbursementService() { seed(); }

	// ------------------------------------------------------------------ sample data

	private static LocalDateTime t(String iso) { return LocalDateTime.parse(iso); }

	private Disbursement add(String id, String payout, String name, String wallet, String product, String amount,
			String bank, String acct, String approved, String plannedFailure) {
		Disbursement d = new Disbursement(id, payout, name, wallet, product, amount, bank, acct, t(approved), plannedFailure);
		all.add(d);
		return d;
	}

	/** Credited on the first try after the given number of minutes. */
	private void credited(String id, String payout, String name, String wallet, String product, String amount,
			String bank, String acct, String approved, int minutes) {
		Disbursement d = add(id, payout, name, wallet, product, amount, bank, acct, approved, null);
		d.log(new Attempt(1, d.getApprovedAt().plusMinutes(minutes), true, "", SYSTEM));
	}

	/** Failed on {@code failures} automatic tries, then credited on the next one. */
	private void creditedAfterRetries(String id, String payout, String name, String wallet, String product, String amount,
			String bank, String acct, String approved, String reason, int successAfter) {
		Disbursement d = add(id, payout, name, wallet, product, amount, bank, acct, approved, null);
		d.log(new Attempt(1, d.getApprovedAt().plusMinutes(1), false, reason, SYSTEM));
		d.log(new Attempt(2, d.getApprovedAt().plusMinutes(4), false, reason, SYSTEM + " (auto retry)"));
		d.log(new Attempt(3, d.getApprovedAt().plusMinutes(successAfter), true, "", SYSTEM + " (auto retry)"));
	}

	/** Three automatic tries failed, so it waits in the failed queue. */
	private void failed(String id, String payout, String name, String wallet, String product, String amount,
			String bank, String acct, String approved, String reason) {
		Disbursement d = add(id, payout, name, wallet, product, amount, bank, acct, approved, null);
		d.log(new Attempt(1, d.getApprovedAt().plusMinutes(1), false, reason, SYSTEM));
		d.log(new Attempt(2, d.getApprovedAt().plusMinutes(4), false, reason, SYSTEM + " (auto retry)"));
		d.log(new Attempt(3, d.getApprovedAt().plusMinutes(9), false, reason, SYSTEM + " (auto retry)"));
		d.setStatus(Status.FAILED);
	}

	private void seed() {
		credited("DB-1001", "PR-1041", "Ahmad Faiz bin Ismail", "W002", "Medical claim", "3200.00", "Maybank", "162104893321", "2026-11-24T09:05", 7);
		credited("DB-1002", "PR-1042", "Tan Siew Lan", "W003", "Takaful dividend", "480.00", "CIMB Bank", "7061234501", "2026-11-24T10:40", 5);
		credited("DB-1003", "PR-1043", "Rajendran a/l Muniandy", "W004", "Death benefit", "50000.00", "Public Bank", "3187654321", "2026-11-24T14:15", 22);
		credited("DB-1004", "PR-1044", "Siti Hajar binti Kamal", "W005", "Medical claim", "1150.00", "RHB Bank", "21412300988", "2026-11-25T08:50", 6);
		credited("DB-1005", "PR-1045", "Wong Jia Hui", "W006", "Maturity benefit", "8900.00", "Hong Leong Bank", "14400123456", "2026-11-25T11:20", 9);
		credited("DB-1006", "PR-1046", "Muhammad Haziq bin Rosli", "W007", "Medical claim", "2760.00", "Maybank", "514320011223", "2026-11-25T15:35", 41);
		credited("DB-1007", "PR-1047", "Kavitha a/p Subramaniam", "W008", "Takaful dividend", "620.00", "AmBank", "8881012345", "2026-11-26T09:30", 4);
		credited("DB-1008", "PR-1048", "Lim Boon Keat", "W009", "Maturity benefit", "21300.00", "CIMB Bank", "7011987654", "2026-11-26T13:10", 18);
		credited("DB-1009", "PR-1049", "Nurul Ain binti Hassan", "W010", "Medical claim", "940.00", "Bank Islam", "12012001234", "2026-11-27T10:05", 8);
		credited("DB-1010", "PR-1050", "Mohd Firdaus bin Abdullah", "W011", "Death benefit", "35000.00", "Maybank", "112233445566", "2026-11-27T16:45", 27);
		failed("DB-1018", "PR-1058", "Wong Jia Hui", "W006", "Medical claim", "780.00", "AmBank", "8881099001", "2026-11-27T12:00", REJECTED);
		credited("DB-1011", "PR-1051", "Nur Aisyah binti Rahman", "W001", "Medical claim", "1800.00", "Maybank", "162104110987", "2026-11-28T09:15", 6);
		credited("DB-1012", "PR-1052", "Priya a/p Ramesh", "W014", "Takaful dividend", "410.00", "Public Bank", "3199881122", "2026-11-29T11:00", 11);
		failed("DB-1014", "PR-1054", "Zulkifli bin Omar", "W013", "Death benefit", "42000.00", "Maybank", "112299887766", "2026-11-29T14:20", TIMEOUT);
		creditedAfterRetries("DB-1013", "PR-1053", "Ong Kah Seng", "W015", "Maturity benefit", "15600.00", "RHB Bank", "21400987654", "2026-11-30T08:40", UNAVAILABLE, 17);
		failed("DB-1015", "PR-1055", "Chong Wei Lun", "W012", "Medical claim", "1320.00", "CIMB Bank", "7059912345", "2026-11-30T09:50", REJECTED);
		failed("DB-1016", "PR-1056", "Aminah binti Yusof", "W016", "Takaful dividend", "560.00", "Bank Simpanan Nasional", "1234567891014", "2026-11-30T11:25", UNAVAILABLE);
		failed("DB-1017", "PR-1057", "Daniel Lim Wei Ming", "W017", "Medical claim", "2150.00", "Maybank", "164400221133", "2026-11-30T13:05", TIMEOUT);
		Disbursement r = add("DB-1019", "PR-1059", "Priya a/p Ramesh", "W014", "Medical claim", "1640.00", "Public Bank", "3199660011", "2026-11-30T17:02", null);
		r.log(new Attempt(1, t("2026-11-30T17:03"), false, UNAVAILABLE, SYSTEM));
		r.log(new Attempt(2, t("2026-11-30T17:06"), false, UNAVAILABLE, SYSTEM + " (auto retry)"));
		r.setStatus(Status.RETRYING);
		add("DB-1020", "PR-1060", "Kavitha a/p Subramaniam", "W008", "Maturity benefit", "9750.00", "AmBank", "8881012345", "2026-11-30T17:20", null);
		add("DB-1021", "PR-1061", "Tan Siew Lan", "W003", "Death benefit", "25000.00", "CIMB Bank", "7061234501", "2026-11-30T17:24", TIMEOUT);
		all.sort(Comparator.comparing(Disbursement::getApprovedAt).reversed());
	}

	// ------------------------------------------------------------------ reading

	public synchronized List<Disbursement> all() { return new ArrayList<>(all); }

	public synchronized List<Disbursement> byStatus(String status) {
		return all.stream().filter(d -> "ALL".equals(status) || d.getStatus().name().equals(status)).toList();
	}

	public synchronized long count(Status s) { return all.stream().filter(d -> d.getStatus() == s).count(); }

	public synchronized Optional<Disbursement> find(String id) {
		return all.stream().filter(d -> d.getId().equalsIgnoreCase(id)).findFirst();
	}

	/** Filter tabs of the log page: key, label, count. */
	public synchronized List<Tab> statusTabs() {
		List<Tab> tabs = new ArrayList<>();
		tabs.add(new Tab("ALL", "All", all.size()));
		for (Status s : Status.values()) tabs.add(new Tab(s.name(), s.getLabel(), count(s)));
		return tabs;
	}

	public record Tab(String key, String label, long count) { }

	// ------------------------------------------------------------------ actions (UC601, UC602)

	private LocalDateTime tick(int minutes) { clock = clock.plusMinutes(minutes); return clock; }

	/** UC601: the system picks up every payout that is still waiting and sends it to the gateway. */
	public synchronized String processWaiting() {
		int credited = 0, failed = 0;
		for (Disbursement d : all) {
			if (!d.isOpen()) continue;
			if (d.getPlannedFailure() == null) {
				d.log(new Attempt(d.getAttemptCount() + 1, tick(1), true, "", d.getAttemptCount() == 0 ? SYSTEM : SYSTEM + " (auto retry)"));
				credited++;
			} else {
				while (d.getAttemptCount() < MAX_AUTO_ATTEMPTS) {
					int n = d.getAttemptCount() + 1;
					d.log(new Attempt(n, tick(n == 1 ? 1 : 3), false, d.getPlannedFailure(), n == 1 ? SYSTEM : SYSTEM + " (auto retry)"));
				}
				d.setStatus(Status.FAILED);
				failed++;
			}
		}
		if (credited + failed == 0) return "Nothing is waiting. Every approved payout has been processed.";
		String msg = credited + (credited == 1 ? " payout credited" : " payouts credited");
		if (failed > 0) msg += ", " + failed + (failed == 1 ? " moved" : " moved") + " to the failed queue after " + MAX_AUTO_ATTEMPTS + " tries";
		return msg + ".";
	}

	/** Result of a manual retry. */
	public record RetryResult(boolean ok, String message) { }

	/** UC602: the officer retries a failed payout. Amount and wallet stay exactly as approved. */
	public synchronized RetryResult retry(String id, String officer, String note) {
		Disbursement d = find(id).orElse(null);
		if (d == null) return new RetryResult(false, "Disbursement not found.");
		if (!d.isFailed()) return new RetryResult(false, d.getId() + " is not in the failed queue.");
		int n = d.getAttemptCount() + 1;
		String by = "Retry by " + officer + (note == null || note.isBlank() ? "" : " (" + note.trim() + ")");
		if (REJECTED.equals(d.getFailReason())) {
			d.log(new Attempt(n, tick(2), false, REJECTED, by));
			return new RetryResult(false, "Retry failed again: " + REJECTED
					+ ". Ask the customer to confirm the bank account, then retry.");
		}
		d.log(new Attempt(n, tick(2), true, "", by));
		return new RetryResult(true, d.getId() + " credited to wallet " + d.getWalletId() + ".");
	}

	// ------------------------------------------------------------------ UC603: performance

	public record Kpi(String label, String value, String note, String css) { }

	public record ReasonBar(String label, String countText, String note, double length) {
		public String getWidthText() { return Math.round(length * 100) + "%"; }
	}

	public record DayBar(String label, int credited, int failed, int open, double creditedPct, double failedPct, double openPct) {
		public String getCreditedHeight() { return Math.round(creditedPct) + "%"; }
		public String getFailedHeight() { return Math.round(failedPct) + "%"; }
		public String getOpenHeight() { return Math.round(openPct) + "%"; }
		public int getTotal() { return credited + failed + open; }
		public String getTitle() { return label + ": " + credited + " credited, " + failed + " failed, " + open + " open"; }
	}

	public synchronized Performance performance() {
		List<Disbursement> credited = all.stream().filter(Disbursement::isCredited).toList();
		long failed = count(Status.FAILED);
		long finished = credited.size() + failed;
		double avg = credited.stream().mapToLong(Disbursement::getTurnaroundMinutes).average().orElse(0);
		long slow = all.stream().filter(Disbursement::isSlaBreached).count();
		String rate = finished == 0 ? "-" : Math.round(credited.size() * 100.0 / finished) + "%";
		String failRate = finished == 0 ? "-" : Math.round(failed * 100.0 / finished) + "%";
		List<Kpi> kpis = List.of(
				new Kpi("Average turnaround", Disbursement.minutes(Math.round(avg)), "Approval to credit, target " + SLA_MINUTES + " min", "s-in"),
				new Kpi("Success rate", rate, credited.size() + " of " + finished + " finished payouts", "s-wd"),
				new Kpi("Failure rate", failRate, failed + (failed == 1 ? " payout" : " payouts") + " in the failed queue", "s-out"),
				new Kpi("SLA breaches", String.valueOf(slow), "Late, failed or still waiting past " + SLA_MINUTES + " min", "s-ink"));

		Map<String, Integer> reasons = new LinkedHashMap<>();
		for (Disbursement d : all)
			for (Attempt a : d.getAttempts()) if (!a.success()) reasons.merge(a.reason(), 1, Integer::sum);
		int total = reasons.values().stream().mapToInt(Integer::intValue).sum();
		int max = reasons.values().stream().mapToInt(Integer::intValue).max().orElse(1);
		List<ReasonBar> bars = reasons.entrySet().stream()
				.sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
				.map(e -> new ReasonBar(e.getKey(), e.getValue() + (e.getValue() == 1 ? " attempt" : " attempts"),
						Math.round(e.getValue() * 100.0 / total) + "% of failed attempts", e.getValue() / (double) max))
				.toList();

		List<DayBar> days = new ArrayList<>();
		int peak = 1;
		List<int[]> counts = new ArrayList<>();
		List<LocalDate> dates = new ArrayList<>();
		for (int i = 6; i >= 0; i--) {
			LocalDate day = DemoClock.TODAY.minusDays(i);
			int c = 0, f = 0, o = 0;
			for (Disbursement d : all) {
				if (!d.getApprovedAt().toLocalDate().equals(day)) continue;
				if (d.isCredited()) c++; else if (d.isFailed()) f++; else o++;
			}
			counts.add(new int[] { c, f, o });
			dates.add(day);
			peak = Math.max(peak, c + f + o);
		}
		for (int i = 0; i < counts.size(); i++) {
			int[] x = counts.get(i);
			String label = dates.get(i).getDayOfMonth() + " " + dates.get(i).getMonth().getDisplayName(java.time.format.TextStyle.SHORT, java.util.Locale.US);
			days.add(new DayBar(label, x[0], x[1], x[2], x[0] * 100.0 / peak, x[1] * 100.0 / peak, x[2] * 100.0 / peak));
		}

		List<Disbursement> breaches = all.stream().filter(Disbursement::isSlaBreached).toList();
		return new Performance(kpis, bars, days, breaches, all.size(),
				all.stream().filter(Disbursement::isCredited).map(Disbursement::getAmount)
						.reduce(java.math.BigDecimal.ZERO, java.math.BigDecimal::add));
	}

	public record Performance(List<Kpi> kpis, List<ReasonBar> reasons, List<DayBar> days, List<Disbursement> breaches,
			int total, java.math.BigDecimal creditedTotal) {
		public boolean hasReasons() { return !reasons.isEmpty(); }
		public boolean hasBreaches() { return !breaches.isEmpty(); }
		public String getCreditedTotalText() { return my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.domain.Fmt.money(creditedTotal); }
	}
}
