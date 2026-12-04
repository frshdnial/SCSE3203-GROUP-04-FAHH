package my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.domain.PayoutType;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.domain.StatusEvent;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.domain.Transaction;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.domain.TransactionType;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.domain.Wallet;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.domain.WalletFilter;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.domain.WalletStatus;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.model.User;

/**
 * In-memory sample wallets for M1 and M5. Resets every time the app restarts.
 * Today is fixed at 30 Nov 2026 (DemoClock), so dormant counts and day totals always match.
 */
@Service
public class MockDataService {

	private static final String SELF = "Customer (self-service)";
	private static final String OPENED_DETAIL = "Opened online with MyKad and selfie check (eKYC).";

	private final List<Wallet> wallets = new ArrayList<>();

	public MockDataService() {
		seedCustomerWallet();
		seedOtherWallets();
	}

	// ---------------------------------------------------------------- queries

	public synchronized List<Wallet> allWallets() {
		return wallets.stream().sorted(Comparator.comparing(Wallet::getId)).toList();
	}

	public synchronized Optional<Wallet> findById(String id) {
		if (id == null) return Optional.empty();
		return wallets.stream().filter(w -> w.getId().equalsIgnoreCase(id.trim())).findFirst();
	}

	/**
	 * The signed-in customer's own wallet, matched by the sign-in email. 404 when the account has no wallet,
	 * so one customer can never see another customer's wallet.
	 */
	public synchronized Wallet walletOf(User customer) {
		return wallets.stream().filter(w -> w.getEmail().equalsIgnoreCase(customer.getEmail())).findFirst()
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No eWallet for this account"));
	}

	/** W001 ... W017 exist, so this returns "W018". */
	public synchronized String nextWalletId() {
		int max = wallets.stream().mapToInt(w -> Integer.parseInt(w.getId().substring(1))).max().orElse(0);
		return String.format("W%03d", max + 1);
	}

	/**
	 * Matches the query against name (every word, any order), wallet ID, email or NRIC (dashes ignored),
	 * then applies the status filter.
	 * A blank query returns every wallet that passes the filter.
	 */
	public synchronized List<Wallet> search(String query, String filter) {
		WalletFilter f = WalletFilter.from(filter);
		String q = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
		String digits = q.replace("-", "").replace(" ", "");
		return allWallets().stream()
				.filter(f::matches)
				.filter(w -> q.isEmpty()
						|| nameHasEveryWord(w.getCustomerName(), q)
						|| w.getId().toLowerCase(Locale.ROOT).contains(q)
						|| w.getEmail().toLowerCase(Locale.ROOT).contains(q)
						|| (!digits.isEmpty() && digits.chars().allMatch(Character::isDigit) && w.getNric().contains(digits)))
				.toList();
	}

	/** "aisyah rahman" matches "Nur Aisyah binti Rahman": every word of the query appears in the name. */
	private static boolean nameHasEveryWord(String name, String query) {
		String n = name.toLowerCase(Locale.ROOT);
		for (String word : query.split("\\s+"))
			if (!n.contains(word)) return false;
		return true;
	}

	/** Active wallets with no transaction for more than 90 days, longest inactive first. */
	public synchronized List<Wallet> dormantWallets() {
		return wallets.stream().filter(Wallet::isDormant)
				.sorted(Comparator.comparingLong(Wallet::getDaysInactive).reversed()).toList();
	}

	// ---------------------------------------------------------------- sample data

