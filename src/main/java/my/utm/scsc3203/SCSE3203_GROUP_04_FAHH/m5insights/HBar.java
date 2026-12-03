package my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.m5insights;

/** One horizontal bar: its length is relative to the biggest bar in the same list. */
public record HBar(String label, String amountText, String note, double length, String seriesClass) {
	/** "62%" for the SVG fill width. */
	public String getWidthText() { return ChartScale.num(length * 100) + "%"; }
	public String getItemClass() { return seriesClass; }
}
