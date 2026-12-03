package my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.model.RegistrationForm;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.service.RegistrationService;

/** M1: open a new wallet. Public page, no sign-in needed. Nothing is saved. */
@Controller
public class RegisterController {

	private final RegistrationService registration;

	public RegisterController(RegistrationService registration) { this.registration = registration; }

	@GetMapping("/register")
	public String form(Model model) {
		model.addAttribute("result", registration.blank());
		addRules(model);
		return "m1-wallet/register";
	}

	@PostMapping("/register")
	public String submit(@ModelAttribute RegistrationForm form, Model model) {
		model.addAttribute("result", registration.register(form));
		addRules(model);
		return "m1-wallet/register";
	}

	private void addRules(Model model) {
		model.addAttribute("maxDob", registration.latestBirthDateIso());
		model.addAttribute("patterns", registration.patterns());
	}
}
