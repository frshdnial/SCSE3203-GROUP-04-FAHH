package my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.service;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.web.util.UriComponentsBuilder;

import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.domain.WalletFilter;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.domain.DemoClock;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.domain.Fmt;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.model.Pager;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.model.AdminWalletRow;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.model.WalletDirectory;

/**
 * M1 admin: wallet directory and wallet detail. Freeze / Reactivate is demo only: the page updates in the
 * browser (m1m5.js) and nothing is saved here.
 */
@Service
public class AdminWalletService {

	public static final int PAGE_SIZE = 6;

	private final MockDataService data;

	public AdminWalletService(MockDataService data) { this.data = data; }

	public WalletDirectory directory(String query, String status, int page) {
		String q = query == null ? "" : query.trim();
		WalletFilter filter = WalletFilter.from(status);

		List<AdminWalletRow> rows = data.search(q, filter.getKey()).stream().map(AdminWalletRow::new).toList();
		String baseUrl = UriComponentsBuilder.fromPath("/admin/wallets")
				.queryParam("q", q).queryParam("status", filter.getKey()).encode().build().toUriString();

		List<WalletDirectory.FilterOption> options = Arrays.stream(WalletFilter.values())
				.map(f -> new WalletDirectory.FilterOption(f.getKey(),
						f.getLabel() + " (" + data.search("", f.getKey()).size() + ")", f == filter))
				.toList();

		return new WalletDirectory(q, filter, options, Pager.of(rows, page, PAGE_SIZE, baseUrl), todayText());
	}

	public Optional<AdminWalletRow> detail(String id) {
		return data.findById(id).map(AdminWalletRow::new);
	}

	/** "30 Nov 2026", used by the demo freeze dialog for the new history line. */
	public String todayText() { return Fmt.date(DemoClock.today()); }
}
