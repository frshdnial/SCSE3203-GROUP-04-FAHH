package my.utm.scsc3203.SCSE3203_GROUP_04_FAHH;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;

/** Every M1 (Wallet) and M5 (Insights) page opens for the right role, and the error cases answer correctly. */
@SpringBootTest
@AutoConfigureMockMvc
class M1M5PageTests {

	@Autowired
	private MockMvc mvc;

	/** Logs in through the real login form and returns the signed-in session. */
	private MockHttpSession login(String email, String password, String role) throws Exception {
		MockHttpSession session = new MockHttpSession();
		mvc.perform(post("/login").session(session).param("email", email).param("password", password).param("role", role))
				.andExpect(status().is3xxRedirection());
		return session;
	}

	private MockHttpSession customer() throws Exception { return login("aisyah@etiqa.demo", "customer123", "CUSTOMER"); }
	private MockHttpSession daniel() throws Exception { return login("daniel@etiqa.demo", "customer123", "CUSTOMER"); }
	private MockHttpSession officer() throws Exception { return login("nurul@etiqa.demo", "officer123", "OFFICER"); }
	private MockHttpSession admin() throws Exception { return login("meiling@etiqa.demo", "admin123", "ADMIN"); }

	// ---------------------------------------------------------------- pages that return 200

	@ParameterizedTest
	@ValueSource(strings = { "/register", "/login/forgot" })
	void publicPagesOpen(String url) throws Exception {
		mvc.perform(get(url)).andExpect(status().isOk());
	}

	@ParameterizedTest
	@ValueSource(strings = { "/customer/wallet", "/customer/wallet/withdraw", "/customer/wallet/reinvest",
			"/customer/wallet/donate", "/customer/wallet/limits", "/customer/insights",
			"/customer/insights?type=withdrawal&from=2026-10-01&to=2026-11-30",
			"/customer/insights?from=2026-11-30&to=2026-10-01", "/customer/insights?type=donation&from=2026-12-01",
			"/settings", "/settings/profile", "/settings/profile/personal", "/settings/profile/contact",
			"/settings/profile/address", "/settings/profile/email", "/settings/security", "/settings/account",
			"/settings/account/close", "/settings/account/close?balance=0" })
	void customerPagesOpen(String url) throws Exception {
		mvc.perform(get(url).session(customer())).andExpect(status().isOk());
	}

	@ParameterizedTest
	@ValueSource(strings = { "/officer/wallet-lookup", "/officer/wallet-lookup?q=ab", "/officer/wallet-lookup?q=bin",
			"/officer/wallet-lookup?q=zzz", "/settings", "/settings/profile", "/settings/profile/contact",
			"/settings/security" })
	void officerPagesOpen(String url) throws Exception {
		mvc.perform(get(url).session(officer())).andExpect(status().isOk());
	}

	@ParameterizedTest
	@ValueSource(strings = { "/admin/wallets", "/admin/wallets?q=bin&status=active&page=2", "/admin/wallets/W001",
			"/admin/wallets/W013", "/admin/analytics", "/admin/analytics?range=this-month",
			"/admin/analytics?range=3-months&type=medical",
			"/admin/analytics?range=custom&from=2025-05&to=2026-11",
			"/admin/analytics?range=bogus", "/admin/analytics?type=death&range=this-month", "/settings",
			"/settings/profile" })
	void adminPagesOpen(String url) throws Exception {
		mvc.perform(get(url).session(admin())).andExpect(status().isOk());
	}

	// ---------------------------------------------------------------- errors and redirects

	@Test
	void unknownWalletSectionIs404() throws Exception {
		mvc.perform(get("/customer/wallet/abc").session(customer())).andExpect(status().isNotFound());
	}

	@Test
	void unknownWalletForAdminIs404() throws Exception {
		mvc.perform(get("/admin/wallets/W999").session(admin())).andExpect(status().isNotFound());
	}

