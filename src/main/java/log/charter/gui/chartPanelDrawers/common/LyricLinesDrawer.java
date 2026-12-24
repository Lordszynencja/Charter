package log.charter.gui.chartPanelDrawers.common;

import static log.charter.util.ScalingUtils.positionToX;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;

import log.charter.data.ChartData;
import log.charter.data.config.ChartPanelColors.ColorLabel;
import log.charter.data.config.GraphicalConfig;
import log.charter.data.song.BeatsMap.ImmutableBeatsMap;
import log.charter.data.song.vocals.Vocal;
import log.charter.data.song.vocals.Vocal.VocalFlag;
import log.charter.data.song.vocals.VocalPath;
import log.charter.gui.ChartPanel;
import log.charter.gui.chartPanelDrawers.common.DrawerUtils.DrawerConstants;
import log.charter.gui.chartPanelDrawers.data.FrameData;
import log.charter.gui.chartPanelDrawers.drawableShapes.DrawableShape;
import log.charter.gui.chartPanelDrawers.drawableShapes.DrawableShapeList;
import log.charter.gui.chartPanelDrawers.drawableShapes.ShapePositionWithSize;
import log.charter.gui.chartPanelDrawers.drawableShapes.Text;
import log.charter.services.editModes.EditMode;
import log.charter.util.data.Position2D;

public class LyricLinesDrawer {
	private static class VocalLinesDrawingData {
		private final int height = GraphicalConfig.chartTextHeight * 2;
		private final Font lyricLineFont = new Font(Font.DIALOG, Font.ITALIC | Font.BOLD, height - 3);

		private final DrawerConstants constants;

		private final DrawableShapeList backgrounds = new DrawableShapeList();
		private final DrawableShapeList texts = new DrawableShapeList();

		public VocalLinesDrawingData(final DrawerConstants constants) {
			this.constants = constants;
		}

		public void addLyricLine(final String text, final int x, final int lengthPx, final Color color) {
			final ShapePositionWithSize backgroundPosition = new ShapePositionWithSize(x, constants.lyricLinesY,
					lengthPx, height);
			backgrounds.add(DrawableShape.filledRoundRectangle(backgroundPosition,
					ColorLabel.VOCAL_LINE_BACKGROUND.color(), height / 2));

			final Position2D textPosition = new Position2D(x + height / 5, constants.lyricLinesY + 2);
			texts.add(new Text(textPosition, lyricLineFont, text, color));
		}

		public void draw(final Graphics2D g) {
			backgrounds.draw(g);
			texts.draw(g);
		}
	}

	private ChartData chartData;
	private ChartPanel chartPanel;

	public void draw(final FrameData frameData) {
		if (frameData.chartPanel.editPlace().editMode == EditMode.EMPTY) {
			return;
		}

		final VocalLinesDrawingData drawingData = new VocalLinesDrawingData(frameData.constants);
		String currentLine = "";
		boolean started = false;
		int x = 0;
		final int width = chartPanel.getWidth();
		final ImmutableBeatsMap beats = chartData.beats();
		final VocalPath vocalPath = chartData.vocals(frameData.chartPanel.editPlace());

		for (final Vocal vocal : vocalPath.vocals) {
			if (!started) {
				started = true;
				x = positionToX(vocal.position(beats), frameData.time);
				if (x > width) {
					break;
				}
			}

			currentLine += vocal.text();
			if (vocal.flag() != VocalFlag.WORD_PART) {
				currentLine += " ";
			}

			if (vocal.flag() == VocalFlag.PHRASE_END) {
				final int endX = positionToX(vocal.endPosition(beats), frameData.time);
				if (endX >= 0) {
					drawingData.addLyricLine(currentLine, x, positionToX(vocal.endPosition(beats), frameData.time) - x,
							vocalPath.color);
				}
				currentLine = "";
				started = false;
			}
		}

		drawingData.draw(frameData.g);
	}
}
