package my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.domain;

import java.util.Arrays;

/** Status filter for wallet search. "Active" includes dormant wallets, because they are still active. */
public enum WalletFilter {
	ALL("All"), ACTIVE("Active"), FROZEN("Frozen"), CLOSED("Closed"), DORMANT("Dormant");

	private final String label;

	WalletFilter(String label) { this.label = label; }

	public String getLabel() { return label; }
	public String getKey() { return name().toLowerCase(); }

	public boolean matches(Wallet w) {
		return switch (this) {
			case ALL -> true;
			case ACTIVE -> w.isActive();
			case FROZEN -> w.isFrozen();
			case CLOSED -> w.isClosed();
			case DORMANT -> w.isDormant();
		};
	}

	/** "frozen" -> FROZEN. Blank or unknown -> ALL. */
	public static WalletFilter from(String key) {
		return Arrays.stream(values()).filter(f -> f.getKey().equalsIgnoreCase(key == null ? "" : key.trim()))
				.findFirst().orElse(ALL);
	}
}
