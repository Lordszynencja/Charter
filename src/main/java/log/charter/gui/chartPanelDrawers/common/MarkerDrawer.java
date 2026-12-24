package log.charter.gui.chartPanelDrawers.common;

import static log.charter.data.config.GraphicalConfig.chartTextHeight;

import java.awt.BasicStroke;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Polygon;

import log.charter.data.ChartData;
import log.charter.data.config.ChartPanelColors.ColorLabel;
import log.charter.data.config.GraphicalConfig;
import log.charter.gui.chartPanelDrawers.common.DrawerUtils.DrawerConstants;
import log.charter.gui.chartPanelDrawers.drawableShapes.TextWithBackground;
import log.charter.services.editModes.EditMode.EditPlace;
import log.charter.util.data.Position2D;

public class MarkerDrawer {
	private static class Constants {
		public final DrawerConstants base;
		public final int arrowSize;
		public final Font font;

		public Constants(final DrawerConstants base) {
			this.base = base;
			arrowSize = base.beatTextY / 2;
			font = new Font(Font.DIALOG, Font.PLAIN, chartTextHeight);
		}
	}

	private Constants constants(final EditPlace editPlace) {
		return new Constants(DrawerUtils.constants(chartData, editPlace));
	}

	private ChartData chartData;

	private void drawLine(final Constants constants, final Graphics2D g, final int x) {
		g.setStroke(new BasicStroke(1));
		g.drawLine(x, constants.base.beatTextY - 5, x, constants.base.lanesBottom);
	}

	private void drawArrow(final Constants constants, final Graphics2D g, final int x) {
		final int x0 = x - constants.arrowSize / 2;
		final int x1 = x;
		final int x2 = x + 1;
		final int x3 = x2 + constants.arrowSize / 2;

		final Polygon arrowhead = new Polygon();
		arrowhead.addPoint(x0, constants.base.beatTextY / 3);
		arrowhead.addPoint(x3, constants.base.beatTextY / 3);
		arrowhead.addPoint(x1, constants.base.beatTextY);
		arrowhead.addPoint(x2, constants.base.beatTextY);
		g.fillPolygon(arrowhead);
	}

	private void drawTime(final Constants constants, final Graphics2D g, final int x, final double time) {
		final int hours = (int) (time / 3_600_000);
		final int minutes = ((int) (time / 60_000)) % 60;
		final int seconds = ((int) time / 1000) % 60;
		final int miliseconds = ((int) time) % 1000;

		final Position2D position = new Position2D(x + constants.arrowSize / 2 + 2, 2);
		final String timeString = "%d:%02d:%02d.%03d".formatted(hours, minutes, seconds, miliseconds);

		new TextWithBackground(position, constants.font, timeString, ColorLabel.MARKER_TIME,
				ColorLabel.MARKER_TIME_BACKGROUND).draw(g);
	}

	public void draw(final EditPlace editPlace, final Graphics g, final double time) {
		final Constants constants = constants(editPlace);

		final int x = GraphicalConfig.markerOffset;

		g.setColor(ColorLabel.MARKER.color());

		final Graphics2D g2 = (Graphics2D) g;
		drawLine(constants, g2, x);
		drawArrow(constants, g2, x);
		drawTime(constants, g2, x, time);
	}
}
