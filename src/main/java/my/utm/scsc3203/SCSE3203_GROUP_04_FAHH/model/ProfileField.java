package my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.model;

import java.util.Arrays;
import java.util.Optional;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.service.RegistrationService;

/** One editable detail on Settings > Profile. The slug is the last part of /settings/profile/{slug}. */
public enum ProfileField {

	PERSONAL("personal", "Personal details", "user", "Full name", "text", "name", "text",
			RegistrationService.NAME_PATTERN,
			"Enter your full name exactly as on your MyKad (letters only, e.g. Nur Aisyah binti Rahman).",
			"Use the name exactly as it appears on your MyKad.", false),
	CONTACT("contact", "Contact number", "phone", "Mobile number", "tel", "tel", "tel",
			RegistrationService.MOBILE_PATTERN,
			"Enter a Malaysian mobile number, e.g. 012-345 6789.",
			"Payout alerts and PIN reset codes are sent to this number.", false),
	ADDRESS("address", "Address", "map-pin", "Home address", "text", "street-address", "text",
			"^[\\s\\S]{10,200}$",
			"Enter your full address, between 10 and 200 characters.",
			"Letters about your policies and wallet are posted here.", true),
	EMAIL("email", "Email", "mail", "Email address", "email", "email", "email",
			RegistrationService.EMAIL_PATTERN,
			"Enter an email address like name@example.com.",
			"Receipts and statements are sent to this address.", false);

	private final String slug, title, icon, label, inputType, autocomplete, inputMode, pattern, invalid, hint;
	private final boolean customerOnly;

	ProfileField(String slug, String title, String icon, String label, String inputType, String autocomplete,
			String inputMode, String pattern, String invalid, String hint, boolean customerOnly) {
		this.slug = slug; this.title = title; this.icon = icon; this.label = label; this.inputType = inputType;
		this.autocomplete = autocomplete; this.inputMode = inputMode; this.pattern = pattern;
		this.invalid = invalid; this.hint = hint; this.customerOnly = customerOnly;
	}

	public String getSlug() { return slug; }
	public String getTitle() { return title; }
	public String getIcon() { return icon; }
	public String getLabel() { return label; }
	public String getInputType() { return inputType; }
	public String getAutocomplete() { return autocomplete; }
	public String getInputMode() { return inputMode; }
	public String getPattern() { return pattern; }
	public String getInvalid() { return invalid; }
	public String getHint() { return hint; }
	public String getHref() { return "/settings/profile/" + slug; }
	/** Address is only kept for customers (it belongs to the wallet). */
	public boolean isCustomerOnly() { return customerOnly; }
	/** Address gets a textarea, the others a one-line input. */
	public boolean isMultiline() { return this == ADDRESS; }

	/** "Contact number updated. This demo does not save it." */
	public String getSavedToast() { return title + " updated. This demo does not save it."; }

	public boolean accepts(String value) { return value != null && value.trim().matches(pattern); }

	public static Optional<ProfileField> fromSlug(String slug) {
		return Arrays.stream(values()).filter(f -> f.slug.equals(slug)).findFirst();
	}
}
