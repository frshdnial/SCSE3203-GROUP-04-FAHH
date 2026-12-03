package my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.domain;

public enum WalletStatus {
	ACTIVE("Active"), FROZEN("Frozen"), CLOSED("Closed");

	private final String label;

	WalletStatus(String label) { this.label = label; }

	public String getLabel() { return label; }
}
