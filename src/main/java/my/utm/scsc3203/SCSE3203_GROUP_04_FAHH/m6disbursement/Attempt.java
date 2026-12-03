package my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.m6disbursement;

import java.time.LocalDateTime;

/** One logged try to credit a payout. Every attempt is kept (UC601: "every attempt is logged"). */
public record Attempt(int number, LocalDateTime at, boolean success, String reason, String by) {

	public String getTimeText() { return Disbursement.time(at); }
	public String getResultText() { return success ? "Credited to wallet" : "Failed: " + reason; }
	public String getCss() { return success ? "approved" : "rejected"; }
	public String getChipText() { return success ? "Success" : "Failed"; }
}
