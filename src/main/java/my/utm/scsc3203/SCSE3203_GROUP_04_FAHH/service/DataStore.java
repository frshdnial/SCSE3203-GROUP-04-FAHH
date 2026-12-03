package my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.service;

import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.model.Claim;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.model.PayoutRequest;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.model.PayoutRequest.Status;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.model.User;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.model.User.Role;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** In-memory dummy data. Resets every time the app restarts. Replace with a database later. */
@Service
public class DataStore {

	private final List<User> users = new ArrayList<>();
	private final List<Claim> claims = new ArrayList<>();
	private final List<PayoutRequest> payouts = new ArrayList<>();
	private int seq = 1004;

	public DataStore() {
		users.add(new User("aisyah@etiqa.demo", "customer123", "Aisyah Rahman", "Customer", Role.CUSTOMER, 0));
		users.add(new User("daniel@etiqa.demo", "customer123", "Daniel Lim", "Customer", Role.CUSTOMER, 0));
		users.add(new User("nurul@etiqa.demo", "officer123", "Nurul Izzati", "Claims officer", Role.OFFICER, 10_000));
		users.add(new User("rajesh@etiqa.demo", "officer123", "Rajesh Kumar", "Senior claims officer", Role.OFFICER, 100_000));
		users.add(new User("meiling@etiqa.demo", "admin123", "Lim Mei Ling", "Wallet administrator", Role.ADMIN, 0));
		users.add(new User("oscar@etiqa.demo", "compliance123", "Oscar Piastri", "Compliance officer", Role.COMPLIANCE, 0));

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
}