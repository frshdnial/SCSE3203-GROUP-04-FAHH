package my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.SessionAttribute;

import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.model.User;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.service.WalletService;

/** M1: My Wallet overview, plus the old Profile link. Customers only (AuthInterceptor guards /customer/**). */
@Controller
public class WalletController {

	private final WalletService wallets;

	public WalletController(WalletService wallets) { this.wallets = wallets; }

	@GetMapping("/customer/wallet")
	public String overview(@SessionAttribute("user") User user, Model model) {
		model.addAttribute("o", wallets.overview(user));
		return "m1-wallet/wallet";
	}

	/** Profile moved under Settings (avatar, top right). */
	@GetMapping("/customer/profile")
	public String profile() {
		return "redirect:/settings/profile";
	}
}
