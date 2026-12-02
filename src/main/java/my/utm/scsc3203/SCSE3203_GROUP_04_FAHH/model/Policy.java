package my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.model;

/** Active insurance or takaful policy displayed on the customer dashboard and policy view. */
public class Policy {

	private final String id, ownerEmail, title, subtitle, productKey, statusLabel, statusTone;
	private final int progressPercent;
	private final String primaryLabel, primaryValue, secondaryLabel, secondaryValue;
	private final double sumInsured;

	public Policy(String id, String ownerEmail, String title, String subtitle, String productKey,
			String statusLabel, String statusTone, int progressPercent, String primaryLabel, String primaryValue,
			String secondaryLabel, String secondaryValue, double sumInsured) {
		this.id = id;
		this.ownerEmail = ownerEmail;
		this.title = title;
		this.subtitle = subtitle;
		this.productKey = productKey;
		this.statusLabel = statusLabel;
		this.statusTone = statusTone;
		this.progressPercent = progressPercent;
		this.primaryLabel = primaryLabel;
		this.primaryValue = primaryValue;
		this.secondaryLabel = secondaryLabel;
		this.secondaryValue = secondaryValue;
		this.sumInsured = sumInsured;
	}

	public String getId() { return id; }
	public String getOwnerEmail() { return ownerEmail; }
	public String getTitle() { return title; }
	public String getSubtitle() { return subtitle; }
	public String getProductKey() { return productKey; }
	public String getStatusLabel() { return statusLabel; }
	public String getStatusTone() { return statusTone; }
	public int getProgressPercent() { return progressPercent; }
	public String getPrimaryLabel() { return primaryLabel; }
	public String getPrimaryValue() { return primaryValue; }
	public String getSecondaryLabel() { return secondaryLabel; }
	public String getSecondaryValue() { return secondaryValue; }
	public double getSumInsured() { return sumInsured; }
}
