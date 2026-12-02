package my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.model;

public class Claim {
	private final String id, ownerEmail, product, productKey, description, status;
	private final double approvedAmount;

	public Claim(String id, String ownerEmail, String product, String productKey,
			String description, double approvedAmount, String status) {
		this.id = id; this.ownerEmail = ownerEmail; this.product = product; this.productKey = productKey;
		this.description = description; this.approvedAmount = approvedAmount; this.status = status;
	}

	public String getId() { return id; }
	public String getOwnerEmail() { return ownerEmail; }
	public String getProduct() { return product; }
	/** motor | travel | health | takaful - drives the colour coding */
	public String getProductKey() { return productKey; }
	public String getDescription() { return description; }
	public double getApprovedAmount() { return approvedAmount; }
	/** APPROVED or ASSESSMENT */
	public String getStatus() { return status; }
}
