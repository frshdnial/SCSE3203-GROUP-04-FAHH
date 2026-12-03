package my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.domain;

public enum PayoutType {
	MATURITY("Maturity benefit"),
	DEATH("Death benefit"),
	MEDICAL("Medical claim"),
	TAKAFUL_DIVIDEND("Takaful dividend");

	private final String label;

	PayoutType(String label) { this.label = label; }

	public String getLabel() { return label; }
}
