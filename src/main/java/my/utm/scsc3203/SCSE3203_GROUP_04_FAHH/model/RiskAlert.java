package my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.model;

import java.util.ArrayList;
import java.util.List;

public class RiskAlert {
    private final String walletId;
    private final String customerName;
    private final String customerEmail;
    private final String tierName;
    private final double currentBalance;
    private double walletBalance;
    private int riskScore;
    private String triggerSummary;
    private String primaryTrigger;
    private String lastActivity;
    private String status; // "FLAGGED", "UNDER_REVIEW", "FROZEN", "CLEARED"
    private String officerRemarks;
    private final List<String> explanations = new ArrayList<>();
    private final List<RiskTransaction> transactions = new ArrayList<>();
    

    public RiskAlert(String walletId, String customerName, String customerEmail, String tierName,
                     double currentBalance, int riskScore, String primaryTrigger,
                     String lastActivity, String status) {
        this.walletId = walletId;
        this.customerName = customerName;
        this.customerEmail = customerEmail;
        this.tierName = tierName;
        this.currentBalance = currentBalance;
        this.riskScore = riskScore;
        this.primaryTrigger = primaryTrigger;
        this.lastActivity = lastActivity;
        this.status = status;
    }

    public String getWalletId() { return walletId; }
    public String getCustomerName() { return customerName; }
    public String getCustomerEmail() { return customerEmail; }
    public String getTierName() { return tierName; }
    public double getCurrentBalance() { return currentBalance; }
    public void setWalletBalance(double walletBalance) { this.walletBalance = walletBalance; }
    public int getRiskScore() { return riskScore; }
    public void setRiskScore(int riskScore) { this.riskScore = riskScore; }
    public void setTriggerSummary(String triggerSummary) { this.triggerSummary = triggerSummary; }
    public String getPrimaryTrigger() { return primaryTrigger; }
    public void setPrimaryTrigger(String primaryTrigger) { this.primaryTrigger = primaryTrigger; }
    public String getLastActivity() { return lastActivity; }
    public void setLastActivity(String lastActivity) { this.lastActivity = lastActivity; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getOfficerRemarks() { return officerRemarks; }
    public void setOfficerRemarks(String officerRemarks) { this.officerRemarks = officerRemarks; }
    public List<String> getExplanations() { return explanations; }
    public List<RiskTransaction> getTransactions() { return transactions; }
}