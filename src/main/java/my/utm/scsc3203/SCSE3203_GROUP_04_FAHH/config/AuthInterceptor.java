package my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.config;

import org.springframework.web.servlet.HandlerInterceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.controller.AuthController;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.model.User;

/** Blocks /customer/**, /officer/** and /admin/** unless the matching role is logged in. */
public class AuthInterceptor implements HandlerInterceptor {
	@Override
	public boolean preHandle(HttpServletRequest req, HttpServletResponse res, Object handler) throws Exception {
		HttpSession s = req.getSession(false);
		User u = s == null ? null : (User) s.getAttribute("user");
		if (u == null) { res.sendRedirect("/login"); return false; }
		String path = req.getRequestURI().substring(req.getContextPath().length());
		boolean wrongArea = !path.startsWith(u.getRole().getArea());
		if (wrongArea) { res.sendRedirect(AuthController.homeFor(u)); return false; }
		return true;
	}
}
