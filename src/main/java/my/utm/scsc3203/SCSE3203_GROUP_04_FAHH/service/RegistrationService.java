package my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.service;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

import org.springframework.stereotype.Service;

import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.domain.StatusEvent;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.domain.Wallet;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.domain.WalletStatus;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.domain.DemoClock;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.domain.Nric;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.model.RegistrationForm;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.model.RegistrationResult;

/**
 * M1 wallet registration. The browser checks the same rules first (m1m5.js); these server checks are the real
 * guard. Nothing is saved: a valid form returns a preview wallet with the next free ID.
 */
@Service
public class RegistrationService {

	public static final int MIN_AGE = 18;

	/** Same patterns as the data-pattern attributes in register.html. */
	public static final String NAME_PATTERN = "^[A-Za-z][A-Za-z@'./ -]{2,79}$";
	public static final String NRIC_PATTERN = "^\\d{6}-?\\d{2}-?\\d{4}$";
	public static final String MOBILE_PATTERN = "^(\\+?60|0)1\\d[- ]?\\d{3,4}[- ]?\\d{4}$";
	public static final String EMAIL_PATTERN = "^[^\\s@]+@[^\\s@]+\\.[^\\s@]{2,}$";
	public static final String PIN_PATTERN = "^\\d{6}$";

	private final MockDataService data;

	public RegistrationService(MockDataService data) { this.data = data; }

	public RegistrationResult blank() {
		return new RegistrationResult(new RegistrationForm(), Map.of(), null);
	}

	/** Anyone born after this date is under 18 on the demo "today". */
	public LocalDate latestBirthDate() { return DemoClock.today().minusYears(MIN_AGE); }

	public String latestBirthDateIso() { return latestBirthDate().toString(); }

	/** Patterns for the browser checks (data-pattern), so browser and server use the same rules. */
	public Map<String, String> patterns() {
		return Map.of("name", NAME_PATTERN, "nric", NRIC_PATTERN, "mobile", MOBILE_PATTERN,
				"email", EMAIL_PATTERN, "pin", PIN_PATTERN);
	}

	public RegistrationResult register(RegistrationForm form) {
		Map<String, String> errors = validate(form);
		form.clearPins();
		if (!errors.isEmpty()) return new RegistrationResult(form, errors, null);
		return new RegistrationResult(form, errors, preview(form));
	}

	private Map<String, String> validate(RegistrationForm f) {
		Map<String, String> e = new LinkedHashMap<>();

		if (!f.getFullName().matches(NAME_PATTERN))
			e.put("fullName", "Please enter your full name as it appears on your MyKad, e.g. Nur Aisyah binti Rahman.");

		String nric = Nric.normalize(f.getNric());
		Optional<LocalDate> nricDob = Nric.birthDate(nric);
		if (!f.getNric().matches(NRIC_PATTERN) || nricDob.isEmpty())
			e.put("nric", "Please enter a valid 12-digit NRIC number, e.g. 010203-01-7765.");
		else if (data.allWallets().stream().anyMatch(w -> w.getNric().equals(nric)))
			e.put("nric", "An eWallet is already registered under this NRIC. Please sign in or reset your PIN.");

		LocalDate dob = parseDate(f.getDob());
		if (dob == null)
			e.put("dob", "Please enter your date of birth.");
		else if (dob.isAfter(latestBirthDate()))
			e.put("dob", "Applicants must be at least " + MIN_AGE + " years of age.");
		else if (nricDob.isPresent() && !nricDob.get().equals(dob))
			e.put("dob", "The date of birth does not match the first 6 digits of your NRIC number.");

		if (!f.getMobile().matches(MOBILE_PATTERN))
			e.put("mobile", "Please enter a valid Malaysian mobile number, e.g. 012-345 6789.");

		if (!f.getEmail().matches(EMAIL_PATTERN))
			e.put("email", "Please enter a valid email address, e.g. name@example.com.");

		if (f.getAddress().length() < 10)
			e.put("address", "Please enter your full residential address, including postcode and state.");

		if (!f.getPin().matches(PIN_PATTERN))
			e.put("pin", "Your PIN must consist of exactly 6 digits.");
		else if (!f.getPin().equals(f.getPin2()))
			e.put("pin2", "The PINs entered do not match.");

		if (!f.isTerms())
			e.put("terms", "You must accept the Terms and Conditions to proceed.");

		return e;
	}

	/** The wallet that would be created. It is not added to the sample data. */
	private Wallet preview(RegistrationForm f) {
		LocalDate today = DemoClock.today();
		Wallet w = new Wallet(data.nextWalletId(), f.getFullName(), Nric.normalize(f.getNric()), f.getMobile(),
				f.getEmail(), f.getAddress(), today, WalletStatus.ACTIVE);
		w.addEvent(new StatusEvent(today, "Wallet opened", "Opened online with MyKad and selfie check (eKYC).",
				"Customer (self-service)", "t-ok"));
		return w;
	}

	private static LocalDate parseDate(String iso) {
		try {
			return iso == null || iso.isBlank() ? null : LocalDate.parse(iso);
		} catch (DateTimeParseException ex) {
			return null;
		}
	}
}
