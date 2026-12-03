package my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.model;

import java.util.List;

import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.domain.StatusEvent;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.domain.Transaction;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.domain.Wallet;

/** Everything the My Wallet Overview page shows, already decided in Java. */
public class WalletOverview {

	public static final int RECENT_COUNT = 5;

	private final Wallet wallet;

	public WalletOverview(Wallet wallet) { this.wallet = wallet; }

	public Wallet getWallet() { return wallet; }

	/** "Wallet W001 - payouts land here, then you withdraw, reinvest or donate." */
	public String getSubtitle() {
		return "Wallet " + wallet.getId() + " - payouts land here, then you withdraw, reinvest or donate.";
	}

	public List<Transaction> getRecent() {
		return wallet.getTransactions().stream().limit(RECENT_COUNT).toList();
	}

	public boolean hasRecent() { return wallet.hasTransactions(); }

	public List<WalletSection> getSections() { return List.of(WalletSection.values()); }

	/** Withdraw, reinvest, donate and limits only work on an Active wallet. */
	public boolean isActionsEnabled() { return wallet.isActive(); }

	/** Link for a tile, or null (no link) when the wallet is frozen or closed. */
	public String tileHref(WalletSection s) { return isActionsEnabled() ? s.getHref() : null; }

	public String tileClass(WalletSection s) { return "tile " + s.getTone() + (isActionsEnabled() ? "" : " off"); }

	/** "true" when the tile is disabled, otherwise null so the attribute is left out. */
	public String tileDisabled() { return isActionsEnabled() ? null : "true"; }

	/** Shown once after the customer asks to close the wallet from Settings. */
	public String getClosureText() {
		return "We will close wallet " + wallet.getId()
				+ " within 3 working days and email you when it is done. This demo does not save it.";
	}

	// ---------------------------------------------------------------- frozen / closed banner

	public boolean hasNotice() { return !wallet.isActive(); }

	public String getNoticeTitle() {
		return wallet.isFrozen() ? "Your wallet is frozen. Withdraw, reinvest and donate are paused."
				: "This wallet is closed. It can no longer send or receive money.";
	}

	/** The reason recorded when the status changed (newest history entry). */
	public String getNoticeDetail() { return latestEvent().getDetail(); }

	/** "Since 10 May 2026, by Nurul Izzati. Call Customer Care if you have questions." */
	public String getNoticeMeta() {
		StatusEvent e = latestEvent();
		return "Since " + e.getDateText() + ", by " + e.getBy() + ". Call Customer Care if you have questions.";
	}

	public String getNoticeTone() { return wallet.isFrozen() ? "t-bad" : "t-mute"; }

	private StatusEvent latestEvent() { return wallet.getHistory().get(0); }
}
