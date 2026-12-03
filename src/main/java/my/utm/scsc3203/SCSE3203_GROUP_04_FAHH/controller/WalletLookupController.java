package my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.service.WalletLookupService;

/** M1 for claims officers: view-only wallet lookup. Officers only (AuthInterceptor guards /officer/**). */
@Controller
public class WalletLookupController {

	private final WalletLookupService lookup;

	public WalletLookupController(WalletLookupService lookup) { this.lookup = lookup; }

	@GetMapping("/officer/wallet-lookup")
	public String lookup(@RequestParam(defaultValue = "") String q, Model model) {
		model.addAttribute("l", lookup.lookup(q));
		return "m1-wallet/officer-wallet-lookup";
	}
}
