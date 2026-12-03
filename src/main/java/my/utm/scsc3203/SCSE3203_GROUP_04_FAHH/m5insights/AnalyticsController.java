package my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.m5insights;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/** M5: wallet analytics for admins (AuthInterceptor guards /admin/**). Read only. */
@Controller
public class AnalyticsController {

	private final AnalyticsService analytics;

	public AnalyticsController(AnalyticsService analytics) { this.analytics = analytics; }

	@GetMapping("/admin/analytics")
	public String analytics(@RequestParam(defaultValue = "") String range, @RequestParam(defaultValue = "") String type,
			@RequestParam(defaultValue = "") String from, @RequestParam(defaultValue = "") String to, Model model) {
		model.addAttribute("a", analytics.analytics(range, type, from, to));
		return "m5-insights/admin-analytics";
	}
}
