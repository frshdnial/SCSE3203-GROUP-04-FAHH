package my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.service;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import org.springframework.stereotype.Service;

import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.domain.Wallet;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.model.User;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.model.PinChange;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.model.ProfileDetails;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.model.ProfileEdit;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.model.ProfileField;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.model.WalletClosure;

/** M1: Settings for every role. Customers also manage their wallet account here. Nothing is saved. */
@Service
public class SettingsService {

	/** PINs that are too easy to guess. */
	private static final Set<String> WEAK_PINS = Set.of("123456", "654321", "000000", "111111", "222222",
			"333333", "444444", "555555", "666666", "777777", "888888", "999999", "121212");

	private final MockDataService data;

	public SettingsService(MockDataService data) { this.data = data; }

	public ProfileDetails profile(User user) {
		return new ProfileDetails(user, user.isCustomer() ? data.walletOf(user) : null);
	}

	/** The edit form for one detail. Empty for an unknown slug, or Address for staff (the page is a 404). */
	public Optional<ProfileEdit> edit(User user, String slug) {
		ProfileDetails details = profile(user);
		return ProfileField.fromSlug(slug).filter(details::shows)
				.map(f -> new ProfileEdit(f, details, details.value(f), ""));
	}

	/** Checks the new value. Empty for the same cases as edit(). */
	public Optional<ProfileEdit> submit(User user, String slug, String value) {
		ProfileDetails details = profile(user);
		String v = value == null ? "" : value.trim();
		return ProfileField.fromSlug(slug).filter(details::shows)
				.map(f -> new ProfileEdit(f, details, v, f.accepts(v) ? "" : f.getInvalid()));
	}

	public PinChange blankPin() { return new PinChange(Map.of()); }

	public PinChange changePin(String current, String pin, String pin2) {
		String pattern = RegistrationService.PIN_PATTERN;
		Map<String, String> errors = new LinkedHashMap<>();
		if (current == null || !current.matches(pattern)) errors.put("current", "Enter your current 6-digit PIN.");
		if (pin == null || !pin.matches(pattern)) errors.put("pin", "Your new PIN must be exactly 6 digits.");
		else if (pin.equals(current)) errors.put("pin", "Your new PIN must be different from your current PIN.");
		else if (WEAK_PINS.contains(pin)) errors.put("pin", "This PIN is too easy to guess. Avoid repeats and 123456.");
		if (pin2 == null || !pin2.equals(pin)) errors.put("pin2", "The two new PINs do not match.");
		return new PinChange(errors);
	}

	/** The customer's own wallet. Empty for officers and admins (the account pages are a 404). */
	public Optional<Wallet> account(User user) {
		return user.isCustomer() ? Optional.of(data.walletOf(user)) : Optional.empty();
	}

	/** balance is the ?balance= value: only "0" changes anything (shows the allowed state). */
	public Optional<WalletClosure> closure(User user, String balance) {
		return account(user).map(w -> new WalletClosure(w, "0".equals(balance)));
	}

	public String getPinPattern() { return RegistrationService.PIN_PATTERN; }
}
