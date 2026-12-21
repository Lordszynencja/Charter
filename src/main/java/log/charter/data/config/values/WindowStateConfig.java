package log.charter.data.config.values;

import static log.charter.data.config.Config.variables;
import static log.charter.data.config.values.accessors.BooleanValueAccessor.forBoolean;
import static log.charter.data.config.values.accessors.IntValueAccessor.forInteger;

import javax.swing.JFrame;

public class WindowStateConfig {
	public static int x = 100;
	public static int y = 100;
	public static int width = 1200;
	public static int height = 700;
	public static int extendedState = JFrame.NORMAL;

	public static int previewX = 200;
	public static int previewY = 200;
	public static int previewWidth = 1200;
	public static int previewHeight = 700;
	public static int previewExtendedState = JFrame.MAXIMIZED_BOTH;
	public static boolean previewBorderless = false;

	public static void init(final String name) {
		variables(name + ".x", forInteger(v -> x = v, () -> x, x));
		variables(name + ".y", forInteger(v -> y = v, () -> y, y));
		variables(name + ".width", forInteger(v -> width = v, () -> width, width));
		variables(name + ".height", forInteger(v -> height = v, () -> height, height));
		variables(name + ".extendedState", forInteger(v -> extendedState = v, () -> extendedState, extendedState));

		variables(name + ".previewX", forInteger(v -> previewX = v, () -> previewX, previewX));
		variables(name + ".previewY", forInteger(v -> previewY = v, () -> previewY, previewY));
		variables(name + ".previewWidth", forInteger(v -> previewWidth = v, () -> previewWidth, previewWidth));
		variables(name + ".previewHeight", forInteger(v -> previewHeight = v, () -> previewHeight, previewHeight));
		variables(name + ".previewExtendedState",
				forInteger(v -> previewExtendedState = v, () -> previewExtendedState, previewExtendedState));
		variables(name + ".previewBorderless",
				forBoolean(v -> previewBorderless = v, () -> previewBorderless, previewBorderless));
	}

}
