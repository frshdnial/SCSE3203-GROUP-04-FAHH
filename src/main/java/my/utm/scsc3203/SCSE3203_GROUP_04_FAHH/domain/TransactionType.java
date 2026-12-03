package my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.domain;

/** Payouts add money to the wallet; every other type takes money out. */
public enum TransactionType {
	PAYOUT("Payout received", true),
	WITHDRAWAL("Withdrawal", false),
	REINVESTMENT("Reinvestment", false),
	DONATION("Donation", false);

	private final String label;
	private final boolean credit;

	TransactionType(String label, boolean credit) { this.label = label; this.credit = credit; }

	public String getLabel() { return label; }
	public boolean isCredit() { return credit; }
}
