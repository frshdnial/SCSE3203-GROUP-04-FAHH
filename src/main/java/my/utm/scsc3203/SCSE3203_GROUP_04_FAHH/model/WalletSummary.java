package my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.model;

import java.util.List;

/** Customer eWallet account summary and recent ledger entries. */
public class WalletSummary {

	public record Transaction(String id, String title, String category, String date, double amount, boolean credit) {}

	private final String walletId, ownerEmail, status, tier;
	private final double balance;
	private final List<Transaction> transactions;

	public WalletSummary(String walletId, String ownerEmail, double balance, String status, String tier,
			List<Transaction> transactions) {
		this.walletId = walletId;
		this.ownerEmail = ownerEmail;
		this.balance = balance;
		this.status = status;
		this.tier = tier;
		this.transactions = transactions;
	}

	public String getWalletId() { return walletId; }
	public String getOwnerEmail() { return ownerEmail; }
	public double getBalance() { return balance; }
	public String getStatus() { return status; }
	public String getTier() { return tier; }
	public List<Transaction> getTransactions() { return transactions; }
}
