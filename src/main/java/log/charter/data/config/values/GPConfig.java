package log.charter.data.config.values;

import static log.charter.data.config.Config.variables;
import static log.charter.data.config.values.accessors.BooleanValueAccessor.forBoolean;
import static log.charter.data.config.values.accessors.IntValueAccessor.forInteger;

public class GPConfig {
	public static boolean generateFHP = false;
	public static int slideInSize = 2;
	public static int slideOutSize = 5;

	public static void init(final String name) {
		variables(name + ".generateFHP", forBoolean(v -> generateFHP = v, () -> generateFHP, generateFHP));
		variables(name + ".slideInSize", forInteger(v -> slideInSize = v, () -> slideInSize, slideInSize));
		variables(name + ".slideOutSize", forInteger(v -> slideOutSize = v, () -> slideOutSize, slideOutSize));
	}
}
