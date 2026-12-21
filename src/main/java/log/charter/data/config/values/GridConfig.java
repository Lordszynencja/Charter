package log.charter.data.config.values;

import static log.charter.data.config.Config.variables;
import static log.charter.data.config.values.accessors.BooleanValueAccessor.forBoolean;
import static log.charter.data.config.values.accessors.EnumValueAccessor.forEnum;
import static log.charter.data.config.values.accessors.IntValueAccessor.forInteger;

import log.charter.data.GridType;

public class GridConfig {
	public static boolean showGrid = true;
	public static GridType gridType = GridType.BEAT;
	public static int gridSize = 4;

	public static void init(final String name) {
		variables(name + ".showGrid", forBoolean(v -> showGrid = v, () -> showGrid, showGrid));
		variables(name + ".gridType", forEnum(GridType.class, v -> gridType = v, () -> gridType, gridType));
		variables(name + ".gridSize", forInteger(v -> gridSize = v, () -> gridSize, gridSize));
	}
}
