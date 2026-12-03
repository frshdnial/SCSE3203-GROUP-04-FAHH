package my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.model;

import java.math.BigDecimal;

import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.domain.Wallet;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.domain.Fmt;

/**
 * Can the customer close their wallet? Only an Active wallet with RM 0.00 left can be closed.
 * The demo wallet always has money in it, so ?balance=0 shows the page as if it were empty.
 */
public class WalletClosure {

	private final Wallet wallet;
	private final boolean zeroDemo;

	public WalletClosure(Wallet wallet, boolean zeroDemo) { this.wallet = wallet; this.zeroDemo = zeroDemo; }

	public Wallet getWallet() { return wallet; }
	public boolean isZeroDemo() { return zeroDemo; }

	public BigDecimal getBalance() { return zeroDemo ? BigDecimal.ZERO : wallet.getBalance(); }
	public String getBalanceText() { return Fmt.money(getBalance()); }

	public boolean hasMoneyLeft() { return getBalance().signum() > 0; }
	public boolean isAllowed() { return wallet.isActive() && !hasMoneyLeft(); }

	/** Money left: suggest a withdrawal (only possible on an Active wallet). */
	public boolean isShowWithdraw() { return wallet.isActive() && hasMoneyLeft(); }

	public String getBlockedTitle() {
		if (!wallet.isActive()) return "A " + wallet.getStatusLabel().toLowerCase() + " wallet cannot be closed here.";
		return "Your balance must be RM 0.00 before you close this wallet.";
	}

	public String getBlockedText() {
		if (wallet.isFrozen()) return "Call Customer Care. Your wallet must be reactivated before it can be closed.";
		if (wallet.isClosed()) return "This wallet is already closed.";
		return "You still have " + getBalanceText() + ". Withdraw it to your bank or donate it first, then come back.";
	}

	/** "Close wallet W001?" */
	public String getDialogTitle() { return "Close wallet " + wallet.getId() + "?"; }
}
