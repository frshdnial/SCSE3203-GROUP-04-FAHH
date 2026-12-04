package my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.SessionAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.model.CustomerLimitSetting;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.model.WalletTierLimit;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.service.DataStore;

import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.model.User;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.service.WalletService;

/** M1: My Wallet overview, plus the old Profile link. Customers only (AuthInterceptor guards /customer/**). */
@Controller
public class WalletController {

	private final WalletService wallets;
	private final DataStore store;

	public WalletController(WalletService wallets, DataStore store) {
		this.wallets = wallets;
		this.store = store;
	}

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

	@GetMapping("/customer/wallet/limits")
	public String limits(@SessionAttribute("user") User user, Model model) {
		CustomerLimitSetting setting = store.getCustomerLimit(user.getEmail());
		WalletTierLimit tierLimit = store.findTierLimit(setting.getTierCode());

		model.addAttribute("currentUser", user);
		model.addAttribute("setting", setting);
		model.addAttribute("tierLimit", tierLimit);
		return "customer/wallet-limits";
	}
	@PostMapping("/customer/wallet/limits")
	public String updateLimit(@SessionAttribute("user") User user,
							  @RequestParam double newLimit,
							  RedirectAttributes ra) {
		try {
			String msg = store.requestCustomerDailyLimit(user.getEmail(), newLimit);
			ra.addFlashAttribute("success", msg);
		} catch (IllegalArgumentException ex) {
			ra.addFlashAttribute("error", ex.getMessage());
		}
		return "redirect:/customer/wallet/limits";
	}

	@PostMapping("/customer/wallet/limits/cancel")
	public String cancelPendingLimit(@SessionAttribute("user") User user, RedirectAttributes ra) {
		store.cancelPendingCustomerLimit(user.getEmail());
		ra.addFlashAttribute("success", "Pending daily limit increase has been cancelled.");
		return "redirect:/customer/wallet/limits";
	}
}