	/** W001: received RM 18,524.05, used RM 14,300.00, balance RM 4,224.05. */
	private void seedCustomerWallet() {
		Wallet w = wallet("W001", "Nur Aisyah binti Rahman", "010203017765", "012-345 6789", "aisyah@etiqa.demo",
				"No. 8, Jalan Kenanga 2/4, Taman Kenanga, 81300 Skudai, Johor", d(2026, 5, 14), WalletStatus.ACTIVE);
		w.addEvent(new StatusEvent(d(2026, 5, 15), "Identity verified", "MyKad details matched the national registry.", "Nurul Izzati"));

		payout(w, d(2026, 6, 3), PayoutType.MATURITY, "Maturity benefit - Etiqa Life Savings Plan", "6200.00");
		out(w, d(2026, 6, 10), TransactionType.WITHDRAWAL, "Withdrawal to Maybank ****1098", "3000.00");
		payout(w, d(2026, 6, 20), PayoutType.MEDICAL, "Medical claim CLM-1870 - outpatient treatment", "1845.60");
		out(w, d(2026, 6, 28), TransactionType.DONATION, "Donation - zakat contribution", "200.00");
		out(w, d(2026, 7, 2), TransactionType.REINVESTMENT, "Reinvested into Takaful savings plan", "2500.00");
		payout(w, d(2026, 7, 15), PayoutType.TAKAFUL_DIVIDEND, "Takaful surplus dividend, first half 2026", "312.45");
		payout(w, d(2026, 8, 5), PayoutType.MATURITY, "Maturity benefit - Education Endowment Plan", "5000.00");
		out(w, d(2026, 8, 12), TransactionType.WITHDRAWAL, "Withdrawal to Maybank ****1098", "2000.00");
		out(w, d(2026, 8, 30), TransactionType.REINVESTMENT, "Reinvested into Unit Trust Balanced Fund", "3000.00");
		payout(w, d(2026, 9, 18), PayoutType.MEDICAL, "Medical claim CLM-2050 - hospital admission", "2366.00");
		out(w, d(2026, 9, 25), TransactionType.DONATION, "Donation - flood relief fund", "100.00");
		payout(w, d(2026, 10, 10), PayoutType.TAKAFUL_DIVIDEND, "Takaful surplus dividend, third quarter 2026", "300.00");
		out(w, d(2026, 10, 20), TransactionType.WITHDRAWAL, "Withdrawal to Maybank ****1098", "1500.00");
		payout(w, d(2026, 11, 12), PayoutType.MEDICAL, "Medical claim CLM-2188 - specialist follow-up", "2500.00");
		out(w, d(2026, 11, 20), TransactionType.REINVESTMENT, "Reinvested into Takaful savings plan", "2000.00");
	}

