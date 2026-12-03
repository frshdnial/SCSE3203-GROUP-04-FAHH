package my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/** REPLACES the earlier PageController. "/" now lives in AuthController. */
@Controller
public class PageController {

	@GetMapping("/customer/dashboard")
	public String customerDashboard(Model model) {
		model.addAttribute("active", "dashboard");
		return "customer-dashboard";
	}
}
