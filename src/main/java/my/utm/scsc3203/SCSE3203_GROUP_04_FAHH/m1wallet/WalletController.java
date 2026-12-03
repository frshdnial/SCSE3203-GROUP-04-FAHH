package my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.m1wallet;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/** M1: My Wallet overview, plus the old Profile link. Customers only (AuthInterceptor guards /customer/**). */
@Controller
public class WalletController {

	private final WalletService wallets;

	public WalletController(WalletService wallets) { this.wallets = wallets; }

	@GetMapping("/customer/wallet")
	public String overview(Model model) {
		model.addAttribute("o", wallets.overview());
		return "m1-wallet/wallet";
	}

	/** Profile moved under Settings (avatar, top right). */
	@GetMapping("/customer/profile")
	public String profile() {
		return "redirect:/settings/profile";
	}
}
