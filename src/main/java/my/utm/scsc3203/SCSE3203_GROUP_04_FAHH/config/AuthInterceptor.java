package my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.config;

import org.springframework.web.servlet.HandlerInterceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.controller.AuthController;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.model.User;

/** Blocks /customer/** and /officer/** unless the right role is logged in. */
public class AuthInterceptor implements HandlerInterceptor {
	@Override
	public boolean preHandle(HttpServletRequest req, HttpServletResponse res, Object handler) throws Exception {
		HttpSession s = req.getSession(false);
		User u = s == null ? null : (User) s.getAttribute("user");
		if (u == null) { res.sendRedirect("/login"); return false; }
		String path = req.getRequestURI();
		boolean wrongArea = (path.startsWith("/officer") && u.isCustomer()) || (path.startsWith("/customer") && !u.isCustomer());
		if (wrongArea) { res.sendRedirect(AuthController.homeFor(u)); return false; }
		return true;
	}
}
