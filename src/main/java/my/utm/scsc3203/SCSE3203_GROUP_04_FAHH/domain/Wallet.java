package my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.domain;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.shared.DemoClock;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.shared.Fmt;

/**
 * A customer's eWallet. The balance is never stored: it is always total received minus total used.
 * Transactions and status history are kept newest first.
 */
public class Wallet {

	public static final int DORMANT_AFTER_DAYS = 90;

	private static final Comparator<Transaction> NEWEST_TX = Comparator.comparing(Transaction::getDate).reversed();
	private static final Comparator<StatusEvent> NEWEST_EVENT = Comparator.comparing(StatusEvent::getDate).reversed();

	private final String id, customerName, nric, mobile, email, address;
	private final LocalDate openedDate;
	private WalletStatus status;
	private final List<Transaction> transactions = new ArrayList<>();
	private final List<StatusEvent> history = new ArrayList<>();

	public Wallet(String id, String customerName, String nric, String mobile, String email, String address,
			LocalDate openedDate, WalletStatus status) {
		if (nric == null || !nric.matches("\\d{12}")) throw new IllegalArgumentException("NRIC must be 12 digits.");
		this.id = id; this.customerName = customerName; this.nric = nric; this.mobile = mobile;
		this.email = email; this.address = address; this.openedDate = openedDate; this.status = status;
	}

	public void addTransaction(Transaction t) {
		transactions.add(t);
		transactions.sort(NEWEST_TX);
	}

	public void addEvent(StatusEvent e) {
		history.add(e);
		history.sort(NEWEST_EVENT);
	}

	/** Changes the status and records why in the history. */
	public void changeStatus(WalletStatus newStatus, LocalDate date, String title, String detail, String by) {
		this.status = newStatus;
		addEvent(new StatusEvent(date, title, detail, by));
	}

	public String getId() { return id; }
	public String getCustomerName() { return customerName; }
	public String getNric() { return nric; }
	public String getMobile() { return mobile; }
	public String getEmail() { return email; }
	public String getAddress() { return address; }
	public LocalDate getOpenedDate() { return openedDate; }
	public WalletStatus getStatus() { return status; }
	public List<Transaction> getTransactions() { return List.copyOf(transactions); }
	public List<StatusEvent> getHistory() { return List.copyOf(history); }

	/** NRIC starts with YYMMDD. Years after the current two-digit year belong to the 1900s. */
	public LocalDate getDateOfBirth() {
		int yy = Integer.parseInt(nric.substring(0, 2));
		int century = yy > DemoClock.today().getYear() % 100 ? 1900 : 2000;
		return LocalDate.of(century + yy, Integer.parseInt(nric.substring(2, 4)), Integer.parseInt(nric.substring(4, 6)));
	}

	public BigDecimal getTotalReceived() { return sum(true); }
	public BigDecimal getTotalUsed() { return sum(false); }
	public BigDecimal getBalance() { return getTotalReceived().subtract(getTotalUsed()); }

	private BigDecimal sum(boolean credit) {
		return transactions.stream().filter(t -> t.isCredit() == credit)
				.map(Transaction::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
	}

	/** Date of the newest transaction, or the opened date if there are none yet. */
	public LocalDate getLastActivityDate() {
		return transactions.isEmpty() ? openedDate : transactions.get(0).getDate();
	}

	public long getDaysInactive() { return ChronoUnit.DAYS.between(getLastActivityDate(), DemoClock.today()); }

	/** Active, but nothing has happened for more than 90 days. */
	public boolean isDormant() { return status == WalletStatus.ACTIVE && getDaysInactive() > DORMANT_AFTER_DAYS; }

	public boolean isActive() { return status == WalletStatus.ACTIVE; }
	public boolean isFrozen() { return status == WalletStatus.FROZEN; }
	public boolean isClosed() { return status == WalletStatus.CLOSED; }
	public boolean hasTransactions() { return !transactions.isEmpty(); }

	public String getStatusLabel() { return status.getLabel(); }
	/** CSS class for the status chip in m1m5.css: st-active, st-frozen or st-closed. */
	public String getStatusClass() { return "st-" + status.name().toLowerCase(); }
	public String getMaskedNric() { return Fmt.maskNric(nric); }
	public String getDateOfBirthText() { return Fmt.date(getDateOfBirth()); }
	public String getOpenedDateText() { return Fmt.date(openedDate); }
	public String getLastActivityText() { return Fmt.date(getLastActivityDate()); }
	public String getTotalReceivedText() { return Fmt.money(getTotalReceived()); }
	public String getTotalUsedText() { return Fmt.money(getTotalUsed()); }
	public String getBalanceText() { return Fmt.money(getBalance()); }
}
