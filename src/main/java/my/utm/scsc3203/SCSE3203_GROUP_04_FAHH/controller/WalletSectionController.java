package my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.controller;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.SessionAttribute;
import org.springframework.web.server.ResponseStatusException;

import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.model.User;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.service.WalletService;

/**
 * "Coming soon" placeholders for the teammates' My Wallet pages:
 * /customer/wallet/withdraw, /reinvest, /donate (M3, apis) and /customer/wallet/limits (M4, han).
 * Any other section gives 404.
 *
 * Teammates: you do not need to delete this class. When you add your own
 * {@code @GetMapping("/customer/wallet/withdraw")}, Spring picks the exact path over this
 * {@code {section}} pattern, so your page wins automatically. Reuse the tab row with
 * {@code <nav th:replace="~{fragments/m1m5 :: walletTabs('withdraw')}"></nav>}.
 */
@Controller
public class WalletSectionController {

	private final WalletService wallets;

	public WalletSectionController(WalletService wallets) { this.wallets = wallets; }

	@GetMapping("/customer/wallet/{section}")
	public String section(@PathVariable String section, @SessionAttribute("user") User user, Model model) {
		model.addAttribute("section", wallets.section(section)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND)));
		model.addAttribute("wallet", wallets.walletOf(user));
		return "m1-wallet/wallet-section";
	}
}
