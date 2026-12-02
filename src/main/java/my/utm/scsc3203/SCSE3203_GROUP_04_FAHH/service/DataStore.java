package my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.service;

import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.model.Claim;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.model.PayoutRequest;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.model.PayoutRequest.Status;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.model.Policy;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.model.User;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.model.User.Role;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.model.WalletSummary;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.model.WalletSummary.Transaction;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** In-memory dummy data. Resets every time the app restarts. Replace with a database later. */
@Service
public class DataStore {

	public record NotificationItem(String id, String title, String detail, String tone, String icon) {}

	private final List<User> users = new ArrayList<>();
	private final List<Claim> claims = new ArrayList<>();
	private final List<PayoutRequest> payouts = new ArrayList<>();
	private final List<Policy> policies = new ArrayList<>();
	private final Map<String, WalletSummary> wallets = new HashMap<>();
	private int seq = 1004;

	public DataStore() {
		users.add(new User("aisyah@etiqa.demo", "customer123", "Aisyah Rahman", "Customer", Role.CUSTOMER, 0));
		users.add(new User("daniel@etiqa.demo", "customer123", "Daniel Lim", "Customer", Role.CUSTOMER, 0));
		users.add(new User("nurul@etiqa.demo", "officer123", "Nurul Izzati", "Claims officer", Role.OFFICER, 10_000));
		users.add(new User("rajesh@etiqa.demo", "officer123", "Rajesh Kumar", "Senior claims officer", Role.OFFICER, 100_000));
		users.add(new User("meiling@etiqa.demo", "admin123", "Lim Mei Ling", "Wallet administrator", Role.ADMIN, 0));

		String a = "aisyah@etiqa.demo", d = "daniel@etiqa.demo";
		claims.add(new Claim("CLM-2188", a, "Motor", "motor", "Windscreen replacement", 4350, "APPROVED"));
		claims.add(new Claim("CLM-2050", a, "Medical", "health", "Hospital admission, 3 nights", 12800, "APPROVED"));
		claims.add(new Claim("CLM-1990", a, "Travel", "travel", "Flight delay compensation", 1260, "APPROVED"));
		claims.add(new Claim("CLM-2291", a, "Motor", "motor", "Accident repair", 0, "ASSESSMENT"));
		claims.add(new Claim("CLM-2300", d, "Motor", "motor", "Rear bumper repair", 2100, "APPROVED"));
		claims.add(new Claim("CLM-2310", d, "Personal Accident", "takaful", "Outpatient treatment", 8500, "APPROVED"));

		policies.add(new Policy("POL-MOT-4821", a, "Motor Comprehensive", "Perodua Myvi - WA 4821 K", "motor",
				"Expiring soon", "t-bad", 96, "Expires", "12 Dec 2026", "Sum insured", "RM 38,000", 38000));
		policies.add(new Policy("MC-0098127", a, "Medical Card Plus", "MC-0098127 - Self & spouse", "health",
				"Payment due", "t-warn", 62, "Annual limit", "RM 500,000", "Next premium", "RM 186.40", 500000));
		policies.add(new Policy("TRV-5530021", a, "Travel Annual Cover", "TRV-5530021 - Worldwide", "travel",
				"Active", "t-ok", 38, "Expires", "3 Aug 2027", "Medical cover", "RM 150,000", 150000));
		policies.add(new Policy("FTK-7710452", a, "Family Takaful", "FTK-7710452 - Participant", "takaful",
				"Active", "t-ok", 21, "Benefit", "RM 300,000", "Next contribution", "RM 120.00, 1 Jan", 300000));

		policies.add(new Policy("POL-MOT-9104", d, "Motor Comprehensive", "Honda City - VBN 9104", "motor",
				"Active", "t-ok", 44, "Expires", "19 May 2027", "Sum insured", "RM 72,000", 72000));
		policies.add(new Policy("FTK-8820190", d, "Personal Accident Plus", "PA-8820190 - Individual", "takaful",
				"Active", "t-ok", 28, "Benefit", "RM 250,000", "Next contribution", "RM 95.00, 10 Dec", 250000));

		wallets.put(a, new WalletSummary("EW-104829", a, 50.00, "Active", "Elite Coverage For You", List.of(
				new Transaction("TX-901", "Drive Less Save More Rebate", "Cashback", "2 Dec 2026", 50.00, true),
				new Transaction("TX-884", "Travel Claim PR-1000", "Bank Payout", "24 Nov 2026", 1260.00, true),
				new Transaction("TX-861", "Medical Card Auto-Debit", "Premium", "5 Nov 2026", 186.40, false))));
		wallets.put(d, new WalletSummary("EW-209341", d, 145.50, "Active", "Elite Coverage For You", List.of(
				new Transaction("TX-912", "NCD Loyalty Reward", "Cashback", "1 Dec 2026", 145.50, true),
				new Transaction("TX-870", "Motor Renewal", "Premium", "15 Nov 2026", 890.00, false))));

		LocalDate t = LocalDate.now();
		PayoutRequest p0 = new PayoutRequest("PR-1000", "CLM-1990", "Travel", "travel", a, "Aisyah Rahman", 1260, "Maybank", "5143221098", t.minusDays(9));
		p0.decide(Status.APPROVED, "Nurul Izzati", "Verified. Payment sent to the account on file.", t.minusDays(7));
		payouts.add(p0);
		payouts.add(new PayoutRequest("PR-1001", "CLM-2050", "Medical", "health", a, "Aisyah Rahman", 12800, "Maybank", "5143221098", t.minusDays(2)));
		payouts.add(new PayoutRequest("PR-1002", "CLM-2300", "Motor", "motor", d, "Daniel Lim", 2100, "CIMB Bank", "7012345678", t.minusDays(1)));
		PayoutRequest p3 = new PayoutRequest("PR-1003", "CLM-2310", "Personal Accident", "takaful", d, "Daniel Lim", 8500, "Public Bank", "3190011223", t.minusDays(6));
		p3.decide(Status.REJECTED, "Nurul Izzati", "Account holder name does not match the policyholder. Please resubmit with your own account.", t.minusDays(5));
		payouts.add(p3);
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

	public WalletSummary walletFor(String email) {
		return wallets.getOrDefault(email,
				new WalletSummary("EW-000000", email, 50.00, "Active", "Elite Coverage For You", List.of()));
	}

	public List<Policy> policiesFor(String email) {
		return policies.stream().filter(p -> p.getOwnerEmail().equals(email)).toList();
	}

	public List<Claim> claimsFor(String email) {
		return claims.stream().filter(c -> c.getOwnerEmail().equals(email)).toList();
	}

	public double totalCoverageFor(String email) {
		return policiesFor(email).stream().mapToDouble(Policy::getSumInsured).sum();
	}

	public List<NotificationItem> notificationsFor(String email) {
		List<NotificationItem> items = new ArrayList<>();
		long pendingPayouts = payoutsFor(email).stream().filter(PayoutRequest::isPending).count();
		if (pendingPayouts > 0) {
			items.add(new NotificationItem("N-1", "Payout request under review",
					pendingPayouts + " payout request waiting for claims officer verification", "t-warn", "clock"));
		}
		policiesFor(email).stream().filter(p -> !p.getStatusTone().equals("t-ok")).forEach(p ->
				items.add(new NotificationItem("N-" + p.getId(), p.getTitle() + " - " + p.getStatusLabel(),
						p.getPrimaryLabel() + " " + p.getPrimaryValue(), p.getStatusTone(), "alert")));
		if (items.isEmpty()) {
			items.add(new NotificationItem("N-0", "All policies are up to date",
					"Your Etiqa eWallet and protection plans are active", "t-ok", "shield"));
		}
		return items;
	}
}