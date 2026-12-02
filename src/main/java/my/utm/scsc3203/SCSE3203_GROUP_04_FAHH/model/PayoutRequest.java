package my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.model;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class PayoutRequest {
	public enum Status { PENDING, APPROVED, REJECTED }

	private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("d MMM yyyy", Locale.ENGLISH);

	private final String id, claimId, product, productKey, customerEmail, customerName, bankName, accountNo;
	private final double amount;
	private final LocalDate submittedOn;
	private Status status = Status.PENDING;
	private String reviewedBy, remarks;
	private LocalDate reviewedOn;

	public PayoutRequest(String id, String claimId, String product, String productKey, String customerEmail,
			String customerName, double amount, String bankName, String accountNo, LocalDate submittedOn) {
		this.id = id; this.claimId = claimId; this.product = product; this.productKey = productKey;
		this.customerEmail = customerEmail; this.customerName = customerName; this.amount = amount;
		this.bankName = bankName; this.accountNo = accountNo; this.submittedOn = submittedOn;
	}

	public void decide(Status status, String by, String remarks, LocalDate on) {
		this.status = status; this.reviewedBy = by; this.remarks = remarks; this.reviewedOn = on;
	}

	public String getId() { return id; }
	public String getClaimId() { return claimId; }
	public String getProduct() { return product; }
	public String getProductKey() { return productKey; }
	public String getCustomerEmail() { return customerEmail; }
	public String getCustomerName() { return customerName; }
	public double getAmount() { return amount; }
	public String getBankName() { return bankName; }
	public String getAccountNo() { return accountNo; }
	public String getMaskedAccount() { return "**** " + accountNo.substring(Math.max(0, accountNo.length() - 4)); }
	public String getSubmittedOn() { return submittedOn.format(FMT); }
	public Status getStatus() { return status; }
	public boolean isPending() { return status == Status.PENDING; }
	/** pending | approved | rejected - used as a CSS class for the status colour */
	public String getCss() { return status.name().toLowerCase(); }
	public String getStatusLabel() {
		return switch (status) { case PENDING -> "Under review"; case APPROVED -> "Approved"; case REJECTED -> "Rejected"; };
	}
	public String getReviewedBy() { return reviewedBy; }
	public String getReviewedOn() { return reviewedOn == null ? null : reviewedOn.format(FMT); }
	public String getRemarks() { return remarks; }
}
