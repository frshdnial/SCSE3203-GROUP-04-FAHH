package my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.model;

public class WalletTierLimit {
    private String tierCode;          // e.g. TIER_1_BASIC, TIER_2_VERIFIED, TIER_3_PREMIUM
    private String tierName;          // e.g. Basic (Non-eKYC), Standard Verified (eKYC), Premium Policyholder
    private String kycRequirement;
    private double maxBalance;        // BNM e-Money wallet size cap (RM)
    private double dailyWithdrawal;   // Daily bank withdrawal cap (RM)
    private double monthlyTransaction;// Monthly cumulative outflow cap (RM)
    private String updatedBy;
    private String lastUpdated;
    private String regulatoryNote;

    public WalletTierLimit(String tierCode, String tierName, String kycRequirement,
                           double maxBalance, double dailyWithdrawal, double monthlyTransaction,
                           String updatedBy, String lastUpdated, String regulatoryNote) {
        this.tierCode = tierCode;
        this.tierName = tierName;
        this.kycRequirement = kycRequirement;
        this.maxBalance = maxBalance;
        this.dailyWithdrawal = dailyWithdrawal;
        this.monthlyTransaction = monthlyTransaction;
        this.updatedBy = updatedBy;
        this.lastUpdated = lastUpdated;
        this.regulatoryNote = regulatoryNote;
    }

    public String getTierCode() { return tierCode; }
    public String getTierName() { return tierName; }
    public String getKycRequirement() { return kycRequirement; }
    public double getMaxBalance() { return maxBalance; }
    public void setMaxBalance(double maxBalance) { this.maxBalance = maxBalance; }
    public double getDailyWithdrawal() { return dailyWithdrawal; }
    public void setDailyWithdrawal(double dailyWithdrawal) { this.dailyWithdrawal = dailyWithdrawal; }
    public double getMonthlyTransaction() { return monthlyTransaction; }
    public void setMonthlyTransaction(double monthlyTransaction) { this.monthlyTransaction = monthlyTransaction; }
    public String getUpdatedBy() { return updatedBy; }
    public void setUpdatedBy(String updatedBy) { this.updatedBy = updatedBy; }
    public String getLastUpdated() { return lastUpdated; }
    public void setLastUpdated(String lastUpdated) { this.lastUpdated = lastUpdated; }
    public String getRegulatoryNote() { return regulatoryNote; }
    public void setRegulatoryNote(String regulatoryNote) { this.regulatoryNote = regulatoryNote; }
}