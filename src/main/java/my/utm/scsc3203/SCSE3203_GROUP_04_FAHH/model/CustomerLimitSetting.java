package my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class CustomerLimitSetting {
    private String customerEmail;
    private String tierCode;
    private double currentDailyLimit;
    private Double pendingDailyLimit;         // Null if no pending increase
    private LocalDateTime effectiveAt;        // 12 hours after request

    public CustomerLimitSetting(String customerEmail, String tierCode, double currentDailyLimit) {
        this.customerEmail = customerEmail;
        this.tierCode = tierCode;
        this.currentDailyLimit = currentDailyLimit;
    }

    public boolean hasPendingUpdate() {
        return pendingDailyLimit != null && effectiveAt != null;
    }

    public String getFormattedEffectiveAt() {
        if (effectiveAt == null) return "";
        return effectiveAt.format(DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a"));
    }

    public String getCustomerEmail() { return customerEmail; }
    public String getTierCode() { return tierCode; }
    public double getCurrentDailyLimit() { return currentDailyLimit; }
    public void setCurrentDailyLimit(double currentDailyLimit) { this.currentDailyLimit = currentDailyLimit; }
    public Double getPendingDailyLimit() { return pendingDailyLimit; }
    public void setPendingDailyLimit(Double pendingDailyLimit) { this.pendingDailyLimit = pendingDailyLimit; }
    public LocalDateTime getEffectiveAt() { return effectiveAt; }
    public void setEffectiveAt(LocalDateTime effectiveAt) { this.effectiveAt = effectiveAt; }
}