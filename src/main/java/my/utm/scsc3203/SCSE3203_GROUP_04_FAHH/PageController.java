package my.utm.scsc3203.SCSE3203_GROUP_04_FAHH;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PageController {

	// Prototype: static mock data lives in the template for now.
	@GetMapping({"/", "/customer/dashboard"})
	public String customerDashboard() {
		return "customer-dashboard";
	}
}