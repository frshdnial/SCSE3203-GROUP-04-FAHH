package my.utm.scsc3203.SCSE3203_GROUP_04_FAHH;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class CustomerPortalTests {

	@Autowired
	private MockMvc mockMvc;

	private MockHttpSession loginAs(String email, String password, String role) throws Exception {
		MockHttpSession session = new MockHttpSession();
		mockMvc.perform(post("/login")
				.session(session)
				.param("email", email)
				.param("password", password)
				.param("role", role))
				.andExpect(status().is3xxRedirection());
		return session;
	}

	@Test
	void unauthenticatedCustomerDashboardRedirectsToLogin() throws Exception {
		mockMvc.perform(get("/customer/dashboard"))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/login"));
	}

	@Test
	void customerDashboardRendersEtiqaWalletAndSyncedNavigation() throws Exception {
		MockHttpSession session = loginAs("aisyah@etiqa.demo", "customer123", "CUSTOMER");

		mockMvc.perform(get("/customer/dashboard").session(session))
				.andExpect(status().isOk())
				.andExpect(content().string(containsString("Elite Coverage For You")))
				.andExpect(content().string(containsString("Etiqa eWallet")))
				.andExpect(content().string(containsString("RM 50.00")))
				.andExpect(content().string(containsString("Explore Our Services")))
				.andExpect(content().string(containsString("Withdraw")))
				.andExpect(content().string(containsString("1,000,000")));
	}

	@Test
	void customerSubPagesRenderSuccessfully() throws Exception {
		MockHttpSession session = loginAs("aisyah@etiqa.demo", "customer123", "CUSTOMER");

		mockMvc.perform(get("/customer/wallet").session(session))
				.andExpect(status().isOk())
				.andExpect(content().string(containsString("Available Balance")));

		mockMvc.perform(get("/customer/policies").session(session))
				.andExpect(status().isOk())
				.andExpect(content().string(containsString("Motor Comprehensive")));

		mockMvc.perform(get("/customer/insights").session(session))
				.andExpect(status().isOk())
				.andExpect(content().string(containsString("Protection Insights")));

		mockMvc.perform(get("/customer/profile").session(session))
				.andExpect(status().isOk())
				.andExpect(content().string(containsString("Aisyah Rahman")));

		mockMvc.perform(get("/customer/payouts").session(session))
				.andExpect(status().isOk())
				.andExpect(content().string(containsString("Request a payout")));
	}

	@Test
	void officerPayoutQueueStillRendersSuccessfully() throws Exception {
		MockHttpSession session = loginAs("nurul@etiqa.demo", "officer123", "OFFICER");

		mockMvc.perform(get("/officer/payouts").session(session))
				.andExpect(status().isOk())
				.andExpect(content().string(containsString("Payout queue")));
	}
}