	private void seedOtherWallets() {
		Wallet w;

		w = wallet("W002", "Ahmad Faiz bin Ismail", "880412105531", "013-882 4410", "ahmad.faiz@mail.demo",
				"No. 12, Jalan Bunga Raya 3, Taman Melati, 53100 Kuala Lumpur", d(2026, 2, 10), WalletStatus.ACTIVE);
		payout(w, d(2026, 3, 2), PayoutType.MATURITY, "Maturity benefit - Etiqa Life Savings Plan", "8000.00");
		out(w, d(2026, 3, 15), TransactionType.WITHDRAWAL, "Withdrawal to CIMB Bank ****4410", "3000.00");
		payout(w, d(2026, 10, 28), PayoutType.TAKAFUL_DIVIDEND, "Takaful surplus dividend, third quarter 2026", "410.20");
		out(w, d(2026, 11, 5), TransactionType.REINVESTMENT, "Reinvested into Takaful savings plan", "2000.00");

		w = wallet("W003", "Tan Siew Lan", "920715086624", "016-221 0937", "siewlan.tan@mail.demo",
				"23A, Lorong Selamat 5, 10400 George Town, Pulau Pinang", d(2026, 1, 22), WalletStatus.ACTIVE);
		payout(w, d(2026, 4, 10), PayoutType.MEDICAL, "Medical claim - day surgery", "3450.00");
		out(w, d(2026, 4, 18), TransactionType.WITHDRAWAL, "Withdrawal to Public Bank ****0937", "3000.00");
		payout(w, d(2026, 11, 25), PayoutType.TAKAFUL_DIVIDEND, "Takaful surplus dividend, third quarter 2026", "150.75");

		w = wallet("W004", "Rajendran a/l Muniandy", "750930075117", "012-708 5531", "rajendran.m@mail.demo",
				"No. 5, Jalan Ipoh Garden 7, 31400 Ipoh, Perak", d(2025, 11, 3), WalletStatus.ACTIVE);
		payout(w, d(2026, 5, 20), PayoutType.DEATH, "Death benefit - spouse's life policy", "50000.00");
		out(w, d(2026, 6, 1), TransactionType.REINVESTMENT, "Reinvested into Unit Trust Income Fund", "30000.00");
		out(w, d(2026, 9, 14), TransactionType.WITHDRAWAL, "Withdrawal to RHB Bank ****5531", "5000.00");
		out(w, d(2026, 11, 18), TransactionType.DONATION, "Donation - temple building fund", "500.00");

		w = wallet("W005", "Siti Hajar binti Kamal", "950203145872", "019-455 2018", "sitihajar.k@mail.demo",
				"Blok C-3-7, Pangsapuri Seri Mutiara, 43000 Kajang, Selangor", d(2025, 9, 12), WalletStatus.ACTIVE);
		payout(w, d(2025, 10, 5), PayoutType.MATURITY, "Maturity benefit - Etiqa Life Savings Plan", "4200.00");
		out(w, d(2026, 2, 14), TransactionType.WITHDRAWAL, "Withdrawal to Bank Islam ****2018", "1200.00");
		out(w, d(2026, 7, 21), TransactionType.DONATION, "Donation - orphanage support", "300.00");

		w = wallet("W006", "Wong Jia Hui", "990818106042", "011-2389 6042", "jiahui.wong@mail.demo",
				"18, Jalan SS 2/24, 47300 Petaling Jaya, Selangor", d(2026, 3, 30), WalletStatus.ACTIVE);
		payout(w, d(2026, 8, 8), PayoutType.MEDICAL, "Medical claim - physiotherapy sessions", "1280.50");
		out(w, d(2026, 11, 27), TransactionType.WITHDRAWAL, "Withdrawal to Hong Leong Bank ****6042", "800.00");

		w = wallet("W007", "Muhammad Haziq bin Rosli", "021106017741", "017-650 7741", "haziq.rosli@mail.demo",
				"No. 41, Jalan Tun Razak, 05200 Alor Setar, Kedah", d(2026, 6, 11), WalletStatus.ACTIVE);
		payout(w, d(2026, 7, 1), PayoutType.TAKAFUL_DIVIDEND, "Takaful surplus dividend, first half 2026", "220.00");
		payout(w, d(2026, 10, 15), PayoutType.MATURITY, "Maturity benefit - Education Endowment Plan", "2500.00");
		out(w, d(2026, 10, 30), TransactionType.REINVESTMENT, "Reinvested into Takaful savings plan", "1500.00");

		w = wallet("W008", "Kavitha a/p Subramaniam", "870522055348", "012-990 5348", "kavitha.s@mail.demo",
				"No. 9, Jalan Rasah Jaya 2, 70300 Seremban, Negeri Sembilan", d(2025, 12, 1), WalletStatus.ACTIVE);
		payout(w, d(2026, 1, 9), PayoutType.MEDICAL, "Medical claim - maternity admission", "5600.00");
		out(w, d(2026, 1, 20), TransactionType.WITHDRAWAL, "Withdrawal to Maybank ****5348", "5000.00");
		payout(w, d(2026, 9, 3), PayoutType.TAKAFUL_DIVIDEND, "Takaful surplus dividend, first half 2026", "95.40");

		w = wallet("W009", "Lim Boon Keat", "680311075193", "012-477 5193", "boonkeat.lim@mail.demo",
				"No. 77, Jalan Bendahara, 75100 Melaka", d(2025, 6, 18), WalletStatus.ACTIVE);
		payout(w, d(2025, 7, 4), PayoutType.DEATH, "Death benefit - father's life policy", "25000.00");
		out(w, d(2025, 7, 30), TransactionType.REINVESTMENT, "Reinvested into Unit Trust Income Fund", "20000.00");
		out(w, d(2026, 3, 12), TransactionType.WITHDRAWAL, "Withdrawal to OCBC Bank ****5193", "2000.00");

		w = wallet("W010", "Nurul Ain binti Hassan", "000726126430", "014-330 6430", "nurulain.h@mail.demo",
				"Lot 233, Kampung Likas, 88400 Kota Kinabalu, Sabah", d(2026, 7, 7), WalletStatus.ACTIVE);
		payout(w, d(2026, 8, 19), PayoutType.MEDICAL, "Medical claim - dental surgery", "980.00");
		out(w, d(2026, 11, 29), TransactionType.DONATION, "Donation - mosque welfare fund", "50.00");

		w = wallet("W011", "Mohd Firdaus bin Abdullah", "830114115009", "013-918 5009", "firdaus.a@mail.demo",
				"No. 3, Jalan Sultan Zainal Abidin, 20000 Kuala Terengganu, Terengganu", d(2025, 8, 25), WalletStatus.ACTIVE);
		payout(w, d(2025, 9, 10), PayoutType.MATURITY, "Maturity benefit - Etiqa Life Savings Plan", "12000.00");
		out(w, d(2025, 12, 5), TransactionType.WITHDRAWAL, "Withdrawal to Bank Rakyat ****5009", "6000.00");
		payout(w, d(2026, 6, 30), PayoutType.TAKAFUL_DIVIDEND, "Takaful surplus dividend, first half 2026", "260.80");

		wallet("W012", "Chong Wei Lun", "040909146211", "018-273 6211", "weilun.chong@mail.demo",
				"No. 16, Jalan Puteri 5/2, Bandar Puteri, 47100 Puchong, Selangor", d(2026, 11, 18), WalletStatus.ACTIVE);

		w = wallet("W013", "Zulkifli bin Omar", "790425035385", "019-302 5385", "zulkifli.omar@mail.demo",
				"No. 60, Jalan Hospital, 15200 Kota Bharu, Kelantan", d(2025, 10, 14), WalletStatus.ACTIVE);
		payout(w, d(2026, 5, 6), PayoutType.MATURITY, "Maturity benefit - Etiqa Life Savings Plan", "7500.00");
		out(w, d(2026, 5, 8), TransactionType.WITHDRAWAL, "Withdrawal to a newly added bank account", "7000.00");
		payout(w, d(2026, 5, 9), PayoutType.MEDICAL, "Medical claim - outpatient treatment", "2100.00");
		w.changeStatus(WalletStatus.FROZEN, d(2026, 5, 10), "Wallet frozen",
				"Large withdrawal to a bank account added the same day. Held for a fraud check by Compliance.", "Nurul Izzati");

		w = wallet("W014", "Priya a/p Ramesh", "900617086156", "016-845 6156", "priya.ramesh@mail.demo",
				"No. 21, Jalan Kuching, 93200 Kuching, Sarawak", d(2026, 1, 5), WalletStatus.ACTIVE);
		payout(w, d(2026, 2, 11), PayoutType.DEATH, "Death benefit - mother's life policy", "18000.00");
		out(w, d(2026, 3, 1), TransactionType.WITHDRAWAL, "Withdrawal to Maybank ****6156", "4000.00");
		w.changeStatus(WalletStatus.FROZEN, d(2026, 9, 22), "Wallet frozen",
				"Court order received: the estate claim is under dispute. Funds are held until it is resolved.", "Rajesh Kumar");

		w = wallet("W015", "Ong Kah Seng", "650102075279", "012-566 5279", "kahseng.ong@mail.demo",
				"No. 14, Jalan Sentosa 3, 34000 Taiping, Perak", d(2025, 5, 20), WalletStatus.ACTIVE);
		payout(w, d(2025, 6, 15), PayoutType.MATURITY, "Maturity benefit - Etiqa Life Savings Plan", "9800.00");
		out(w, d(2025, 7, 1), TransactionType.WITHDRAWAL, "Withdrawal to Public Bank ****5279", "9800.00");
		w.changeStatus(WalletStatus.CLOSED, d(2025, 7, 5), "Wallet closed",
				"Closed at the customer's request after a full withdrawal.", "Lim Mei Ling");

		w = wallet("W016", "Aminah binti Yusof", "520811025436", "013-411 5436", "aminah.yusof@mail.demo",
				"No. 2, Kampung Bukit Tinggi, 06000 Jitra, Kedah", d(2025, 8, 2), WalletStatus.ACTIVE);
		payout(w, d(2025, 8, 20), PayoutType.MEDICAL, "Medical claim - cataract surgery", "3200.00");
		out(w, d(2026, 4, 3), TransactionType.DONATION, "Donation - surau welfare fund", "200.00");
		out(w, d(2026, 4, 3), TransactionType.WITHDRAWAL, "Remaining balance paid to next of kin", "3000.00");
		w.changeStatus(WalletStatus.CLOSED, d(2026, 4, 10), "Wallet closed",
				"Customer passed away. The remaining balance was paid to the next of kin.", "Lim Mei Ling");

		// the second demo customer sign-in (daniel@etiqa.demo), so officers and admins can find him by name or email
		w = wallet("W017", "Daniel Lim Wei Ming", "910318145527", "012-618 5527", "daniel@etiqa.demo",
				"No. 8, Jalan SS 2/24, 47300 Petaling Jaya, Selangor", d(2026, 6, 8), WalletStatus.ACTIVE);
		payout(w, d(2026, 7, 14), PayoutType.MEDICAL, "Medical claim - outpatient specialist", "1850.00");
		out(w, d(2026, 7, 20), TransactionType.WITHDRAWAL, "Withdrawal to CIMB Bank ****5678", "1000.00");
		payout(w, d(2026, 10, 10), PayoutType.TAKAFUL_DIVIDEND, "Takaful surplus dividend, third quarter 2026", "95.40");
	}

