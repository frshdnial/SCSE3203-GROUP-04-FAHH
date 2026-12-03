package my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.m5insights;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Balance at the end of each month, drawn as one line. All geometry is worked out here, not in the template. */
public class LineChart {

	/** One dot on the line, plus a wider invisible column for the hover title. */
	public record Point(MonthPoint month, double x, double y, double hitX, double hitWidth) {
		public String getXText() { return ChartScale.num(x); }
		public String getYText() { return ChartScale.num(y); }
		public String getHitXText() { return ChartScale.num(hitX); }
		public String getHitWidthText() { return ChartScale.num(hitWidth); }
		public String getTitle() { return month.getLabel() + ": " + month.getEndBalanceText(); }
	}

	private final List<MonthPoint> months;
	private final ChartScale scale;
	private final List<Point> points = new ArrayList<>();

	LineChart(List<MonthPoint> months) {
		this.months = months;
		this.scale = new ChartScale(months.stream().map(MonthPoint::getEndBalance).max(Comparator.naturalOrder())
				.orElse(BigDecimal.ONE));
		double pad = 16;
		double first = ChartScale.LEFT + pad;
		double step = (ChartScale.plotWidth() - pad * 2) / Math.max(months.size() - 1, 1);
		for (int i = 0; i < months.size(); i++) {
			double x = first + step * i;
			points.add(new Point(months.get(i), x, scale.y(months.get(i).getEndBalance()), x - step / 2, step));
		}
	}

	public String getViewBox() { return ChartScale.getViewBox(); }
	public List<ChartScale.GridLine> getGridLines() { return scale.gridLines(); }
	public List<Point> getPoints() { return points; }
	public List<MonthPoint> getMonths() { return months; }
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
		if (points.isEmpty()) return "";
		String base = ChartScale.num(ChartScale.baseline());
		return getPath() + " L " + points.get(points.size() - 1).getXText() + " " + base + " L "
				+ points.get(0).getXText() + " " + base + " Z";
	}

	public Point getLast() { return points.get(points.size() - 1); }
	/** The direct label sits above the last dot. */
	public String getLastLabelYText() { return ChartScale.num(getLast().y() - 12); }

	public String getSummary() {
		MonthPoint high = months.stream().max(Comparator.comparing(MonthPoint::getEndBalance)).orElseThrow();
		MonthPoint low = months.stream().min(Comparator.comparing(MonthPoint::getEndBalance)).orElseThrow();
		MonthPoint last = months.get(months.size() - 1);
		return "Your balance was highest at the end of " + high.getLabel() + " (" + high.getEndBalanceText()
				+ ") and lowest at the end of " + low.getLabel() + " (" + low.getEndBalanceText() + "). It ended "
				+ last.getLabel() + " at " + last.getEndBalanceText() + ".";
	}
}
