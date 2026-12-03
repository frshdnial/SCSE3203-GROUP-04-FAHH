package my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.domain;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.shared.DemoClock;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.shared.Fmt;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.shared.Nric;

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
		if (Nric.birthDate(nric).isEmpty()) throw new IllegalArgumentException("NRIC must be 12 digits starting with a real date.");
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
		String tone = switch (newStatus) {
			case ACTIVE -> "t-ok";
			case FROZEN -> "t-bad";
			case CLOSED -> "t-mute";
		};
		addEvent(new StatusEvent(date, title, detail, by, tone));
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

	/** From the NRIC's first 6 digits (YYMMDD). */
	public LocalDate getDateOfBirth() {
		return Nric.birthDate(nric).orElse(null);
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
	/** "W**3", for view-only screens such as the officer wallet lookup. */
	public String getMaskedId() { return Fmt.maskId(id); }
	public String getDateOfBirthText() { return Fmt.date(getDateOfBirth()); }
	public String getOpenedDateText() { return Fmt.date(openedDate); }
	public String getLastActivityText() { return Fmt.date(getLastActivityDate()); }
	public String getTotalReceivedText() { return Fmt.money(getTotalReceived()); }
	public String getTotalUsedText() { return Fmt.money(getTotalUsed()); }
	public String getBalanceText() { return Fmt.money(getBalance()); }
	/** Balance without "RM", e.g. "4,224.05" */
	public String getBalanceAmountText() { return Fmt.amount(getBalance()); }
	/** "10 days ago" */
	public String getLastActivityAgo() { return Fmt.daysAgo(getDaysInactive()); }
}