	// ---------------------------------------------------------------- helpers

	private Wallet wallet(String id, String name, String nric, String mobile, String email, String address,
			LocalDate opened, WalletStatus status) {
		Wallet w = new Wallet(id, name, nric, mobile, email, address, opened, status);
		w.addEvent(new StatusEvent(opened, "Wallet opened", OPENED_DETAIL, SELF, "t-ok"));
		wallets.add(w);
		return w;
	}

	private static void payout(Wallet w, LocalDate date, PayoutType type, String description, String amount) {
		w.addTransaction(new Transaction(date, TransactionType.PAYOUT, type, description, new BigDecimal(amount)));
	}

	private static void out(Wallet w, LocalDate date, TransactionType type, String description, String amount) {
		w.addTransaction(new Transaction(date, type, null, description, new BigDecimal(amount)));
	}

	private static LocalDate d(int y, int m, int day) { return LocalDate.of(y, m, day); }

	public synchronized void syncWalletStatusFromCompliance(String walletId, String email, boolean freeze, String remarks, String officerName) {
		wallets.stream()
				.filter(w -> w.getId().equalsIgnoreCase(walletId) || w.getEmail().equalsIgnoreCase(email))
				.findFirst()
				.ifPresent(w -> w.changeStatus(
						freeze ? WalletStatus.FROZEN : WalletStatus.ACTIVE,
						LocalDate.of(2026, 11, 30),
						freeze ? "Wallet frozen by Compliance" : "Wallet cleared by Compliance",
						remarks.isBlank() ? "Updated by Compliance Officer." : remarks,
						officerName));
	}

	public synchronized Optional<Wallet> findByEmail(String email) {
		if (email == null) return Optional.empty();
		return wallets.stream()
				.filter(w -> w.getEmail().equalsIgnoreCase(email.trim()))
				.findFirst();
	}
}
