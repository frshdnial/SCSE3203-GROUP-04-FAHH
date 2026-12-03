package my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.model;

/** The edit form for one profile detail: the value in the box, and an error after a bad submit. */
public class ProfileEdit {

	private final ProfileField field;
	private final ProfileDetails details;
	private final String value;
	private final String error;

	public ProfileEdit(ProfileField field, ProfileDetails details, String value, String error) {
		this.field = field; this.details = details; this.value = value; this.error = error;
	}

	public ProfileField getField() { return field; }
	public String getValue() { return value; }
	public String getError() { return error; }
	public boolean isSaved() { return error.isEmpty(); }

	public String getFieldClass() { return error.isEmpty() ? "f" : "f bad"; }

	/** "Edit contact number" */
	public String getHeading() { return "Edit " + field.getTitle().toLowerCase(); }

	/** "Now on record: 012-345 6789" */
	public String getCurrentText() { return "Now on record: " + details.summary(field); }

	/** Customers cannot change their NRIC or date of birth online. */
	public boolean isShowIdentity() { return field == ProfileField.PERSONAL && details.isCustomer(); }

	public String getMaskedNric() { return details.isCustomer() ? details.getWallet().getMaskedNric() : ""; }

	public String getDateOfBirthText() { return details.isCustomer() ? details.getWallet().getDateOfBirthText() : ""; }
}
