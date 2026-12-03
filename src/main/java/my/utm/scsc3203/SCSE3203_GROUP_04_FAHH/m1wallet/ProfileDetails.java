package my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.m1wallet;

import java.util.Arrays;
import java.util.List;

import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.domain.Wallet;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.model.User;

/**
 * The profile details one signed-in person sees. Customers see their wallet's details (W001 in this demo);
 * officers and admins see their own name and email, and have no mobile number on record.
 */
public class ProfileDetails {

	public static final String NOT_RECORDED = "Not recorded";

	private final User user;
	private final Wallet wallet;

	/** wallet is null for officers and admins. */
	ProfileDetails(User user, Wallet wallet) { this.user = user; this.wallet = wallet; }

	public User getUser() { return user; }
	public Wallet getWallet() { return wallet; }
	public boolean isCustomer() { return wallet != null; }

	public boolean shows(ProfileField f) { return isCustomer() || !f.isCustomerOnly(); }

	/** The fields this person can see and edit, in page order. */
	public List<ProfileField> getFields() { return Arrays.stream(ProfileField.values()).filter(this::shows).toList(); }

	/** The value now on record, or "" when there is none. */
	public String value(ProfileField f) {
		if (isCustomer()) {
			return switch (f) {
				case PERSONAL -> wallet.getCustomerName();
				case CONTACT -> wallet.getMobile();
				case ADDRESS -> wallet.getAddress();
				case EMAIL -> wallet.getEmail();
			};
		}
		return switch (f) {
			case PERSONAL -> user.getName();
			case EMAIL -> user.getEmail();
			default -> "";
		};
	}

	/** What the profile row shows under the title. */
	public String summary(ProfileField f) {
		String v = value(f);
		if (v.isEmpty()) return NOT_RECORDED;
		if (f != ProfileField.PERSONAL) return v;
		return isCustomer() ? v + ", born " + wallet.getDateOfBirthText() : v + ", " + user.getTitle();
	}

	/** "Shown on your eWallet W001." or "Shown to the team as Wallet administrator." */
	public String getIntro() {
		return isCustomer() ? "These details belong to eWallet " + wallet.getId() + "."
				: "These details are from your staff account.";
	}
}
