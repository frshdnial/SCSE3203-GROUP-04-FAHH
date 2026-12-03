package my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.m1wallet;

import java.util.Optional;

import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.domain.Wallet;

/** What an admin can do to a wallet's status: freeze an Active one, reactivate a Frozen one. Closed: nothing. */
public enum StatusAction {
	FREEZE("freeze", "Freeze", "danger"),
	REACTIVATE("reactivate", "Reactivate", "okay");

	private final String key, label, tone;

	StatusAction(String key, String label, String tone) { this.key = key; this.label = label; this.tone = tone; }

	/** data-action value read by m1m5.js */
	public String getKey() { return key; }
	public String getLabel() { return label; }
	/** Small ghost button for table rows. */
	public String getSmallButtonClass() { return "btn sm ghost " + tone; }
	/** Full-size ghost button for the detail page. */
	public String getButtonClass() { return "btn ghost " + tone; }

	public static Optional<StatusAction> forWallet(Wallet w) {
		if (w.isActive()) return Optional.of(FREEZE);
		if (w.isFrozen()) return Optional.of(REACTIVATE);
		return Optional.empty();
	}
}
