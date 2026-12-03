package my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.model;

/** Fields posted by the register page. Field names match the input names in register.html. */
public class RegistrationForm {

	private String fullName = "";
	private String nric = "";
	private String dob = "";
	private String mobile = "";
	private String email = "";
	private String address = "";
	private String pin = "";
	private String pin2 = "";
	private boolean terms;

	public String getFullName() { return fullName; }
	public void setFullName(String fullName) { this.fullName = trim(fullName); }
	public String getNric() { return nric; }
	public void setNric(String nric) { this.nric = trim(nric); }
	public String getDob() { return dob; }
	public void setDob(String dob) { this.dob = trim(dob); }
	public String getMobile() { return mobile; }
	public void setMobile(String mobile) { this.mobile = trim(mobile); }
	public String getEmail() { return email; }
	public void setEmail(String email) { this.email = trim(email); }
	public String getAddress() { return address; }
	public void setAddress(String address) { this.address = trim(address); }
	public String getPin() { return pin; }
	public void setPin(String pin) { this.pin = trim(pin); }
	public String getPin2() { return pin2; }
	public void setPin2(String pin2) { this.pin2 = trim(pin2); }
	public boolean isTerms() { return terms; }
	public void setTerms(boolean terms) { this.terms = terms; }

	/** PINs are never sent back to the browser. */
	public void clearPins() { pin = ""; pin2 = ""; }

	private static String trim(String s) { return s == null ? "" : s.trim(); }
}
