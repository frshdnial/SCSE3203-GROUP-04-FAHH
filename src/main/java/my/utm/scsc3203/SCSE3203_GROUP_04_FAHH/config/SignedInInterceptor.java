package my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.config;

import org.springframework.web.servlet.HandlerInterceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/** Pages any role may open (e.g. /settings) still need someone signed in. */
public class SignedInInterceptor implements HandlerInterceptor {
	@Override
	public boolean preHandle(HttpServletRequest req, HttpServletResponse res, Object handler) throws Exception {
		HttpSession s = req.getSession(false);
		if (s == null || s.getAttribute("user") == null) {
			res.sendRedirect(req.getContextPath() + "/login");
			return false;
		}
		return true;
	}
}
