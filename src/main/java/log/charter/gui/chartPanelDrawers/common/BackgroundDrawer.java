package log.charter.gui.chartPanelDrawers.common;

import static log.charter.gui.chartPanelDrawers.drawableShapes.DrawableShape.filledRectangle;
import static log.charter.gui.chartPanelDrawers.drawableShapes.DrawableShape.lineVertical;
import static log.charter.util.ScalingUtils.positionToX;
import static log.charter.util.ScalingUtils.xToPosition;
import static log.charter.util.Utils.formatTime;

import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;

import log.charter.data.ChartData;
import log.charter.data.config.ChartPanelColors.ColorLabel;
import log.charter.gui.ChartPanel;
import log.charter.gui.chartPanelDrawers.common.DrawerUtils.DrawerConstants;
import log.charter.gui.chartPanelDrawers.drawableShapes.CenteredText;
import log.charter.gui.chartPanelDrawers.drawableShapes.ShapePositionWithSize;
import log.charter.services.data.ChartTimeHandler;
import log.charter.services.editModes.EditMode;
import log.charter.services.editModes.EditMode.EditPlace;
import log.charter.util.Utils.TimeUnit;
import log.charter.util.data.Position2D;

public class BackgroundDrawer {
	private static final int[] jumpDistances = { 100, 250, 1000, 2000, 5000, 10_000, 30_000, 60_000, 120_000, 300_000,
			600_000, 3_600_000 };

	private static class Constants {
		public final DrawerConstants constants;
		public final int nonsecondsMarkerBottom;
		public final int secondsMarkerBottom;
		public final int textY;
		public final Font timeFont;

		public Constants(final DrawerConstants constants) {
			this.constants = constants;
			nonsecondsMarkerBottom = (int) (constants.timingY * 0.8 + constants.editAreaHeight * 0.2);
			secondsMarkerBottom = (int) (constants.timingY * 0.5 + constants.editAreaHeight * 0.5);
			textY = (int) (constants.timingY * 0.35 + constants.editAreaHeight * 0.65);
			timeFont = new Font(Font.SANS_SERIF, Font.BOLD,
					(int) ((constants.editAreaHeight - constants.timingY) * 0.4));
		}
	}

	private Constants constants(final EditPlace editPlace) {
		return new Constants(DrawerUtils.constants(chartData, editPlace));
	}

	private ChartData chartData;
	private ChartTimeHandler chartTimeHandler;

	private void drawBackground(final ChartPanel chartPanel, final Graphics g) {
		g.setColor(ColorLabel.BASE_BG_0.color());
		g.fillRect(0, 0, chartPanel.getWidth(), chartPanel.getHeight());
	}

	private void drawEventPointsBackground(final Constants constants, final ChartPanel chartPanel, final Graphics g) {
		g.setColor(ColorLabel.BASE_BG_2.color());
		final int y = constants.constants.sectionNamesY;
		final int h = constants.constants.toneChangeY - y;
		g.fillRect(0, y, chartPanel.getWidth(), h);
	}

	private void drawToneChangesBackground(final Constants constants, final ChartPanel chartPanel, final Graphics g) {
		g.setColor(ColorLabel.BASE_BG_1.color());
		final int y = constants.constants.toneChangeY;
		final int h = constants.constants.fhpY - y;
		g.fillRect(0, y, chartPanel.getWidth(), h);
	}

	private void drawFHPsBackground(final Constants constants, final ChartPanel chartPanel, final Graphics g) {
		g.setColor(ColorLabel.BASE_BG_0.color());
		final int y = constants.constants.fhpY;
		final int h = constants.constants.lanesTop - y;
		g.fillRect(0, y, chartPanel.getWidth(), h);
	}

	private void drawLanesBackground(final Constants constants, final ChartPanel chartPanel, final Graphics g) {
		g.setColor(ColorLabel.LANE.color());
		g.fillRect(0, constants.constants.lanesTop, chartPanel.getWidth(),
				constants.constants.lanesBottom - constants.constants.lanesTop + 1);
	}

	private int calculateJump(final ChartPanel chartPanel, final double startTime, final double endTime) {
		final double dt = endTime - startTime;
		final int maxJumpsA = chartPanel.getWidth() / 10;
		final int maxJumpsB = chartPanel.getWidth() / 40;
		for (int i = 0; i < jumpDistances.length; i++) {
			if (dt < jumpDistances[i] * (jumpDistances[i] <= 250 ? maxJumpsA : maxJumpsB)) {
				return jumpDistances[i];
			}
		}

		return jumpDistances[jumpDistances.length - 1];
	}

	private void drawTimestamp(final Constants constants, final Graphics2D g, final double time,
			final int timestampTime) {
		final int x = positionToX(timestampTime, time);
		if (timestampTime % 1000 == 0) {
			filledRectangle(new ShapePositionWithSize(x, constants.constants.lanesBottom + 1, 1,
					constants.secondsMarkerBottom - constants.constants.lanesBottom - 1), ColorLabel.TIME_SCALE)
					.draw(g);

			final String formattedTime = formatTime(timestampTime / 1000, TimeUnit.SECONDS, TimeUnit.MINUTES,
					TimeUnit.HOURS);
			new CenteredText(new Position2D(x, constants.textY), constants.timeFont, formattedTime,
					ColorLabel.TIME_SCALE).draw(g);
		} else {
			lineVertical(x, constants.constants.lanesBottom + 1, constants.nonsecondsMarkerBottom,
					ColorLabel.TIME_SCALE).draw(g);
		}
	}

	private void drawTimeScale(final Constants constants, final ChartPanel chartPanel, final Graphics2D g,
			final double time) {
		int timestampTime = (int) xToPosition(-20, time);
		if (timestampTime < 0) {
			timestampTime = 0;
		}

		final double endTime = xToPosition(chartPanel.getWidth() + 20, time);
		final int jump = calculateJump(chartPanel, timestampTime, endTime);
		timestampTime -= timestampTime % jump;

		while (timestampTime <= endTime && timestampTime < chartTimeHandler.maxTime()) {
			drawTimestamp(constants, g, time, timestampTime);
			timestampTime += jump;
		}
	}

	private void drawStartAndEnd(final Constants constants, final Graphics2D g, final double time) {
		g.setColor(ColorLabel.MARKER.color());
		final int startX = positionToX(0, time);
		g.drawLine(startX, constants.constants.lanesTop + 30, startX, constants.constants.lanesBottom - 30);
		final int endX = positionToX(chartTimeHandler.maxTime(), time);
		g.drawLine(endX, constants.constants.lanesTop + 30, endX, constants.constants.lanesBottom - 30);
	}

	public void draw(final ChartPanel chartPanel, final Graphics2D g, final double time) {
		final Constants constants = constants(chartPanel.editPlace());

		drawBackground(chartPanel, g);

		if (chartData.isEmpty) {
			return;
		}

		if (chartPanel.editPlace().editMode == EditMode.GUITAR) {
			drawEventPointsBackground(constants, chartPanel, g);
			drawToneChangesBackground(constants, chartPanel, g);
			drawFHPsBackground(constants, chartPanel, g);
		}

		drawLanesBackground(constants, chartPanel, g);
		drawTimeScale(constants, chartPanel, g, time);
		drawStartAndEnd(constants, g, time);
	}
}
