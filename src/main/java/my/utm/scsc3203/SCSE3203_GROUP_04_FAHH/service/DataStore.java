package my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.service;

import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.model.Claim;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.model.PayoutRequest;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.model.PayoutRequest.Status;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.model.User;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.model.User.Role;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.model.RiskAlert;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.model.RiskTransaction;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.model.WalletTierLimit;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.model.CustomerLimitSetting;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** In-memory dummy data. Resets every time the app restarts. Replace with a database later. */
@Service
public class DataStore {

	private final List<User> users = new ArrayList<>();
	private final List<Claim> claims = new ArrayList<>();
	private final List<PayoutRequest> payouts = new ArrayList<>();
	private final List<RiskAlert> riskAlerts = new ArrayList<>();
	private final List<WalletTierLimit> tierLimits = new ArrayList<>();
	private final List<CustomerLimitSetting> customerLimits = new ArrayList<>();
	private int seq = 1004;

	public DataStore() {
		users.add(new User("aisyah@etiqa.demo", "customer123", "Aisyah Rahman", "Customer", Role.CUSTOMER, 0));
		users.add(new User("daniel@etiqa.demo", "customer123", "Daniel Lim", "Customer", Role.CUSTOMER, 0));
		users.add(new User("nurul@etiqa.demo", "officer123", "Nurul Izzati", "Claims officer", Role.OFFICER, 10_000));
		users.add(new User("rajesh@etiqa.demo", "officer123", "Rajesh Kumar", "Senior claims officer", Role.OFFICER, 100_000));
		users.add(new User("meiling@etiqa.demo", "admin123", "Lim Mei Ling", "Wallet administrator", Role.ADMIN, 0));
		users.add(new User("oscar@etiqa.demo", "compliance123", "Oscar Piastri", "Compliance officer", Role.COMPLIANCE, 0));
		users.add(new User("hakim@etiqa.demo", "finance123", "Hakim Zulkifli", "Finance officer", Role.FINANCE, 0));

		String a = "aisyah@etiqa.demo", d = "daniel@etiqa.demo";
		claims.add(new Claim("CLM-2188", a, "Motor", "motor", "Windscreen replacement", 4350, "APPROVED"));
		claims.add(new Claim("CLM-2050", a, "Medical", "health", "Hospital admission, 3 nights", 12800, "APPROVED"));
		claims.add(new Claim("CLM-1990", a, "Travel", "travel", "Flight delay compensation", 1260, "APPROVED"));
		claims.add(new Claim("CLM-2291", a, "Motor", "motor", "Accident repair", 0, "ASSESSMENT"));
		claims.add(new Claim("CLM-2300", d, "Motor", "motor", "Rear bumper repair", 2100, "APPROVED"));
		claims.add(new Claim("CLM-2310", d, "Personal Accident", "takaful", "Outpatient treatment", 8500, "APPROVED"));

		LocalDate t = LocalDate.now();
		PayoutRequest p0 = new PayoutRequest("PR-1000", "CLM-1990", "Travel", "travel", a, "Aisyah Rahman", 1260, "Maybank", "5143221098", t.minusDays(9));
		p0.decide(Status.APPROVED, "Nurul Izzati", "Verified. Payment sent to the account on file.", t.minusDays(7));
		payouts.add(p0);
		payouts.add(new PayoutRequest("PR-1001", "CLM-2050", "Medical", "health", a, "Aisyah Rahman", 12800, "Maybank", "5143221098", t.minusDays(2)));
		payouts.add(new PayoutRequest("PR-1002", "CLM-2300", "Motor", "motor", d, "Daniel Lim", 2100, "CIMB Bank", "7012345678", t.minusDays(1)));
		PayoutRequest p3 = new PayoutRequest("PR-1003", "CLM-2310", "Personal Accident", "takaful", d, "Daniel Lim", 8500, "Public Bank", "3190011223", t.minusDays(6));
		p3.decide(Status.REJECTED, "Nurul Izzati", "Account holder name does not match the policyholder. Please resubmit with your own account.", t.minusDays(5));
		payouts.add(p3);

		// Risk Alert Module 8
		RiskAlert r1 = new RiskAlert("WLT-1001", "Aisyah Rahman", "aisyah@etiqa.demo", "TIER_2_VERIFIED",
				4224.05, 88, "2 high-value withdrawals (>= RM 2,000) • Total outflow RM 14,300.00", "2026-11-20 14:30", "FLAGGED");
		r1.getExplanations().add("[+45 pts] Velocity Anomaly: 4 consecutive bank withdrawals attempted within 10 minutes.");
		r1.getExplanations().add("[+30 pts] Structuring Pattern: Amounts clustered at RM 4,900.00 just under RM 5,000 cap.");
		r1.getExplanations().add("[+13 pts] New Device Fingerprint: Login initiated from an unrecognized IP in Johor Bahru.");
		r1.getTransactions().add(new RiskTransaction("TX-9004", "2026-12-03 21:14", "Bank Withdrawal", 4900.00, "Maybank ****1098", true));
		r1.getTransactions().add(new RiskTransaction("TX-9003", "2026-12-03 21:11", "Bank Withdrawal", 4900.00, "Maybank ****1098", true));
		r1.getTransactions().add(new RiskTransaction("TX-9002", "2026-12-03 21:08", "Bank Withdrawal", 4900.00, "Maybank ****1098", true));
		r1.getTransactions().add(new RiskTransaction("TX-9001", "2026-12-03 14:00", "Claim Disbursement", 12800.00, "Etiqa Wallet Credit", false));
		riskAlerts.add(r1);

		RiskAlert r2 = new RiskAlert("WLT-1002", "Daniel Lim", "daniel@etiqa.demo", "TIER_1_BASIC",
				2480.00, 68, "Dormancy spike + threshold testing", "2026-12-03 19:40", "UNDER_REVIEW");
		r2.getExplanations().add("[+38 pts] Dormancy Reactivation: First outbound withdrawal after 95 days of inactivity.");
		r2.getExplanations().add("[+30 pts] Limit Proximity: Withdrawal equals 96% of Tier 1 daily limit.");
		r2.getTransactions().add(new RiskTransaction("TX-8990", "2026-12-03 19:40", "Bank Withdrawal", 2400.00, "CIMB Bank ****5678", true));
		r2.getTransactions().add(new RiskTransaction("TX-8812", "2026-08-30 11:20", "Policy Reinvestment", 350.00, "Etiqa Motor Takaful", false));
		riskAlerts.add(r2);

		// Wallet Tier Limits (UC402)
		tierLimits.add(new WalletTierLimit("TIER_1_BASIC", "Tier 1: Basic Wallet", "MyKad number only (Pre-eKYC)",
				1500.00, 500.00, 1500.00, "Oscar Piastri", "2026-11-01", "BNM e-Money Standard Cap (Basic)"));
		tierLimits.add(new WalletTierLimit("TIER_2_VERIFIED", "Tier 2: Verified eKYC", "Full MyKad OCR + Live Selfie eKYC",
				20000.00, 5000.00, 20000.00, "Oscar Piastri", "2026-11-01", "BNM e-Money Standard Cap (Verified)"));
		tierLimits.add(new WalletTierLimit("TIER_3_PREMIUM", "Tier 3: High-Value Claim", "Verified eKYC + Enhanced Due Diligence (EDD)",
				100000.00, 25000.00, 100000.00, "Oscar Piastri", "2026-11-01", "BNM RMiT Enhanced Due Diligence Tier"));

		// Customer Personal Daily Limits (UC403)
		customerLimits.add(new CustomerLimitSetting("aisyah@etiqa.demo", "TIER_2_VERIFIED", 2000.00));
		customerLimits.add(new CustomerLimitSetting("daniel@etiqa.demo", "TIER_1_BASIC", 500.00));
	}

