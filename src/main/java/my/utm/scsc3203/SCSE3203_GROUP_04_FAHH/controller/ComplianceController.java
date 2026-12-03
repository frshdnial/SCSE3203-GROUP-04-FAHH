package my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.controller;

import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.servlet.http.HttpSession;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.model.User;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.service.DataStore;

@Controller
@RequestMapping("/compliance")
public class ComplianceController {

    private final DataStore store;

    public ComplianceController(DataStore store) {
        this.store = store;
    }

    @GetMapping("/dashboard")
    public String dashboard(@RequestParam(defaultValue = "TODAY") String period,
                            HttpSession session, Model model) {
        User u = (User) session.getAttribute("user");
        if (u == null) return "redirect:/login";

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
                model.addAttribute("highRiskCount", 4);
                model.addAttribute("flaggedAmount", 19400.00);
                model.addAttribute("restrictedCount", 7);
                model.addAttribute("retentionRate", 42.5);
                model.addAttribute("trendLabels", List.of("08:00", "11:00", "14:00", "17:00", "20:00", "23:00"));
                model.addAttribute("trendValues", List.of(0, 1, 0, 2, 1, 0));
            }
        }

        // Doughnut chart breakdown: [Active, Dormant, Restricted]
        model.addAttribute("walletBreakdown", List.of(14250, 410, 7));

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
}