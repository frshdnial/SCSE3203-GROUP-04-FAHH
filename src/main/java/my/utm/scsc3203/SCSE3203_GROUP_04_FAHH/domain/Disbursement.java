package my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.domain;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.service.DisbursementService;


/** M6: one approved payout on its way into a customer's eWallet. Sample data only. */
public class Disbursement {

	public enum Status {
		PROCESSING("Processing", "pending"),
		RETRYING("Retrying", "pending"),
		CREDITED("Credited", "approved"),
		FAILED("Failed", "rejected");

		private final String label, css;

		Status(String label, String css) { this.label = label; this.css = css; }

		public String getLabel() { return label; }
		public String getCss() { return css; }
	}

	private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("d MMM yyyy, h:mm a", Locale.US);

	public static String time(LocalDateTime t) {
		return t == null ? "" : TIME.format(t).replace("AM", "am").replace("PM", "pm");
	}

	private final String id, payoutId, customerName, walletId, product, bankName, accountNo;
	private final BigDecimal amount;
	private final LocalDateTime approvedAt;
	/** Set for sample payouts that the gateway will reject when the system picks them up. */
	private final String plannedFailure;
	private final List<Attempt> attempts = new ArrayList<>();
	private Status status;
	private LocalDateTime creditedAt;

	public Disbursement(String id, String payoutId, String customerName, String walletId, String product, String amount,
			String bankName, String accountNo, LocalDateTime approvedAt, String plannedFailure) {
		this.id = id; this.payoutId = payoutId; this.customerName = customerName; this.walletId = walletId;
		this.product = product; this.amount = new BigDecimal(amount); this.bankName = bankName;
		this.accountNo = accountNo; this.approvedAt = approvedAt; this.plannedFailure = plannedFailure;
		this.status = Status.PROCESSING;
	}

	public void log(Attempt a) {
		attempts.add(a);
		if (a.success()) { status = Status.CREDITED; creditedAt = a.at(); }
	}

	public void setStatus(Status s) { this.status = s; }

	public String getId() { return id; }
	public String getPayoutId() { return payoutId; }
	public String getCustomerName() { return customerName; }
	public String getWalletId() { return walletId; }
	public String getProduct() { return product; }
	public String getBankName() { return bankName; }
	public String getAccountNo() { return accountNo; }
	public BigDecimal getAmount() { return amount; }
	public String getAmountText() { return Fmt.money(amount); }
	public LocalDateTime getApprovedAt() { return approvedAt; }
	public LocalDateTime getCreditedAt() { return creditedAt; }
	public String getPlannedFailure() { return plannedFailure; }
	public List<Attempt> getAttempts() { return attempts; }
	public Status getStatus() { return status; }
	public String getStatusLabel() { return status.getLabel(); }
	public String getCss() { return status.getCss(); }
	public boolean isFailed() { return status == Status.FAILED; }
	public boolean isCredited() { return status == Status.CREDITED; }
	public boolean isOpen() { return status == Status.PROCESSING || status == Status.RETRYING; }
	public String getMaskedAccount() { return "**** " + accountNo.substring(Math.max(0, accountNo.length() - 4)); }
	public String getApprovedText() { return time(approvedAt); }
	public String getCreditedText() { return creditedAt == null ? "Not credited yet" : time(creditedAt); }
	public int getAttemptCount() { return attempts.size(); }

	/** The last failure reason, or empty when nothing has failed. */
	public String getFailReason() {
		for (int i = attempts.size() - 1; i >= 0; i--) if (!attempts.get(i).success()) return attempts.get(i).reason();
		return "";
	}

	/** Minutes from approval to credit. -1 while the money has not arrived. */
	public long getTurnaroundMinutes() {
		return creditedAt == null ? -1 : Duration.between(approvedAt, creditedAt).toMinutes();
	}

	public String getTurnaroundText() { return creditedAt == null ? "-" : minutes(getTurnaroundMinutes()); }

	public static String minutes(long m) {
		return m < 60 ? m + " min" : (m / 60) + " h " + String.format("%02d", m % 60) + " min";
	}

	/** Late: credited after the SLA, failed, or still open for longer than the SLA at the demo time. */
	public boolean isSlaBreached() {
		if (creditedAt != null) return getTurnaroundMinutes() > DisbursementService.SLA_MINUTES;
		if (status == Status.FAILED) return true;
		return Duration.between(approvedAt, DisbursementService.NOW).toMinutes() > DisbursementService.SLA_MINUTES;
	}

	public String getSlaText() {
		return isSlaBreached() ? "Breached" : "Within SLA";
	}

	public String getSlaCss() { return isSlaBreached() ? "rejected" : "approved"; }
}