	public List<User> getUsers() { return users; }

	public Optional<User> authenticate(String email, String password) {
		return users.stream().filter(u -> u.getEmail().equalsIgnoreCase(email) && u.getPassword().equals(password)).findFirst();
	}

	public Optional<Claim> findClaim(String id) { return claims.stream().filter(c -> c.getId().equals(id)).findFirst(); }

	public synchronized Optional<PayoutRequest> findPayout(String id) {
		return payouts.stream().filter(p -> p.getId().equals(id)).findFirst();
	}

	public synchronized List<PayoutRequest> allPayouts() { return new ArrayList<>(payouts); }

	public synchronized List<PayoutRequest> payoutsFor(String email) {
		return payouts.stream().filter(p -> p.getCustomerEmail().equals(email)).toList().reversed();
	}

	/** Approved claims that have no open or approved payout request yet. */
	public synchronized List<Claim> eligibleClaims(String email) {
		return claims.stream()
				.filter(c -> c.getOwnerEmail().equals(email) && c.getStatus().equals("APPROVED"))
				.filter(c -> payouts.stream().noneMatch(p -> p.getClaimId().equals(c.getId()) && p.getStatus() != Status.REJECTED))
				.toList();
	}

	public synchronized PayoutRequest submit(User user, String claimId, String bankName, String accountNo) {
		Claim c = eligibleClaims(user.getEmail()).stream().filter(x -> x.getId().equals(claimId)).findFirst()
				.orElseThrow(() -> new IllegalArgumentException("That claim is not available for payout."));
		PayoutRequest p = new PayoutRequest("PR-" + (seq++), c.getId(), c.getProduct(), c.getProductKey(),
				user.getEmail(), user.getName(), c.getApprovedAmount(), bankName, accountNo, LocalDate.now());
		payouts.add(p);
		return p;
	}

