package my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttribute;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.domain.Disbursement.Status;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.model.User;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.domain.Disbursement;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.service.DisbursementService;

/**
 * M6: Disbursement &amp; Performance Analytics, for finance officers (AuthInterceptor guards /finance/**).
 * UC601 process approved payouts, UC602 retry failed disbursement, UC603 monitor disbursement performance.
 */
@Controller
@RequestMapping("/finance/disbursements")
public class DisbursementController {

	private final DisbursementService service;

	public DisbursementController(DisbursementService service) { this.service = service; }

	/** UC603: speed, success rate, failure reasons and SLA breaches. Read only. */
	@GetMapping
	public String performance(Model model) {
		model.addAttribute("active", "fin-performance");
		model.addAttribute("p", service.performance());
		model.addAttribute("failedCount", service.count(Status.FAILED));
		model.addAttribute("sla", DisbursementService.SLA_MINUTES);
		model.addAttribute("asAt", Disbursement.time(DisbursementService.NOW));
		return "finance/performance";
	}

	/** UC601: every approved payout and what the system did with it. */
	@GetMapping("/log")
	public String log(@RequestParam(defaultValue = "ALL") String status, Model model) {
		String wanted = status.toUpperCase();
		boolean known = wanted.equals("ALL") || java.util.Arrays.stream(Status.values()).anyMatch(s -> s.name().equals(wanted));
		String key = known ? wanted : "ALL";
		model.addAttribute("active", "fin-log");
		model.addAttribute("status", key);
		model.addAttribute("tabs", service.statusTabs());
		model.addAttribute("rows", service.byStatus(key));
		model.addAttribute("waiting", service.count(Status.PROCESSING) + service.count(Status.RETRYING));
		model.addAttribute("failedCount", service.count(Status.FAILED));
		return "finance/disbursements";
	}

	/** UC601: the system runs the waiting payouts now (the real system does this by itself, all day). */
	@PostMapping("/run")
	public String run(RedirectAttributes ra) {
		ra.addFlashAttribute("success", service.processWaiting());
		return "redirect:/finance/disbursements/log";
	}

	/** UC602: payouts that failed 3 automatic tries. */
	@GetMapping("/failed")
	public String failed(Model model) {
		model.addAttribute("active", "fin-failed");
		model.addAttribute("rows", service.byStatus("FAILED"));
		model.addAttribute("failedCount", service.count(Status.FAILED));
		return "finance/failed";
	}

	@GetMapping("/{id}")
	public String detail(@PathVariable String id, Model model, RedirectAttributes ra) {
		Disbursement d = service.find(id).orElse(null);
		if (d == null) {
			ra.addFlashAttribute("error", "Disbursement not found.");
			return "redirect:/finance/disbursements/log";
		}
		model.addAttribute("active", d.isFailed() ? "fin-failed" : "fin-log");
		model.addAttribute("d", d);
		model.addAttribute("maxAuto", DisbursementService.MAX_AUTO_ATTEMPTS);
		return "finance/disbursement-detail";
	}

	/** UC602: retry by hand. Only the note can be typed; amount and wallet cannot change. */
	@PostMapping("/{id}/retry")
	public String retry(@PathVariable String id, @RequestParam(defaultValue = "") String note,
			@SessionAttribute("user") User officer, RedirectAttributes ra) {
		DisbursementService.RetryResult r = service.retry(id, officer.getName(), note);
		ra.addFlashAttribute(r.ok() ? "success" : "error", r.message());
		return "redirect:/finance/disbursements/" + id;
	}
}
