package my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.model;

import java.util.Map;

/** Result of the change PIN form. PINs are never sent back to the page. */
public class PinChange {

	public static final String SAVED_TOAST = "PIN changed. This demo does not save it.";

	private final Map<String, String> errors;

	public PinChange(Map<String, String> errors) { this.errors = errors; }

	public boolean isSaved() { return errors.isEmpty(); }
	public boolean hasErrors() { return !errors.isEmpty(); }
	public String fieldClass(String field) { return errors.containsKey(field) ? "f bad" : "f"; }
	public String error(String field) { return errors.getOrDefault(field, ""); }
}
