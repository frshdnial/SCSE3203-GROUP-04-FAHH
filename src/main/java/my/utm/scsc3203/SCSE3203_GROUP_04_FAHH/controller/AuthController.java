package my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.servlet.http.HttpSession;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.model.User;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.service.DataStore;

@Controller
public class AuthController {

	private final DataStore store;

	public AuthController(DataStore store) { this.store = store; }

	public static String homeFor(User u) {
		return u.isCustomer() ? "/customer/dashboard" : "/officer/payouts";
	}

	@GetMapping("/")
	public String root(HttpSession session) {
		User u = (User) session.getAttribute("user");
		return "redirect:" + (u == null ? "/login" : homeFor(u));
	}

	@GetMapping("/login")
	public String loginPage(HttpSession session, Model model) {
		User u = (User) session.getAttribute("user");
		if (u != null) return "redirect:" + homeFor(u);
		model.addAttribute("demoUsers", store.getUsers());
		return "login";
	}

	@PostMapping("/login")
	public String login(@RequestParam String email, @RequestParam String password,
			@RequestParam(defaultValue = "CUSTOMER") String role, HttpSession session, RedirectAttributes ra) {
		User u = store.authenticate(email.trim(), password).orElse(null);
		if (u == null) {
			ra.addFlashAttribute("error", "Email or password is incorrect.");
			ra.addFlashAttribute("email", email);
			return "redirect:/login";
		}
		if (!u.getRole().name().equals(role)) {
			ra.addFlashAttribute("error", "This is " + (u.isCustomer() ? "a customer" : "an officer")
					+ " account. Switch to the " + (u.isCustomer() ? "Customer" : "Claims officer") + " tab.");
			ra.addFlashAttribute("email", email);
			return "redirect:/login";
		}
		session.setAttribute("user", u);
		return "redirect:" + homeFor(u);
	}

	@GetMapping("/logout")
	public String logout(HttpSession session) {
		session.invalidate();
		return "redirect:/login";
	}
}
