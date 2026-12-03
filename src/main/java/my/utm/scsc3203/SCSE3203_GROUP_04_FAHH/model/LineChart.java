package my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** One value per month, drawn as one line. All geometry is worked out here, not in the template. */
public class LineChart {

	/** One dot on the line, plus a wider invisible column for the hover title. */
	public record Point(MonthValue item, double x, double y, double hitX, double hitWidth) {
		public String getXText() { return ChartScale.num(x); }
		public String getYText() { return ChartScale.num(y); }
		public String getHitXText() { return ChartScale.num(hitX); }
		public String getHitWidthText() { return ChartScale.num(hitWidth); }
		public String getTitle() { return item.getLabel() + ": " + item.valueText(); }
	}

	private final List<MonthValue> values;
	private final String summary;
	private final ChartScale scale;
	private final List<Point> points = new ArrayList<>();

	public LineChart(List<MonthValue> values, boolean wholeSteps, String summary) {
		this.values = values;
		this.summary = summary;
		this.scale = new ChartScale(values.stream().map(MonthValue::value).max(Comparator.naturalOrder())
				.orElse(BigDecimal.ONE), wholeSteps);
		double pad = 16;
		int n = values.size();
		double step = n > 1 ? (ChartScale.plotWidth() - pad * 2) / (n - 1) : ChartScale.plotWidth();
		double first = n > 1 ? ChartScale.LEFT + pad : ChartScale.LEFT + ChartScale.plotWidth() / 2;
		for (int i = 0; i < n; i++) {
			double x = first + step * i;
			points.add(new Point(values.get(i), x, scale.y(values.get(i).value()), x - step / 2, step));
		}
	}

	public String getViewBox() { return ChartScale.getViewBox(); }
	public List<ChartScale.GridLine> getGridLines() { return scale.gridLines(); }
	public List<Point> getPoints() { return points; }
	public List<MonthValue> getValues() { return values; }
	public String getSummary() { return summary; }
	public String getAxisXText() { return ChartScale.num(ChartScale.LEFT - 8); }
	public String getPlotLeftText() { return ChartScale.num(ChartScale.LEFT); }
	public String getPlotRightText() { return ChartScale.num(ChartScale.WIDTH - ChartScale.RIGHT); }
	public String getMonthLabelYText() { return ChartScale.getMonthLabelYText(); }
	public String getHeightText() { return ChartScale.getHeightText(); }

	/** "M 74 120 L 182 150 ..." */
	public String getPath() {
		StringBuilder d = new StringBuilder();
		for (Point p : points) d.append(d.isEmpty() ? "M " : " L ").append(p.getXText()).append(' ').append(p.getYText());
		return d.toString();
	}

	/** The line's path closed down to the baseline, for the soft area fill. */
	public String getAreaPath() {
		if (points.size() < 2) return "";
		String base = ChartScale.num(ChartScale.baseline());
		return getPath() + " L " + getLast().getXText() + " " + base + " L " + points.get(0).getXText() + " " + base + " Z";
	}

	public boolean hasArea() { return points.size() > 1; }

	public Point getLast() { return points.get(points.size() - 1); }
	/** The direct label sits above the last dot. */
	public String getLastLabelYText() { return ChartScale.num(getLast().y() - 12); }
	/** Right-align the label under the last dot, or centre it when there is only one dot. */
	public String getLastLabelAnchor() { return points.size() > 1 ? "end" : "middle"; }
}