	public synchronized PayoutRequest review(String id, User officer, boolean approve, String remarks) {
		PayoutRequest p = findPayout(id).orElseThrow(() -> new IllegalArgumentException("Request not found."));
		if (!p.isPending()) throw new IllegalStateException("This request has already been decided.");
		if (approve && p.getAmount() > officer.getApprovalLimit())
			throw new IllegalStateException("This amount is above your approval limit. A senior officer must approve it.");
		if (!approve && remarks.isBlank())
			throw new IllegalArgumentException("Enter a reason before rejecting the request.");
		p.decide(approve ? Status.APPROVED : Status.REJECTED, officer.getName(), remarks, LocalDate.now());
		return p;
	}

	public synchronized List<RiskAlert> getRiskAlerts(String riskFilter) {
		if (riskFilter == null || riskFilter.equalsIgnoreCase("ALL")) {
			return new ArrayList<>(riskAlerts);
		}
		return riskAlerts.stream().filter(a -> switch (riskFilter.toUpperCase()) {
			case "HIGH" -> a.getRiskScore() >= 75;
			case "MEDIUM" -> a.getRiskScore() >= 50 && a.getRiskScore() < 75;
			case "LOW" -> a.getRiskScore() < 50;
			default -> true;
		}).toList();
	}

	public synchronized RiskAlert findAlertByWallet(String walletId) {
		return riskAlerts.stream()
				.filter(a -> a.getWalletId().equalsIgnoreCase(walletId))
				.findFirst()
				.orElse(null);
	}

	public synchronized void decideAlert(String walletId, String decision, String remarks) {
		RiskAlert a = findAlertByWallet(walletId);
		if (a == null) throw new IllegalArgumentException("Alert record not found.");
		a.setStatus(decision);
		a.setOfficerRemarks(remarks);
	}

	public synchronized List<WalletTierLimit> getTierLimits() {
		return new ArrayList<>(tierLimits);
	}

