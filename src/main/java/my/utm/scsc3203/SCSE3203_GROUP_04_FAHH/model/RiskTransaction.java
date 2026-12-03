package my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.model;

public class RiskTransaction {
    private final String txId;
    private final String timestamp;
    private final String type;
    private final double amount;
    private final String destination;
    private final boolean flagged;

    public RiskTransaction(String txId, String timestamp, String type, double amount, String destination, boolean flagged) {
        this.txId = txId;
        this.timestamp = timestamp;
        this.type = type;
        this.amount = amount;
        this.destination = destination;
        this.flagged = flagged;
    }

    public String getTxId() { return txId; }
    public String getTimestamp() { return timestamp; }
    public String getType() { return type; }
    public double getAmount() { return amount; }
    public String getDestination() { return destination; }
    public boolean isFlagged() { return flagged; }
}