package my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.m1wallet;

import java.util.Optional;

import org.springframework.stereotype.Service;

import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.domain.Wallet;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.mock.MockDataService;

/** M1: the signed-in customer's wallet pages. */
@Service
public class WalletService {

	private final MockDataService data;

	public WalletService(MockDataService data) { this.data = data; }

	public Wallet currentWallet() { return data.currentCustomerWallet(); }

	public WalletOverview overview() { return new WalletOverview(currentWallet()); }

	/** withdraw, reinvest, donate or limits. Anything else is empty (the controller answers 404). */
	public Optional<WalletSection> section(String key) { return WalletSection.fromKey(key); }
}
