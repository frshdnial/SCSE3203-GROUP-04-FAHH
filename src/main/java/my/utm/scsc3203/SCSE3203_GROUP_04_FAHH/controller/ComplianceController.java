package my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.controller;

import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.servlet.http.HttpSession;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.model.RiskAlert;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.model.User;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.service.DataStore;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.service.MockDataService;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.domain.Transaction;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.domain.TransactionType;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.model.RiskTransaction;

@Controller
@RequestMapping("/compliance")
public class ComplianceController {

    private final DataStore store;
    private final MockDataService mockData;

    public ComplianceController(DataStore store, MockDataService mockData) {
        this.store = store;
        this.mockData = mockData;
    }

    // M8: Compliance Dashboard and Analytics
    @GetMapping("/dashboard")
    public String dashboard(@RequestParam(defaultValue = "TODAY") String period,
                            HttpSession session, Model model) {
        User u = (User) session.getAttribute("user");
        if (u == null) return "redirect:/login";

        List<RiskAlert> allAlerts = store.getRiskAlerts("ALL");
        long liveHighRiskCount = allAlerts.stream().filter(a -> a.getRiskScore() >= 75).count();
        long liveFrozenCount = allAlerts.stream().filter(a -> "FROZEN".equals(a.getStatus())).count();
        double liveFlaggedAmount = allAlerts.stream()
                .filter(a -> a.getRiskScore() >= 75)
                .flatMap(a -> a.getTransactions().stream())
                .filter(tx -> tx.isFlagged())
                .mapToDouble(tx -> tx.getAmount())
                .sum();

        model.addAttribute("currentUser", u);
        model.addAttribute("period", period.toUpperCase());

        // Dynamic dummy metrics based on selected filter ("Today", "Last 7 days", "Last 30 days")
        switch (period.toUpperCase()) {
            case "7D" -> {
                model.addAttribute("totalFloat", 3420500.00);
                model.addAttribute("activeWalletCount", 14250);
                model.addAttribute("highRiskCount", 18);
                model.addAttribute("flaggedAmount", 74200.00);
                model.addAttribute("restrictedCount", 7);
                model.addAttribute("retentionRate", 44.2);
                model.addAttribute("trendLabels", List.of("Fri", "Sat", "Sun", "Mon", "Tue", "Wed", "Thu"));
                model.addAttribute("trendValues", List.of(2, 1, 3, 4, 2, 3, 3));
            }
            case "30D" -> {
                model.addAttribute("totalFloat", 3420500.00);
                model.addAttribute("activeWalletCount", 14250);
                model.addAttribute("highRiskCount", 64);
                model.addAttribute("flaggedAmount", 289500.00);
                model.addAttribute("restrictedCount", 12);
                model.addAttribute("retentionRate", 46.8);
                model.addAttribute("trendLabels", List.of("Week 1", "Week 2", "Week 3", "Week 4"));
                model.addAttribute("trendValues", List.of(12, 19, 15, 18));
            }
            default -> { // TODAY
                model.addAttribute("totalFloat", 3420500.00);
                model.addAttribute("activeWalletCount", 14250);
                model.addAttribute("highRiskCount", liveHighRiskCount);
                model.addAttribute("flaggedAmount", liveFlaggedAmount);
                model.addAttribute("restrictedCount", liveFrozenCount);
                model.addAttribute("retentionRate", 42.5);
                model.addAttribute("trendLabels", List.of("08:00", "11:00", "14:00", "17:00", "20:00", "23:00"));
                model.addAttribute("trendValues", List.of(0, 0, 0, 0, (int) liveHighRiskCount, 0));
            }
        }

        // Doughnut chart breakdown: [Active, Dormant, Restricted]
        model.addAttribute("walletBreakdown", List.of(14250, 410, (int) liveFrozenCount));

        return "compliance/compliance-dashboard";
    }

    @GetMapping("/report/export")
    public String exportReport(@RequestParam(defaultValue = "TODAY") String period,
                               @RequestParam(defaultValue = "PDF") String format,
                               HttpSession session, RedirectAttributes ra) {
        User u = (User) session.getAttribute("user");
        if (u == null) return "redirect:/login";

        ra.addFlashAttribute("success",
                "Exported BNM Compliance Report (" + format + ") for period: " + period + ".");
        return "redirect:/compliance/dashboard?period=" + period;
    }

    // M8: Risk Alert
    @GetMapping("/alerts")
    public String riskAlerts(@RequestParam(defaultValue = "ALL") String risk,
                             HttpSession session, Model model) {
        User u = (User) session.getAttribute("user");
        if (u == null) return "redirect:/login";

        List<RiskAlert> all = store.getRiskAlerts("ALL");
        long highCount = all.stream().filter(a -> a.getRiskScore() >= 75).count();
        long medCount = all.stream().filter(a -> a.getRiskScore() >= 50 && a.getRiskScore() < 75).count();
        long frozenCount = all.stream().filter(a -> "FROZEN".equals(a.getStatus())).count();

        model.addAttribute("currentUser", u);
        model.addAttribute("riskFilter", risk.toUpperCase());
        model.addAttribute("highCount", highCount);
        model.addAttribute("medCount", medCount);
        model.addAttribute("frozenCount", frozenCount);
        model.addAttribute("alerts", store.getRiskAlerts(risk));

        return "compliance/alerts";
    }

