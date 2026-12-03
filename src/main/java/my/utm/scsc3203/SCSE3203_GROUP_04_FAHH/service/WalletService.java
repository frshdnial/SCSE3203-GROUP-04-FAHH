package my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.service;

import java.util.Optional;

import org.springframework.stereotype.Service;

import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.domain.Wallet;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.model.User;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.model.WalletOverview;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.model.WalletSection;

/** M1: the signed-in customer's wallet pages. */
@Service
public class WalletService {

	private final MockDataService data;

	public WalletService(MockDataService data) { this.data = data; }

	/** The signed-in customer's own wallet (404 if the account has none). */
	public Wallet walletOf(User customer) { return data.walletOf(customer); }

	public WalletOverview overview(User customer) { return new WalletOverview(walletOf(customer)); }

	/** withdraw, reinvest, donate or limits. Anything else is empty (the controller answers 404). */
	public Optional<WalletSection> section(String key) { return WalletSection.fromKey(key); }
}