	public synchronized void updateTierLimit(String tierCode, double maxBalance, double dailyWithdrawal,
											 double monthlyTransaction, String regulatoryNote, String officerName) {
		if (dailyWithdrawal > maxBalance || dailyWithdrawal > monthlyTransaction) {
			throw new IllegalArgumentException("Daily withdrawal limit cannot exceed Max Wallet Balance or Monthly Limit.");
		}
		if (regulatoryNote == null || regulatoryNote.isBlank()) {
			throw new IllegalArgumentException("Please state the regulatory guideline or justification.");
		}
		WalletTierLimit target = tierLimits.stream()
				.filter(t -> t.getTierCode().equalsIgnoreCase(tierCode))
				.findFirst()
				.orElseThrow(() -> new IllegalArgumentException("Wallet tier not found."));

		target.setMaxBalance(maxBalance);
		target.setDailyWithdrawal(dailyWithdrawal);
		target.setMonthlyTransaction(monthlyTransaction);
		target.setRegulatoryNote(regulatoryNote.trim());
		target.setUpdatedBy(officerName);
		target.setLastUpdated(LocalDate.now().toString());
	}

	public synchronized WalletTierLimit findTierLimit(String tierCode) {
		return tierLimits.stream()
				.filter(t -> t.getTierCode().equalsIgnoreCase(tierCode))
				.findFirst()
				.orElse(tierLimits.get(0));
	}

	public synchronized CustomerLimitSetting getCustomerLimit(String email) {
		CustomerLimitSetting setting = customerLimits.stream()
				.filter(c -> c.getCustomerEmail().equalsIgnoreCase(email))
				.findFirst()
				.orElseGet(() -> {
					CustomerLimitSetting created = new CustomerLimitSetting(email, "TIER_2_VERIFIED", 2000.00);
					customerLimits.add(created);
					return created;
				});

		// Auto-apply pending limit if 12 hours have elapsed
		if (setting.hasPendingUpdate() && !LocalDateTime.now().isBefore(setting.getEffectiveAt())) {
			setting.setCurrentDailyLimit(setting.getPendingDailyLimit());
			setting.setPendingDailyLimit(null);
			setting.setEffectiveAt(null);
		}
		return setting;
	}

	public synchronized String requestCustomerDailyLimit(String email, double newLimit) {
		CustomerLimitSetting setting = getCustomerLimit(email);
		WalletTierLimit tier = findTierLimit(setting.getTierCode());

		if (newLimit < 100.00 || newLimit > tier.getDailyWithdrawal()) {
			throw new IllegalArgumentException(String.format(
					"Limit must be between RM 100.00 and your tier maximum of RM %,.2f.", tier.getDailyWithdrawal()));
		}
		if (Double.compare(newLimit, setting.getCurrentDailyLimit()) == 0) {
			setting.setPendingDailyLimit(null);
			setting.setEffectiveAt(null);
			return "Your daily withdrawal limit remains at RM " + String.format("%,.2f", newLimit) + ".";
		}
		if (newLimit < setting.getCurrentDailyLimit()) {
			// Lowering limit applies immediately
			setting.setCurrentDailyLimit(newLimit);
			setting.setPendingDailyLimit(null);
			setting.setEffectiveAt(null);
			return String.format("Daily withdrawal limit lowered to RM %,.2f immediately.", newLimit);
		} else {
			// Raising limit takes effect after 12 hours
			setting.setPendingDailyLimit(newLimit);
			setting.setEffectiveAt(LocalDateTime.now().plusHours(12));
			return String.format("Increase to RM %,.2f scheduled. It will take effect in 12 hours (%s).",
					newLimit, setting.getFormattedEffectiveAt());
		}
	}

	public synchronized void cancelPendingCustomerLimit(String email) {
		CustomerLimitSetting setting = getCustomerLimit(email);
		setting.setPendingDailyLimit(null);
		setting.setEffectiveAt(null);
	}
}