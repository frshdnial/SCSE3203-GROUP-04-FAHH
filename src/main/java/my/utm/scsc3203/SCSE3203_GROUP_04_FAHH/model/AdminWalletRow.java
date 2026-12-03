package my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.model;

import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.domain.Wallet;

/** A wallet plus the status action an admin can take on it (none for closed wallets). */
public class AdminWalletRow {

	private final Wallet wallet;
	private final StatusAction action;

	public AdminWalletRow(Wallet wallet) {
		this.wallet = wallet;
		this.action = StatusAction.forWallet(wallet).orElse(null);
	}

	public Wallet getWallet() { return wallet; }
	public StatusAction getAction() { return action; }
	public boolean hasAction() { return action != null; }
	public String getHref() { return "/admin/wallets/" + wallet.getId(); }
}
