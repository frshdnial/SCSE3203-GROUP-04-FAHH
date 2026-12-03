package my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.service;

import java.util.List;

import org.springframework.stereotype.Service;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.model.LookupRow;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.model.WalletLookup;


/**
 * M1 for claims officers: view-only check of whether a customer's eWallet can receive a payout.
 * A search needs at least 3 characters so officers cannot list every customer.
 */
@Service
public class WalletLookupService {

	public static final int MIN_QUERY = 3;

	private final MockDataService data;

	public WalletLookupService(MockDataService data) { this.data = data; }

	public WalletLookup lookup(String query) {
		String q = query == null ? "" : query.trim();
		if (q.isEmpty()) return new WalletLookup(q, WalletLookup.State.START, List.of());
		if (q.length() < MIN_QUERY) return new WalletLookup(q, WalletLookup.State.TOO_SHORT, List.of());
		List<LookupRow> rows = data.search(q, "all").stream().map(LookupRow::new).toList();
		return new WalletLookup(q, rows.isEmpty() ? WalletLookup.State.NONE : WalletLookup.State.FOUND, rows);
	}
}