	@Test
	void settingsNeedSignIn() throws Exception {
		mvc.perform(get("/settings")).andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/login"));
	}

	@Test
	void customerOnlySettingsAre404ForStaff() throws Exception {
		mvc.perform(get("/settings/profile/address").session(officer())).andExpect(status().isNotFound());
		mvc.perform(get("/settings/account").session(admin())).andExpect(status().isNotFound());
		mvc.perform(get("/settings/profile/nope").session(customer())).andExpect(status().isNotFound());
	}

	@Test
	void eachRoleStaysInItsOwnArea() throws Exception {
		mvc.perform(get("/admin/analytics").session(customer())).andExpect(status().is3xxRedirection());
		mvc.perform(get("/customer/insights").session(officer())).andExpect(status().is3xxRedirection());
		mvc.perform(get("/officer/wallet-lookup").session(admin())).andExpect(status().is3xxRedirection());
	}

	@Test
	void closingNeedsAnEmptyWallet() throws Exception {
		MockHttpSession s = customer();
		mvc.perform(post("/settings/account/close").session(s))
				.andExpect(redirectedUrl("/settings/account/close"));
		mvc.perform(post("/settings/account/close").session(s).param("balance", "0").param("confirm", "true"))
				.andExpect(redirectedUrl("/customer/wallet"));
	}

	@Test
	void walletLookupNeverShowsFullWalletIds() throws Exception {
		mvc.perform(get("/officer/wallet-lookup?q=bin").session(officer()))
				.andExpect(content().string(containsString("W**1")))
				.andExpect(content().string(containsString("CANNOT receive a payout")));
	}

	@Test
	void eachCustomerSeesOnlyTheirOwnWallet() throws Exception {
		mvc.perform(get("/customer/wallet").session(customer()))
				.andExpect(content().string(containsString("Wallet W001")))
				.andExpect(content().string(not(containsString("W017"))));
		MockHttpSession d = daniel();
		mvc.perform(get("/customer/wallet").session(d))
				.andExpect(content().string(containsString("Wallet W017")))
				.andExpect(content().string(not(containsString("Nur Aisyah"))));
		mvc.perform(get("/customer/insights").session(d))
				.andExpect(content().string(containsString("W017")));
		mvc.perform(get("/settings/profile").session(d))
				.andExpect(content().string(containsString("Daniel Lim Wei Ming")));
		mvc.perform(get("/customer/wallet/withdraw").session(d)).andExpect(status().isOk());
	}

	@Test
	void walletLookupFindsDemoCustomersByNameOrEmail() throws Exception {
		mvc.perform(get("/officer/wallet-lookup?q=Aisyah Rahman").session(officer()))
				.andExpect(content().string(containsString("Nur Aisyah binti Rahman")));
		mvc.perform(get("/officer/wallet-lookup?q=aisyah@etiqa.demo").session(officer()))
				.andExpect(content().string(containsString("W**1")));
		mvc.perform(get("/officer/wallet-lookup?q=daniel@etiqa.demo").session(officer()))
				.andExpect(content().string(containsString("Daniel Lim Wei Ming")))
				.andExpect(content().string(containsString("CAN receive a payout")));
		mvc.perform(get("/officer/wallet-lookup?q=zzzz").session(officer()))
				.andExpect(content().string(containsString("This customer has no Etiqa+ eWallet.")));
	}

	@Test
	void errorPageIsFriendly() throws Exception {
		mvc.perform(get("/error").accept(MediaType.TEXT_HTML).requestAttr("jakarta.servlet.error.status_code", 404))
				.andExpect(status().isNotFound())
				.andExpect(content().string(containsString("Page not found")))
				.andExpect(content().string(containsString("Go to sign in")));
		mvc.perform(get("/error").accept(MediaType.TEXT_HTML).requestAttr("jakarta.servlet.error.status_code", 500))
				.andExpect(content().string(containsString("Something went wrong")));
	}
}
