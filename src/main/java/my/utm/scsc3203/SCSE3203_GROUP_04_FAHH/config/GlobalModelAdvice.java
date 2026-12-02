package my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.config;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import jakarta.servlet.http.HttpSession;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.model.User;

/** Makes the logged-in user available to every template as ${currentUser}. */
@ControllerAdvice
public class GlobalModelAdvice {
	@ModelAttribute("currentUser")
	public User currentUser(HttpSession session) {
		return (User) session.getAttribute("user");
	}
}
