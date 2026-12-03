package my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/** M1: how to reset a forgotten PIN. Public page, no sign-in needed. */
@Controller
public class ForgotPinController {

	@GetMapping("/login/forgot")
	public String forgot() {
		return "m1-wallet/login-forgot";
	}
}
