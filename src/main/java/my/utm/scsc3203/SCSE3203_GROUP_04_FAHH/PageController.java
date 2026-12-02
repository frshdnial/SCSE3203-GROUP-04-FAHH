package my.utm.scsc3203.SCSE3203_GROUP_04_FAHH;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.SessionAttribute;

import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.model.Claim;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.model.PayoutRequest;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.model.Policy;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.model.User;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.model.WalletSummary;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.service.DataStore;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.service.DataStore.NotificationItem;

/** Handles customer dashboard and synced portal sub-pages. */
@Controller
public class PageController {

	private final DataStore store;

	public PageController(DataStore store) {
		this.store = store;
	}

	private void populateCustomerContext(User user, Model model, String active) {
		String email = user.getEmail();
		WalletSummary wallet = store.walletFor(email);
		List<Policy> policies = store.policiesFor(email);
		List<Claim> claims = store.claimsFor(email);
		List<PayoutRequest> payouts = store.payoutsFor(email);
		List<NotificationItem> notifications = store.notificationsFor(email);
		long assessmentCount = claims.stream().filter(c -> "ASSESSMENT".equals(c.getStatus())).count();
		long eligibleCount = store.eligibleClaims(email).size();

		model.addAttribute("active", active);
		model.addAttribute("wallet", wallet);
		model.addAttribute("policies", policies);
		model.addAttribute("claims", claims);
		model.addAttribute("payouts", payouts);
		model.addAttribute("notifications", notifications);
		model.addAttribute("notificationCount", notifications.size());
		model.addAttribute("totalCoverage", store.totalCoverageFor(email));
		model.addAttribute("assessmentCount", assessmentCount);
		model.addAttribute("eligibleCount", eligibleCount);
	}

	@GetMapping("/customer/dashboard")
	public String customerDashboard(@SessionAttribute("user") User user, Model model) {
		populateCustomerContext(user, model, "dashboard");
		return "customer-dashboard";
	}

	@GetMapping("/customer/wallet")
	public String customerWallet(@SessionAttribute("user") User user, Model model) {
		populateCustomerContext(user, model, "wallet");
		return "customer/wallet";
	}

	@GetMapping("/customer/policies")
	public String customerPolicies(@SessionAttribute("user") User user, Model model) {
		populateCustomerContext(user, model, "policies");
		return "customer/policies";
	}

	@GetMapping("/customer/insights")
	public String customerInsights(@SessionAttribute("user") User user, Model model) {
		populateCustomerContext(user, model, "insights");
		return "customer/insights";
	}

	@GetMapping("/customer/profile")
	public String customerProfile(@SessionAttribute("user") User user, Model model) {
		populateCustomerContext(user, model, "profile");
		return "customer/profile";
	}
}
