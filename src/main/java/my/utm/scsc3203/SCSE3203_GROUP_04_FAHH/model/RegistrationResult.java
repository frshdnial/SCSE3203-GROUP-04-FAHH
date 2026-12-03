package my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.model;

import java.util.Map;

import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.domain.Wallet;

/** What the register page shows: the form (with any errors), or the wallet that would be created. */
public class RegistrationResult {

	private final RegistrationForm form;
	private final Map<String, String> errors;
	private final Wallet wallet;

	public RegistrationResult(RegistrationForm form, Map<String, String> errors, Wallet wallet) {
		this.form = form; this.errors = errors; this.wallet = wallet;
	}

	public RegistrationForm getForm() { return form; }
	/** Field name -> message, e.g. "nric" -> "Please enter a valid 12-digit NRIC number." */
	public Map<String, String> getErrors() { return errors; }
	public Wallet getWallet() { return wallet; }
	public boolean isCreated() { return wallet != null; }
	public boolean hasErrors() { return !errors.isEmpty(); }
	public int getErrorCount() { return errors.size(); }

	/** CSS class for a field wrapper: "f" or "f bad". */
	public String fieldClass(String field) { return errors.containsKey(field) ? "f bad" : "f"; }
	public String error(String field) { return errors.getOrDefault(field, ""); }
}
