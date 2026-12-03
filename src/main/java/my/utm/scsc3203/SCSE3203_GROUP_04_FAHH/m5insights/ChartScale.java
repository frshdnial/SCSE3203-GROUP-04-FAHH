package my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.m5insights;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;

/**
 * Shared geometry for the SVG charts. Every chart uses the same viewBox (480 x 230) and is drawn at
 * width 100%, so it shrinks and grows with the card. The y axis starts at 0 and ends on a round number.
 */
public class ChartScale {

	public static final int WIDTH = 480, HEIGHT = 230;
	public static final int LEFT = 50, RIGHT = 12, TOP = 18, BOTTOM = 34;
	public static final int TICKS = 4;

	/** One horizontal grid line with its axis label. */
	public record GridLine(double y, String label) {
		public String getYText() { return ChartScale.num(y); }
		public String getLabelYText() { return ChartScale.num(y + 4); }
	}

	private final double top;

	/** wholeSteps: counts (wallets) never get a step below 1. */
	ChartScale(BigDecimal max, boolean wholeSteps) {
		double raw = Math.max(max.doubleValue(), 1) / TICKS;
		double mag = Math.pow(10, Math.floor(Math.log10(raw)));
		double norm = raw / mag;
		double step = (norm <= 1 ? 1 : norm <= 2 ? 2 : norm <= 2.5 ? 2.5 : norm <= 5 ? 5 : 10) * mag;
		if (wholeSteps) step = Math.max(1, Math.ceil(step));
		this.top = step * TICKS;
	}

	public static String getViewBox() { return "0 0 " + WIDTH + " " + HEIGHT; }
	public static double plotWidth() { return WIDTH - LEFT - RIGHT; }
	public static double baseline() { return HEIGHT - BOTTOM; }
	public static double plotHeight() { return baseline() - TOP; }
	public static String getHeightText() { return String.valueOf(HEIGHT); }
	/** Month names sit under the baseline. */
	public static String getMonthLabelYText() { return num(baseline() + 22); }

	/** y position of an amount (0 is the baseline). */
	public double y(BigDecimal amount) { return baseline() - amount.doubleValue() / top * plotHeight(); }

	public List<GridLine> gridLines() {
		DecimalFormat f = new DecimalFormat("#,##0.##");
		List<GridLine> lines = new ArrayList<>();
		for (int i = 0; i <= TICKS; i++) {
			double value = top / TICKS * i;
			lines.add(new GridLine(baseline() - plotHeight() / TICKS * i, f.format(value)));
		}
		return lines;
	}

	/** A number for an SVG attribute: at most 1 decimal place. */
	static String num(double v) {
		double r = Math.round(v * 10) / 10.0;
		return r == Math.rint(r) ? String.valueOf((long) r) : String.valueOf(r);
	}
}
