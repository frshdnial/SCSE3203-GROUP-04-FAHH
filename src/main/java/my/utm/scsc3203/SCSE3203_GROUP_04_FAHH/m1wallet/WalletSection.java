package my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.m1wallet;

import java.util.Arrays;
import java.util.Optional;

/**
 * The My Wallet pages owned by teammates. Used for the quick-action tiles on the Overview and for the
 * "coming soon" placeholders. The tab row itself is the walletTabs fragment in fragments/m1m5.html.
 */
public enum WalletSection {
	WITHDRAW("withdraw", "Withdraw", "Send money to your bank", "card", "t-info",
			"M3 Withdrawal, Reinvestment & Donation", "apis"),
	REINVEST("reinvest", "Reinvest", "Grow it in a savings or takaful plan", "trending", "p-takaful",
			"M3 Withdrawal, Reinvestment & Donation", "apis"),
	DONATE("donate", "Donate", "Give to zakat or a charity fund", "heart", "p-health",
			"M3 Withdrawal, Reinvestment & Donation", "apis"),
	LIMITS("limits", "Limits", "Check daily limits and controls", "sliders", "t-warn",
			"M4 Access & Limits", "han");

	private final String key, label, blurb, icon, tone, module, owner;

	WalletSection(String key, String label, String blurb, String icon, String tone, String module, String owner) {
		this.key = key; this.label = label; this.blurb = blurb; this.icon = icon;
		this.tone = tone; this.module = module; this.owner = owner;
	}

	public String getKey() { return key; }
	public String getLabel() { return label; }
	public String getBlurb() { return blurb; }
	public String getIcon() { return icon; }
	public String getTone() { return tone; }
	public String getModule() { return module; }
	public String getOwner() { return owner; }
	public String getHref() { return "/customer/wallet/" + key; }
	/** "M3 Withdrawal, Reinvestment & Donation - apis" */
	public String getModuleLine() { return module + " - " + owner; }

	public static Optional<WalletSection> fromKey(String key) {
		return Arrays.stream(values()).filter(s -> s.key.equals(key)).findFirst();
	}
}
