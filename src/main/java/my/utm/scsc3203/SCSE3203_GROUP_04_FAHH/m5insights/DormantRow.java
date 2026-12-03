package my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.m5insights;

import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.domain.Wallet;

/** One dormant wallet in the admin analytics table. */
public record DormantRow(Wallet wallet) {
	public String getHref() { return "/admin/wallets/" + wallet.getId(); }
	/** "132 days" */
	public String getDaysText() { return wallet.getDaysInactive() + " days"; }
	/** "View W005" for screen readers. */
	public String getLinkLabel() { return "View wallet " + wallet.getId(); }
}
