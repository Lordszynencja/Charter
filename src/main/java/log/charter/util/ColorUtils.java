package log.charter.util;

import static java.lang.Math.max;
import static java.lang.Math.min;
import static java.lang.Math.sqrt;

import java.awt.Color;

public class ColorUtils {
	private static int clamp(final int colorValue) {
		return Math.max(0, Math.min(255, colorValue));
	}

	private static int clamp(final double colorValue) {
		return clamp((int) colorValue);
	}

	public static Color multiplyColor(final Color c, final double multiplier) {
		return new Color(clamp(c.getRed() * multiplier), //
				clamp(c.getGreen() * multiplier), //
				clamp(c.getBlue() * multiplier), //
				c.getAlpha());
	}

	public static Color mix(final Color c0, final Color c1, final double mix) {
		final int red = (int) (c0.getRed() * (1 - mix) + c1.getRed() * mix);
		final int green = (int) (c0.getGreen() * (1 - mix) + c1.getGreen() * mix);
		final int blue = (int) (c0.getBlue() * (1 - mix) + c1.getBlue() * mix);
		return new Color(red, green, blue);
	}

	public static Color mixSquared(final Color c0, final Color c1, final double mix) {
		final double a = sqrt(1 - mix);
		final double b = sqrt(mix);

		final int red = (int) (c0.getRed() * a + c1.getRed() * b);
		final int green = (int) (c0.getGreen() * a + c1.getGreen() * b);
		final int blue = (int) (c0.getBlue() * a + c1.getBlue() * b);
		return new Color(clamp(red), clamp(green), clamp(blue));
	}

	public static Color setAlpha(final Color c, final int alpha) {
		return new Color(c.getRed(), c.getGreen(), c.getBlue(), alpha);
	}

	public static Color setAlphaDouble(final Color c, final double alpha) {
		return setAlpha(c, min(255, max(0, (int) (alpha * 255))));
	}

	public static Color transparent(final Color c) {
		return setAlpha(c, 0);
	}
}
