package my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.model;

import java.util.List;

/** What the officer wallet lookup page shows: nothing searched yet, a too-short query, no match, or matches. */
public class WalletLookup {

	public enum State { START, TOO_SHORT, NONE, FOUND }

	private final String query;
	private final State state;
	private final List<LookupRow> rows;

	public WalletLookup(String query, State state, List<LookupRow> rows) {
		this.query = query; this.state = state; this.rows = rows;
	}

	public String getQuery() { return query; }
	public List<LookupRow> getRows() { return rows; }
	public boolean isStart() { return state == State.START; }
	public boolean isTooShort() { return state == State.TOO_SHORT; }
	public boolean isNone() { return state == State.NONE; }
	public boolean isFound() { return state == State.FOUND; }

	/** "2 wallets found for "bin"" */
	public String getResultLine() {
		return rows.size() + (rows.size() == 1 ? " wallet" : " wallets") + " found for \"" + query + "\"";
	}

	/** "No eWallet found for "zzz"" */
	public String getNoneTitle() { return "No eWallet found for \"" + query + "\""; }
}
