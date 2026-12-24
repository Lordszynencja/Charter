package log.charter.gui.chartPanelDrawers.instruments.guitar.theme.modern;

import static java.lang.Math.round;
import static log.charter.data.config.ChartPanelColors.getStringBasedColor;
import static log.charter.data.config.GraphicalConfig.noteHeight;
import static log.charter.gui.chartPanelDrawers.drawableShapes.CenteredTextWithBackgroundAndBorder.getExpectedSize;

import java.awt.Color;
import java.awt.Font;
import java.math.BigDecimal;
import java.math.RoundingMode;

import log.charter.data.config.ChartPanelColors.StringColorLabelType;
import log.charter.data.config.values.InstrumentConfig;
import log.charter.gui.chartPanelDrawers.common.DrawerUtils.DrawerConstants;
import log.charter.gui.chartPanelDrawers.data.EditorNoteDrawingData;
import log.charter.gui.chartPanelDrawers.data.EditorNoteDrawingData.EditorBendValueDrawingData;
import log.charter.gui.chartPanelDrawers.drawableShapes.CenteredTextWithBackground;
import log.charter.gui.chartPanelDrawers.drawableShapes.DrawableShape;
import log.charter.gui.chartPanelDrawers.drawableShapes.Line;
import log.charter.gui.chartPanelDrawers.drawableShapes.ShapeSize;
import log.charter.gui.chartPanelDrawers.instruments.guitar.theme.HighwayDrawData;
import log.charter.util.Utils;
import log.charter.util.data.Position2D;

public class ModernThemeBends {
	private final Font bendValueFont = new Font(Font.DIALOG, Font.PLAIN, Math.max(10, noteHeight / 4));

	private static String formatBendValue(final BigDecimal bendValue) {
		if (bendValue == null) {
			return "0";
		}

		return Utils.formatBendValue((int) round(bendValue.doubleValue() * 2));
	}

	private final DrawerConstants constants;
	private final HighwayDrawData data;

	public ModernThemeBends(final DrawerConstants constants, final HighwayDrawData highwayDrawerData) {
		this.constants = constants;
		data = highwayDrawerData;
	}

	private int getBendLineY(final int y, BigDecimal bendValue) {
		if (bendValue == null) {
			bendValue = BigDecimal.ZERO;
		}
		if (bendValue.compareTo(new BigDecimal(InstrumentConfig.maxBendValue)) > 0) {
			bendValue = new BigDecimal(InstrumentConfig.maxBendValue);
		}

		final int bendOffset = bendValue.multiply(new BigDecimal(constants.tailHeight * 2 / 3))
				.divide(new BigDecimal(InstrumentConfig.maxBendValue), RoundingMode.HALF_UP).intValue();
		return y + constants.tailHeight / 3 - bendOffset;
	}

	private void addBendValueIcon(final EditorNoteDrawingData note, final int x, final int y,
			final BigDecimal bendValue) {
		final String text = "ノ" + formatBendValue(bendValue);
		final ShapeSize expectedIconSize = getExpectedSize(data.g, bendValueFont, text);
		final int minBendXAfterHead = noteHeight / 2 + expectedIconSize.width / 2;

		Position2D iconPosition;
		if (x > note.x + minBendXAfterHead) {
			iconPosition = new Position2D(x, y - constants.tailHeight / 2);
		} else {
			final int bendY = y - noteHeight / 2 - expectedIconSize.height / 2;
			iconPosition = new Position2D(x, bendY);
		}

		final Color backgroundColor = getStringBasedColor(StringColorLabelType.LANE, note.string, data.strings).darker()
				.darker();
		final DrawableShape bendValueIcon = new CenteredTextWithBackground(iconPosition, bendValueFont, text,
				Color.WHITE, backgroundColor);
		data.bendValues.add(bendValueIcon);
	}

	public void addBendValues(final EditorNoteDrawingData note, final int y) {
		if (note.bendValues == null || note.bendValues.isEmpty()) {
			return;
		}

		boolean linesDrawn = false;
		Position2D lastBendLinePosition = new Position2D(note.x, getBendLineY(y, BigDecimal.ZERO));
		for (final EditorBendValueDrawingData bendValue : note.bendValues) {
			final Position2D lineTo = new Position2D(bendValue.x, getBendLineY(y, bendValue.bendValue));
			if (bendValue.x == note.x) {
				if (!note.linkPrevious || note.bendValues.size() > 1) {
					data.noteTails.add(new Line(lastBendLinePosition, lineTo, Color.WHITE, 2));
					addBendValueIcon(note, bendValue.x, lineTo.y, bendValue.bendValue);
				}
				lastBendLinePosition = lineTo.move(1, 0);
				linesDrawn = true;

				continue;
			}

			data.noteTails.add(new Line(lastBendLinePosition, lineTo, Color.WHITE, 2));
			addBendValueIcon(note, bendValue.x, lineTo.y, bendValue.bendValue);
			linesDrawn = true;
			lastBendLinePosition = lineTo.move(1, 0);
		}

		if (linesDrawn) {
			data.noteTails.add(new Line(lastBendLinePosition,
					new Position2D(note.x + note.length - 2, lastBendLinePosition.y), Color.WHITE, 2));
		}
	}
}
