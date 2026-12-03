package my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.m5insights;

import java.math.BigDecimal;

import my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.shared.Fmt;

/** One part of the "where your money went" bar. x and width are in the bar's 0-1000 viewBox. */
public record SplitSegment(String label, BigDecimal amount, double share, double x, double width, String seriesClass) {

	public String getAmountText() { return Fmt.money(amount); }
	/** "35%" */
	public String getPercentText() { return Math.round(share * 100) + "%"; }
	public String getXText() { return ChartScale.num(x); }
	public String getWidthText() { return ChartScale.num(width); }
	public boolean isVisible() { return width > 0; }
	/** "Withdrawn: RM 6,500.00 (35%)" */
	public String getTitle() { return label + ": " + getAmountText() + " (" + getPercentText() + ")"; }
	/** Legend swatch class: "sw s-wd" */
	public String getSwatchClass() { return "sw " + seriesClass; }
	public String getBarClass() { return "seg " + seriesClass; }
}