    @GetMapping("/alerts/{walletId}")
    public String alertDetail(@PathVariable String walletId, HttpSession session, Model model, RedirectAttributes ra) {
        User u = (User) session.getAttribute("user");
        if (u == null) return "redirect:/login";

        RiskAlert alert = store.findAlertByWallet(walletId);
        if (alert == null) {
            ra.addFlashAttribute("error", "Suspicious account record not found.");
            return "redirect:/compliance/alerts";
        }

        model.addAttribute("currentUser", u);

        // Sync transactions, balance, risk score, and explanations with MockDataService
        mockData.findByEmail(alert.getCustomerEmail()).ifPresent(wallet -> {
            alert.getTransactions().clear();
            alert.getExplanations().clear();

            int idx = 1;
            int highWithdrawalCount = 0;
            double totalOutflow = 0.0;

            for (Transaction tx : wallet.getTransactions()) {
                double amt = tx.getAmount().doubleValue();
                boolean isSuspicious = tx.getType() == TransactionType.WITHDRAWAL && amt >= 2000.00;
                if (isSuspicious) {
                    highWithdrawalCount++;
                }
                if (tx.getType() != TransactionType.PAYOUT) {
                    totalOutflow += amt;
                }
                alert.getTransactions().add(new RiskTransaction(
                        "TX-" + String.format("%04d", idx++),
                        tx.getDate().toString(),
                        tx.getType().name(),
                        amt,
                        tx.getDescription(),
                        isSuspicious
                ));
            }

            // Recompute score & explanations from actual wallet activity
            int computedScore = 25; // baseline behavioral score
            if (highWithdrawalCount >= 2) {
                computedScore += 35;
                alert.getExplanations().add("[+35 pts] High-Value Outflow Pattern: " + highWithdrawalCount
                        + " bank withdrawals >= RM 2,000.00 detected to linked account.");
            } else if (highWithdrawalCount == 1) {
                computedScore += 20;
                alert.getExplanations().add("[+20 pts] Single Large Withdrawal: 1 bank withdrawal >= RM 2,000.00 recorded.");
            }

            if (totalOutflow >= 10000.00) {
                computedScore += 20;
                alert.getExplanations().add(String.format("[+20 pts] Cumulative Outflow Volume: RM %,.2f total outbound movement across wallet lifecycle.", totalOutflow));
            }

            if (wallet.getTransactions().size() >= 10) {
                computedScore += 8;
                alert.getExplanations().add("[+8 pts] High Transaction Frequency: " + wallet.getTransactions().size() + " recorded ledger entries.");
            }

            alert.setWalletBalance(wallet.getBalance().doubleValue());
            alert.setRiskScore(Math.min(computedScore, 100));
            alert.setTriggerSummary(highWithdrawalCount + " high-value withdrawals (>= RM 2,000) • Total outflow RM "
                    + String.format("%,.2f", totalOutflow));
        });

        model.addAttribute("alert", alert);
        return "compliance/alerts-detail";
    }

    @PostMapping("/alerts/{walletId}/decide")
    public String decideAccount(@PathVariable String walletId,
                                @RequestParam String decision,
                                @RequestParam(defaultValue = "") String remarks,
                                HttpSession session, RedirectAttributes ra) {
        User u = (User) session.getAttribute("user");
        if (u == null) return "redirect:/login";

        store.decideAlert(walletId, decision, remarks);

        RiskAlert alert = store.findAlertByWallet(walletId);
        if (alert != null) {
            mockData.syncWalletStatusFromCompliance(
                    walletId, alert.getCustomerEmail(), "FROZEN".equals(decision), remarks, u.getName());
        }

        ra.addFlashAttribute("success", "Account " + walletId + " has been marked as " + decision + ".");
        return "redirect:/compliance/alerts/" + walletId;
    }

    @GetMapping("/limits")
    public String viewTierLimits(HttpSession session, Model model) {
        User u = (User) session.getAttribute("user");
        if (u == null) return "redirect:/login";

        model.addAttribute("currentUser", u);
        model.addAttribute("tierLimits", store.getTierLimits());
        return "compliance/limits";
    }

    @PostMapping("/limits/{tierCode}")
    public String updateTierLimit(@PathVariable String tierCode,
                                  @RequestParam double maxBalance,
                                  @RequestParam double dailyWithdrawal,
                                  @RequestParam double monthlyTransaction,
                                  @RequestParam String regulatoryNote,
                                  HttpSession session, RedirectAttributes ra) {
        User u = (User) session.getAttribute("user");
        if (u == null) return "redirect:/login";

        try {
            store.updateTierLimit(tierCode, maxBalance, dailyWithdrawal, monthlyTransaction, regulatoryNote, u.getName());
            ra.addFlashAttribute("success", "Regulatory limits for " + tierCode + " updated successfully.");
        } catch (IllegalArgumentException ex) {
            ra.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/compliance/limits";
    }
}