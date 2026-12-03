package my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.model;

public class User {
	public enum Role {
		CUSTOMER("a customer", "Customer", "/customer/", "/customer/dashboard"),
		OFFICER("an officer", "Claims officer", "/officer/", "/officer/payouts"),
		ADMIN("an admin", "Admin", "/admin/", "/admin/wallets"),
		COMPLIANCE("a compliance officer", "Compliance officer", "/compliance/", "/compliance/dashboard"),
		FINANCE("a finance officer", "Finance officer", "/finance/", "/finance/disbursements");

		private final String article, tabLabel, area, home;

		Role(String article, String tabLabel, String area, String home) {
			this.article = article; this.tabLabel = tabLabel; this.area = area; this.home = home;
		}

		/** "a customer", "an officer", "an admin" - used in messages. */
		public String getArticle() { return article; }
		/** Label of the matching tab on the login page. */
		public String getTabLabel() { return tabLabel; }
		/** URL prefix this role may open, e.g. "/admin/". */
		public String getArea() { return area; }
		/** Landing page after login. */
		public String getHome() { return home; }
	}

	private final String email, password, name, title;
	private final Role role;
	private final double approvalLimit;

	public User(String email, String password, String name, String title, Role role, double approvalLimit) {
		this.email = email; this.password = password; this.name = name;
		this.title = title; this.role = role; this.approvalLimit = approvalLimit;
	}

	public String getEmail() { return email; }
	public String getPassword() { return password; }
	public String getName() { return name; }
	public String getTitle() { return title; }
	public Role getRole() { return role; }
	public double getApprovalLimit() { return approvalLimit; }
	public boolean isCustomer() { return role == Role.CUSTOMER; }
	public boolean isOfficer() { return role == Role.OFFICER; }
	public boolean isAdmin() { return role == Role.ADMIN; }
	public boolean isCompliance() { return role == Role.COMPLIANCE; }
	public boolean isFinance() { return role == Role.FINANCE; }
	public String getFirstName() { return name.split(" ")[0]; }
	public String getInitials() {
		String[] p = name.split(" ");
		return ("" + p[0].charAt(0) + p[p.length - 1].charAt(0)).toUpperCase();
	}
}
