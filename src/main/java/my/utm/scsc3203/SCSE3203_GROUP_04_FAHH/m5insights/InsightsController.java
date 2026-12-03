package my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.m5insights;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttribute;

import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.model.User;

/** M5: the customer's wallet insights. Customers only (AuthInterceptor guards /customer/**). */
@Controller
public class InsightsController {

	private final InsightsService insights;

	public InsightsController(InsightsService insights) { this.insights = insights; }

	@GetMapping("/customer/insights")
	public String insights(@RequestParam(defaultValue = "") String type, @RequestParam(defaultValue = "") String from,
			@RequestParam(defaultValue = "") String to, @SessionAttribute("user") User user, Model model) {
		model.addAttribute("i", insights.insights(user, type, from, to));
		return "m5-insights/insights";
	}
}
