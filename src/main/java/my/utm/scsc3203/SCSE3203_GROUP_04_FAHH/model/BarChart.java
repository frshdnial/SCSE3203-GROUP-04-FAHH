package my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.model;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/** One or more bars per month (e.g. received next to used). All geometry is worked out here. */
public class BarChart {

	public static final double BAR = 20, GAP = 3, RADIUS = 4;

	/** What one bar shows: its series name, amount and text, and its colour class. */
	public record BarValue(String series, BigDecimal amount, String amountText, String seriesClass) {}

	/** The bars of one month, before layout. */
	public record MonthBars(YearMonth month, List<BarValue> values) {}

	/** One drawn bar: a path with rounded top corners, anchored to the baseline. */
	public record Bar(String path, String title, String seriesClass) {
		public boolean isDrawn() { return !path.isEmpty(); }
		public String getBarClass() { return "bar " + seriesClass; }
	}

	/** One month: its bars, the month label and a wide hover area. */
	public record Group(YearMonth month, List<Bar> bars, String title, double labelX, double hitX, double hitWidth) {
		public String getShortLabel() { return MonthValue.shortLabel(month); }
		public String getLabelXText() { return ChartScale.num(labelX); }
		public String getHitXText() { return ChartScale.num(hitX); }
		public String getHitWidthText() { return ChartScale.num(hitWidth); }
	}

	private final String summary;
	private final ChartScale scale;
	private final List<Group> groups = new ArrayList<>();

	public BarChart(List<MonthBars> months, String summary) {
		this.summary = summary;
		this.scale = new ChartScale(months.stream().flatMap(m -> m.values().stream()).map(BarValue::amount)
				.max(Comparator.naturalOrder()).orElse(BigDecimal.ONE), false);
		double slot = ChartScale.plotWidth() / Math.max(months.size(), 1);
		for (int i = 0; i < months.size(); i++) {
			MonthBars m = months.get(i);
			int n = m.values().size();
			double centre = ChartScale.LEFT + slot * i + slot / 2;
			double x = centre - (n * BAR + (n - 1) * GAP) / 2;
			String label = MonthValue.label(m.month());
			List<Bar> bars = new ArrayList<>();
			for (BarValue v : m.values()) {
				bars.add(new Bar(bar(x, v.amount()), label + " " + v.series().toLowerCase() + ": " + v.amountText(),
						v.seriesClass()));
				x += BAR + GAP;
			}
			String title = label + ": " + m.values().stream()
					.map(v -> v.series().toLowerCase() + " " + v.amountText()).collect(Collectors.joining(", "));
			groups.add(new Group(m.month(), bars, title, centre, centre - slot / 2, slot));
		}
	}

	/** A bar path with 4px rounded top corners; flat on the baseline. Empty when the amount is 0. */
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
	public String getSummary() { return summary; }
	public String getAxisXText() { return ChartScale.num(ChartScale.LEFT - 8); }
	public String getPlotLeftText() { return ChartScale.num(ChartScale.LEFT); }
	public String getPlotRightText() { return ChartScale.num(ChartScale.WIDTH - ChartScale.RIGHT); }
	public String getMonthLabelYText() { return ChartScale.getMonthLabelYText(); }
	public String getHeightText() { return ChartScale.getHeightText(); }
}
