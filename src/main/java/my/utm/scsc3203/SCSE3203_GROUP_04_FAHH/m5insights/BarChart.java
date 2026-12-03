package my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.m5insights;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

/** Money received next to money used, one pair of bars per month. */
public class BarChart {

	public static final double BAR = 20, GAP = 3, RADIUS = 4;

	/** One bar: a path with rounded top corners, anchored to the baseline. */
	public record Bar(String path, String title, String seriesClass) {
		public boolean isDrawn() { return !path.isEmpty(); }
	}

	/** One month: its two bars, the month label and a wide hover area. */
	public record Group(MonthPoint month, List<Bar> bars, double labelX, double hitX, double hitWidth) {
		public String getLabelXText() { return ChartScale.num(labelX); }
		public String getHitXText() { return ChartScale.num(hitX); }
		public String getHitWidthText() { return ChartScale.num(hitWidth); }
		public String getTitle() {
			return month.getLabel() + ": received " + month.getReceivedText() + ", used " + month.getUsedText();
		}
	}

	private final List<MonthPoint> months;
	private final ChartScale scale;
	private final List<Group> groups = new ArrayList<>();

	BarChart(List<MonthPoint> months) {
		this.months = months;
		this.scale = new ChartScale(months.stream().flatMap(m -> Stream.of(m.getReceived(), m.getUsed()))
				.max(Comparator.naturalOrder()).orElse(BigDecimal.ONE));
		double slot = ChartScale.plotWidth() / Math.max(months.size(), 1);
		for (int i = 0; i < months.size(); i++) {
			MonthPoint m = months.get(i);
			double centre = ChartScale.LEFT + slot * i + slot / 2;
			Bar in = new Bar(bar(centre - GAP / 2 - BAR, m.getReceived()), m.getLabel() + " received: "
					+ m.getReceivedText(), "bar s-in");
			Bar out = new Bar(bar(centre + GAP / 2, m.getUsed()), m.getLabel() + " used: " + m.getUsedText(),
					"bar s-out");
			groups.add(new Group(m, List.of(in, out), centre, centre - slot / 2, slot));
		}
	}

	/** A bar path with 4px rounded top corners; flat on the baseline. */
	private String bar(double x, BigDecimal amount) {
		double base = ChartScale.baseline();
		double top = scale.y(amount);
		double h = base - top;
		if (h <= 0) return "";
		double r = Math.min(RADIUS, Math.min(h, BAR / 2));
		String n0 = ChartScale.num(x), n1 = ChartScale.num(x + BAR);
		return "M " + n0 + " " + ChartScale.num(base) + " V " + ChartScale.num(top + r)
				+ " Q " + n0 + " " + ChartScale.num(top) + " " + ChartScale.num(x + r) + " " + ChartScale.num(top)
				+ " H " + ChartScale.num(x + BAR - r)
				+ " Q " + n1 + " " + ChartScale.num(top) + " " + n1 + " " + ChartScale.num(top + r)
				+ " V " + ChartScale.num(base) + " Z";
	}

	public String getViewBox() { return ChartScale.getViewBox(); }
	public List<ChartScale.GridLine> getGridLines() { return scale.gridLines(); }
	public List<Group> getGroups() { return groups; }
	public List<MonthPoint> getMonths() { return months; }
	public String getAxisXText() { return ChartScale.num(ChartScale.LEFT - 8); }
	public String getPlotLeftText() { return ChartScale.num(ChartScale.LEFT); }
	public String getPlotRightText() { return ChartScale.num(ChartScale.WIDTH - ChartScale.RIGHT); }
	public String getBaselineText() { return ChartScale.num(ChartScale.baseline()); }
	public String getMonthLabelYText() { return ChartScale.getMonthLabelYText(); }
	public String getHeightText() { return ChartScale.getHeightText(); }
	public String getHitHeightText() { return ChartScale.num(ChartScale.plotHeight()); }
	public String getTopText() { return ChartScale.num(ChartScale.TOP); }

	public String getSummary() {
		MonthPoint most = months.stream().max(Comparator.comparing(MonthPoint::getReceived)).orElseThrow();
		long usedMore = months.stream().filter(MonthPoint::isUsedMore).count();
		return "You received the most in " + most.getLabel() + " (" + most.getReceivedText() + "). You used more than "
				+ "you received in " + usedMore + " of the last " + months.size() + " months.";
	}
}
