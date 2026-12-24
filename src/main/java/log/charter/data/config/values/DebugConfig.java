package log.charter.data.config.values;

import static log.charter.data.config.Config.debug;
import static log.charter.data.config.values.accessors.BooleanValueAccessor.forBoolean;

public class DebugConfig {
	public static boolean logging = false;
	public static boolean frameTimes = false;
	public static boolean handleASIOInput = false;
	public static boolean showFTGraph = false;
	public static boolean showInputGraph = false;
	public static boolean enablePitchShifting = false;
	public static boolean enableExtendedToneList = false;

	public static void init(final String name) {
		debug(name + ".logging", forBoolean(v -> logging = v, () -> logging, logging));
		debug(name + ".frameTimes", forBoolean(v -> frameTimes = v, () -> frameTimes, frameTimes));
		debug(name + ".handleASIOInput", forBoolean(v -> handleASIOInput = v, () -> handleASIOInput, handleASIOInput));
		debug(name + ".showFTGraph", forBoolean(v -> showFTGraph = v, () -> showFTGraph, showFTGraph));
		debug(name + ".showInputGraph", forBoolean(v -> showInputGraph = v, () -> showInputGraph, showInputGraph));
		debug(name + ".enablePitchShifting",
				forBoolean(v -> enablePitchShifting = v, () -> enablePitchShifting, enablePitchShifting));
		debug(name + ".enableExtendedToneList",
				forBoolean(v -> enableExtendedToneList = v, () -> enableExtendedToneList, enableExtendedToneList));
	}
}
