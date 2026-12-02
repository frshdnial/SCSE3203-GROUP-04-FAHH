package my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.controller;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttribute;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.model.Claim;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.model.PayoutRequest;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.model.PayoutRequest.Status;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.model.User;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.service.DataStore;

@Controller
public class PayoutController {

	private final DataStore store;

	public PayoutController(DataStore store) { this.store = store; }

	// ---------------- CUSTOMER: request a payout ----------------

	@GetMapping("/customer/payouts")
	public String customerPayouts(@SessionAttribute("user") User user, Model m) {
		List<Claim> eligible = store.eligibleClaims(user.getEmail());
		List<PayoutRequest> mine = store.payoutsFor(user.getEmail());
		m.addAttribute("active", "payouts");
		m.addAttribute("eligible", eligible);
		m.addAttribute("mine", mine);
		m.addAttribute("eligibleTotal", eligible.stream().mapToDouble(Claim::getApprovedAmount).sum());
		m.addAttribute("pendingCount", mine.stream().filter(PayoutRequest::isPending).count());
		m.addAttribute("approvedTotal", mine.stream().filter(p -> p.getStatus() == Status.APPROVED)
				.mapToDouble(PayoutRequest::getAmount).sum());
		return "customer/payouts";
	}

	@PostMapping("/customer/payouts")
	public String submitPayout(@SessionAttribute("user") User user,
			@RequestParam(defaultValue = "") String claimId, @RequestParam(defaultValue = "") String bankName,
			@RequestParam(defaultValue = "") String accountNo, @RequestParam(defaultValue = "false") boolean declare,
			RedirectAttributes ra) {
		if (claimId.isBlank() || bankName.isBlank()) {
			ra.addFlashAttribute("error", "Choose a claim and a bank.");
		} else if (!accountNo.matches("\\d{8,16}")) {
			ra.addFlashAttribute("error", "Account number must be 8 to 16 digits.");
		} else if (!declare) {
			ra.addFlashAttribute("error", "Confirm the declaration before submitting.");
		} else {
			try {
				PayoutRequest p = store.submit(user, claimId, bankName, accountNo);
				ra.addFlashAttribute("success", "Request " + p.getId() + " submitted. An officer will review it shortly.");
			} catch (IllegalArgumentException e) {
				ra.addFlashAttribute("error", e.getMessage());
			}
		}
		return "redirect:/customer/payouts";
	}

	// ---------------- OFFICER: approve / reject ----------------

	@GetMapping("/officer/payouts")
	public String queue(@RequestParam(defaultValue = "PENDING") String status, Model m) {
		List<PayoutRequest> all = store.allPayouts();
		List<PayoutRequest> shown = status.equals("ALL") ? all
				: all.stream().filter(p -> p.getStatus().name().equals(status)).toList();
		m.addAttribute("active", "payouts");
		m.addAttribute("status", status);
		m.addAttribute("payouts", shown);
		List<PayoutRequest> pending = all.stream().filter(PayoutRequest::isPending).toList();
		m.addAttribute("pendingCount", pending.size());
		m.addAttribute("pendingTotal", pending.stream().mapToDouble(PayoutRequest::getAmount).sum());
		m.addAttribute("approvedCount", all.stream().filter(p -> p.getStatus() == Status.APPROVED).count());
		m.addAttribute("rejectedCount", all.stream().filter(p -> p.getStatus() == Status.REJECTED).count());
		return "officer/payouts";
	}

	@GetMapping("/officer/payouts/{id}")
	public String review(@PathVariable String id, @SessionAttribute("user") User officer, Model m) {
		PayoutRequest p = store.findPayout(id).orElse(null);
		if (p == null) return "redirect:/officer/payouts";
		m.addAttribute("active", "payouts");
		m.addAttribute("p", p);
		m.addAttribute("claim", store.findClaim(p.getClaimId()).orElse(null));
		m.addAttribute("canApprove", p.getAmount() <= officer.getApprovalLimit());
		return "officer/payout-review";
	}

	@PostMapping("/officer/payouts/{id}/decision")
	public String decide(@PathVariable String id, @RequestParam String decision,
			@RequestParam(defaultValue = "") String remarks, @SessionAttribute("user") User officer,
			RedirectAttributes ra) {
		try {
			boolean approve = decision.equals("approve");
			PayoutRequest p = store.review(id, officer, approve, remarks.trim());
			ra.addFlashAttribute("success", "Request " + p.getId() + (approve ? " approved." : " rejected."));
			return "redirect:/officer/payouts";
		} catch (IllegalArgumentException | IllegalStateException e) {
			ra.addFlashAttribute("error", e.getMessage());
			return "redirect:/officer/payouts/" + id;
		}
	}
}
