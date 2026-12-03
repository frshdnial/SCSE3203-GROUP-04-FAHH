package my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.model;

import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.domain.Wallet;

/** One officer lookup match: the wallet plus a clear CAN / CANNOT receive a payout verdict. */
public class LookupRow {

	private final Wallet wallet;

	public LookupRow(Wallet wallet) { this.wallet = wallet; }

	public Wallet getWallet() { return wallet; }

	/** Only Active wallets (dormant ones included) can receive a payout. */
	public boolean isCanReceive() { return wallet.isActive(); }

	public String getVerdict() { return isCanReceive() ? "CAN receive a payout" : "CANNOT receive a payout"; }

	public String getVerdictClass() { return "verdict " + (isCanReceive() ? "t-ok" : "t-bad"); }

	public String getVerdictIcon() { return isCanReceive() ? "check" : "close"; }

	public String getReason() {
		if (wallet.isFrozen()) return "The wallet is frozen. Pay this payout to the customer's bank account instead.";
		if (wallet.isClosed()) return "The wallet is closed. Pay this payout to the customer's bank account instead.";
		if (wallet.isDormant())
			return "Active, but dormant for " + wallet.getDaysInactive()
					+ " days. Confirm with the customer that they still use this wallet.";
		return "The wallet is active. The payout can be paid straight into it.";
	}
}
