package log.charter.data.config.values;

import static log.charter.data.config.Config.config;
import static log.charter.data.config.values.accessors.BooleanValueAccessor.forBoolean;
import static log.charter.data.config.values.accessors.IntValueAccessor.forInteger;

public class InstrumentConfig {
	public static final int maxPossibleStrings = 9;

	public static boolean leftHanded = false;
	public static int maxStrings = 9;
	public static int frets = 24;
	/**
	 * in half steps
	 */
	public static int maxBendValue = 3;

	public static void init(final String name) {
		config(name + ".leftHanded", forBoolean(v -> leftHanded = v, () -> leftHanded, leftHanded));
		config(name + ".maxStrings", forInteger(v -> maxStrings = v, () -> maxStrings, maxStrings));
		config(name + ".frets", forInteger(v -> frets = v, () -> frets, frets));
		config(name + ".maxBendValue", forInteger(v -> maxBendValue = v, () -> maxBendValue, maxBendValue));
	}
}
