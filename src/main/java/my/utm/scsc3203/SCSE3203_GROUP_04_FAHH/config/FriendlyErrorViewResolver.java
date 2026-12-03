package my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.config;

import java.util.HashMap;
import java.util.Map;

import org.springframework.boot.webmvc.autoconfigure.error.ErrorViewResolver;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.ModelAndView;

import jakarta.servlet.http.HttpServletRequest;

/**
 * Shows templates/error.html for every error. Which words to show is decided here, so the
 * template has no if/else: "Page not found" for 404, "Something went wrong" for anything else.
 */
@Component
public class FriendlyErrorViewResolver implements ErrorViewResolver {

	@Override
	public ModelAndView resolveErrorView(HttpServletRequest request, HttpStatus status, Map<String, Object> model) {
		boolean notFound = status == HttpStatus.NOT_FOUND;
		Map<String, Object> m = new HashMap<>(model);
		m.put("errorCode", "Error " + status.value());
		m.put("errorTitle", notFound ? "Page not found" : "Something went wrong");
		m.put("errorText", notFound
				? "The page you asked for does not exist, or the link is out of date."
				: "Sorry, we could not finish that. Please sign in and try again. Your wallet has not changed.");
		m.put("errorIcon", notFound ? "search" : "alert");
		return new ModelAndView("error", m, status);
	}
}
