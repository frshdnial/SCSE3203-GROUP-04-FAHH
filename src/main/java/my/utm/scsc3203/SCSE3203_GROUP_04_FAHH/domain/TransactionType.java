package my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.domain;

/** Payouts add money to the wallet; every other type takes money out. Icon and tone are for display. */
public enum TransactionType {
	PAYOUT("Payout received", true, "plus", "t-ok"),
	WITHDRAWAL("Withdrawal", false, "card", "t-info"),
	REINVESTMENT("Reinvestment", false, "trending", "p-takaful"),
	DONATION("Donation", false, "heart", "p-health");

	private final String label, icon, tone;
	private final boolean credit;

	TransactionType(String label, boolean credit, String icon, String tone) {
		this.label = label; this.credit = credit; this.icon = icon; this.tone = tone;
	}

	public String getLabel() { return label; }
	public boolean isCredit() { return credit; }
	/** Sprite icon id in fragments/icons.html */
	public String getIcon() { return icon; }
	/** Colour class in m1m5.css */
	public String getTone() { return tone; }
}
