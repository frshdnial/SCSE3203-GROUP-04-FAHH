package my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.m5insights;

/** One KPI card. seriesClass gives the coloured left edge, matching the same money in the charts. */
public record Kpi(String label, String value, String note, String seriesClass) {
	public String getCardClass() { return "kpi " + seriesClass; }
}
