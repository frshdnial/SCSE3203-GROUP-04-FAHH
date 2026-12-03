package my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.domain;

import java.math.BigDecimal;
import java.time.LocalDate;

import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.shared.Fmt;

/** One wallet movement. The amount is always positive; the type decides whether it adds or takes away. */
public class Transaction {

	private final LocalDate date;
	private final TransactionType type;
	private final PayoutType payoutType;
	private final String description;
	private final BigDecimal amount;

	public Transaction(LocalDate date, TransactionType type, PayoutType payoutType, String description, BigDecimal amount) {
		if (amount.signum() <= 0) throw new IllegalArgumentException("Amount must be more than zero.");
		if ((type == TransactionType.PAYOUT) != (payoutType != null))
			throw new IllegalArgumentException("A payout type is required for payouts and not allowed otherwise.");
		this.date = date; this.type = type; this.payoutType = payoutType;
		this.description = description; this.amount = amount;
	}

	public LocalDate getDate() { return date; }
	public TransactionType getType() { return type; }
	public PayoutType getPayoutType() { return payoutType; }
	public String getDescription() { return description; }
	public BigDecimal getAmount() { return amount; }
	public boolean isCredit() { return type.isCredit(); }

	public String getDateText() { return Fmt.date(date); }
	public String getTypeLabel() { return type.getLabel(); }
	public String getPayoutTypeLabel() { return payoutType == null ? "" : payoutType.getLabel(); }
	public String getAmountText() { return Fmt.money(amount); }
	/** "+ RM 2,500.00" or "- RM 2,000.00" */
	public String getSignedAmountText() { return (isCredit() ? "+ " : "- ") + Fmt.money(amount); }

	/** Payout type for payouts ("Medical claim"), otherwise the type ("Withdrawal"). */
	public String getTitle() { return payoutType == null ? type.getLabel() : payoutType.getLabel(); }
	/** "Withdrawal to Maybank ****1098 - 20 Nov 2026" */
	public String getMetaText() { return description + " - " + getDateText(); }
	public String getIcon() { return type.getIcon(); }
	public String getTone() { return type.getTone(); }
	/** "amt plus" (green, money in) or "amt minus" */
	public String getAmountClass() { return isCredit() ? "amt plus" : "amt minus"; }
}
