package my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.model;

public class User {
	public enum Role { CUSTOMER, OFFICER }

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
	public String getFirstName() { return name.split(" ")[0]; }
	public String getInitials() {
		String[] p = name.split(" ");
		return ("" + p[0].charAt(0) + p[p.length - 1].charAt(0)).toUpperCase();
	}
}
