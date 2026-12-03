package my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.controller;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.service.AdminWalletService;

/** M1 admin: wallet directory and wallet detail. Admins only (AuthInterceptor guards /admin/**). */
@Controller
public class AdminWalletController {

	private final AdminWalletService admin;

	public AdminWalletController(AdminWalletService admin) { this.admin = admin; }

	@GetMapping("/admin/wallets")
	public String directory(@RequestParam(defaultValue = "") String q,
			@RequestParam(defaultValue = "all") String status,
			@RequestParam(defaultValue = "1") int page, Model model) {
		model.addAttribute("d", admin.directory(q, status, page));
		return "m1-wallet/admin-wallets";
	}

	@GetMapping("/admin/wallets/{id}")
	public String detail(@PathVariable String id, Model model) {
		model.addAttribute("r", admin.detail(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND)));
		model.addAttribute("todayText", admin.todayText());
		return "m1-wallet/admin-wallet";
	}
}
