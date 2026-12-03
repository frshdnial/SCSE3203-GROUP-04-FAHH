package my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.m1wallet;

import java.util.List;

import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.domain.WalletFilter;
import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.shared.Pager;

/** Everything the admin wallet directory page shows: the search, the filter options and one page of rows. */
public class WalletDirectory {

	/** One option in the status filter, e.g. "Dormant (3)". */
	public record FilterOption(String key, String text, boolean selected) {
		public String getKey() { return key; }
		public String getText() { return text; }
		public boolean isSelected() { return selected; }
	}

	private final String query;
	private final WalletFilter filter;
	private final List<FilterOption> filterOptions;
	private final Pager<AdminWalletRow> pager;
	private final String todayText;

	WalletDirectory(String query, WalletFilter filter, List<FilterOption> filterOptions, Pager<AdminWalletRow> pager,
			String todayText) {
		this.query = query; this.filter = filter; this.filterOptions = filterOptions;
		this.pager = pager; this.todayText = todayText;
	}

	public String getQuery() { return query; }
	public String getFilterKey() { return filter.getKey(); }
	public List<FilterOption> getFilterOptions() { return filterOptions; }
	public Pager<AdminWalletRow> getPager() { return pager; }
	public List<AdminWalletRow> getRows() { return pager.getItems(); }
	public boolean isEmpty() { return pager.isEmpty(); }
	public String getTodayText() { return todayText; }

	/** True when a search word or a status other than All is in use. */
	public boolean isFiltered() { return !query.isEmpty() || filter != WalletFilter.ALL; }

	/** "16 wallets" / "3 dormant wallets matching "tan"" */
	public String getResultLine() {
		int n = pager.getTotal();
		String what = (filter == WalletFilter.ALL ? "" : filter.getLabel().toLowerCase() + " ")
				+ (n == 1 ? "wallet" : "wallets");
		return n + " " + what + (query.isEmpty() ? "" : " matching \"" + query + "\"");
	}
}
