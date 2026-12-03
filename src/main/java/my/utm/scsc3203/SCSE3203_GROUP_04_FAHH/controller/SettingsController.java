package my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.controller;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttribute;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.model.User;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.model.PinChange;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.model.ProfileEdit;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.model.WalletClosure;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.service.SettingsService;

/**
 * M1: Settings, opened from the avatar in the top bar. Every role can use it
 * (SignedInInterceptor only checks that someone is signed in). Wallet account pages are customers only.
 */
@Controller
public class SettingsController {

	private final SettingsService settings;

	public SettingsController(SettingsService settings) { this.settings = settings; }

	@GetMapping("/settings")
	public String home(@SessionAttribute("user") User user, Model model) {
		model.addAttribute("me", user);
		return "m1-wallet/settings";
	}

	@GetMapping("/settings/profile")
	public String profile(@SessionAttribute("user") User user, Model model) {
		model.addAttribute("p", settings.profile(user));
		return "m1-wallet/settings-profile";
	}

	@GetMapping("/settings/profile/{slug}")
	public String edit(@SessionAttribute("user") User user, @PathVariable String slug, Model model) {
		model.addAttribute("e", settings.edit(user, slug).orElseThrow(SettingsController::notFound));
		return "m1-wallet/settings-profile-edit";
	}

	@PostMapping("/settings/profile/{slug}")
	public String save(@SessionAttribute("user") User user, @PathVariable String slug,
			@RequestParam(defaultValue = "") String value, Model model, RedirectAttributes flash) {
		ProfileEdit e = settings.submit(user, slug, value).orElseThrow(SettingsController::notFound);
		if (e.isSaved()) {
			flash.addFlashAttribute("toast", e.getField().getSavedToast());
			return "redirect:/settings/profile";
		}
		model.addAttribute("e", e);
		return "m1-wallet/settings-profile-edit";
	}

	@GetMapping("/settings/security")
	public String security(Model model) {
		model.addAttribute("pc", settings.blankPin());
		model.addAttribute("pinPattern", settings.getPinPattern());
		return "m1-wallet/settings-security";
	}

	@PostMapping("/settings/security")
	public String changePin(@RequestParam(defaultValue = "") String current, @RequestParam(defaultValue = "") String pin,
			@RequestParam(defaultValue = "") String pin2, Model model, RedirectAttributes flash) {
		PinChange pc = settings.changePin(current, pin, pin2);
		if (pc.isSaved()) {
			flash.addFlashAttribute("toast", PinChange.SAVED_TOAST);
			return "redirect:/settings";
		}
		model.addAttribute("pc", pc);
		model.addAttribute("pinPattern", settings.getPinPattern());
		return "m1-wallet/settings-security";
	}

	@GetMapping("/settings/account")
	public String account(@SessionAttribute("user") User user, Model model) {
		model.addAttribute("w", settings.account(user).orElseThrow(SettingsController::notFound));
		return "m1-wallet/settings-account";
	}

	@GetMapping("/settings/account/close")
	public String close(@SessionAttribute("user") User user, @RequestParam(required = false) String balance,
			Model model) {
		model.addAttribute("c", settings.closure(user, balance).orElseThrow(SettingsController::notFound));
		return "m1-wallet/settings-close";
	}

	@PostMapping("/settings/account/close")
	public String requestClose(@SessionAttribute("user") User user, @RequestParam(required = false) String balance,
			RedirectAttributes flash) {
		WalletClosure c = settings.closure(user, balance).orElseThrow(SettingsController::notFound);
		if (!c.isAllowed()) {
			flash.addFlashAttribute("toast", c.getBlockedTitle());
			return "redirect:/settings/account/close";
		}
		flash.addFlashAttribute("closureRequested", true);
		return "redirect:/customer/wallet";
	}

	private static ResponseStatusException notFound() { return new ResponseStatusException(HttpStatus.NOT_FOUND); }
}
