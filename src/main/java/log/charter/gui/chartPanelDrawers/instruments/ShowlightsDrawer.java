package log.charter.gui.chartPanelDrawers.instruments;

import static java.lang.Math.abs;
import static java.lang.Math.min;
import static java.lang.Math.pow;
import static java.lang.Math.sin;
import static log.charter.gui.chartPanelDrawers.drawableShapes.DrawableShape.strokedRectangle;
import static log.charter.util.ScalingUtils.positionToX;
import static log.charter.util.ScalingUtils.xToPosition;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Shape;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import log.charter.data.config.ChartPanelColors.ColorLabel;
import log.charter.data.song.Showlight;
import log.charter.data.song.Showlight.ShowlightType;
import log.charter.data.types.PositionType;
import log.charter.gui.ChartPanel;
import log.charter.gui.chartPanelDrawers.common.BeatsDrawer;
import log.charter.gui.chartPanelDrawers.common.DrawerUtils.DrawerConstants;
import log.charter.gui.chartPanelDrawers.common.waveform.WaveFormDrawer;
import log.charter.gui.chartPanelDrawers.data.FrameData;
import log.charter.gui.chartPanelDrawers.drawableShapes.ShapePositionWithSize;
import log.charter.gui.chartPanelDrawers.drawableShapes.ShapeSize;
import log.charter.gui.chartPanelDrawers.drawableShapes.TextWithBackground;
import log.charter.services.data.selection.ISelectionAccessor;
import log.charter.util.ColorUtils;
import log.charter.util.data.Position2D;

public class ShowlightsDrawer {
	private static final Map<ShowlightType, BufferedImage> showlightTextures = new HashMap<>();

	private static BufferedImage generateFogTexture(final Constants constants, final Color color) {
		final BufferedImage img = new BufferedImage(constants.textureWidth, constants.base.laneHeight,
				BufferedImage.TYPE_INT_RGB);

		for (int y = 0; y < constants.base.laneHeight; y++) {
			final double yMultiplier = 0.25 * sin(y * Math.PI * 2 / constants.base.laneHeight);
			for (int x = 0; x < constants.textureWidth; x++) {
				final double multiplier = 0.4
						- abs(0.5 * sin(x * Math.PI * 2 / constants.textureWidth) + yMultiplier) * 0.2;
				final Color c = ColorUtils.multiplyColor(color, multiplier);
				img.setRGB(x, y, c.getRGB());
			}
		}

		return img;
	}

	private static BufferedImage generateBeamTexture(final Constants constants, final Color color) {
		final BufferedImage img = new BufferedImage(constants.textureWidth, constants.base.laneHeight,
				BufferedImage.TYPE_INT_RGB);

		for (int y = 0; y < constants.base.laneHeight; y++) {
			final double yMultiplier = 0.25 * sin(y * Math.PI * 2 / constants.base.laneHeight);
			for (int x = 0; x < constants.textureWidth; x++) {
				final double multiplier = pow(0.5 * sin(x * Math.PI * 2 / constants.textureWidth) + yMultiplier, 2);
				final Color c = ColorUtils.multiplyColor(color, multiplier);
				img.setRGB(x, y, c.getRGB());
			}
		}

		return img;
	}

	private static BufferedImage generateExtendedBeamTexture(final Constants constants, final Color color) {
		final BufferedImage img = new BufferedImage(constants.textureWidth, constants.base.laneHeight,
				BufferedImage.TYPE_INT_RGB);

		for (int y = 0; y < constants.base.laneHeight; y++) {
			final double yMultiplier = 0.25 * abs(sin(y * Math.PI * 2 / constants.base.laneHeight));
			for (int x = 0; x < constants.textureWidth; x++) {
				final double multiplier = pow(0.5 * abs(sin(x * Math.PI * 2 / constants.textureWidth)) + yMultiplier,
						2);
				final Color c = ColorUtils.multiplyColor(color, multiplier);
				img.setRGB(x, y, c.getRGB());
			}
		}

		return img;
	}

	private static BufferedImage generateLaserTexture(final Constants constants, final Color color) {
		final BufferedImage img = new BufferedImage(constants.textureWidth, constants.base.laneHeight,
				BufferedImage.TYPE_INT_ARGB);
		final Graphics2D graphics = img.createGraphics();
		graphics.setColor(color);
		graphics.drawLine(constants.textureWidth / 6, 0, constants.textureWidth / 3, constants.base.laneHeight);
		graphics.drawLine(constants.textureWidth * 5 / 6, 0, constants.textureWidth * 2 / 3, constants.base.laneHeight);

		return img;
	}

	private static class Constants {
		private final DrawerConstants base;
		private final int textureWidth;
		private final int fogLaneY;
		private final int fogLabelY;
		private final int beamLaneY;
		private final int beamLabelY;

		private final int labelTextSpace = 2;
		private final Font labelFont;

		public Constants(final DrawerConstants base) {
			this.base = base;

			textureWidth = base.laneHeight * 2;
			fogLaneY = base.lanesTop + base.laneHeight / 3;
			fogLabelY = base.lanesTop + base.laneHeight * 2 / 3;
			beamLaneY = base.lanesTop + base.laneHeight * 5 / 3;
			beamLabelY = base.lanesTop + base.laneHeight * 6 / 3;

			labelFont = new Font(Font.SANS_SERIF, Font.BOLD, base.laneHeight / 4);
		}
	}

	private static BufferedImage generateTexture(final Constants constants, final ShowlightType type) {
		if (type.isFog) {
			return generateFogTexture(constants, type.color);
		}
		if (type.isExtendedBeam) {
			return generateExtendedBeamTexture(constants, type.color);
		}
		if (type.isBeam) {
			return generateBeamTexture(constants, type.color);
		}

		return generateLaserTexture(constants, type.color);
	}

	public static void reloadGraphics() {
		showlightTextures.clear();
	}

	private static BufferedImage getTexture(final Constants constants, final ShowlightType type) {
		if (!showlightTextures.containsKey(type)) {
			showlightTextures.put(type, generateTexture(constants, type));
		}

		return showlightTextures.get(type);
	}

	private BeatsDrawer beatsDrawer;
	private ChartPanel chartPanel;
	private WaveFormDrawer waveFormDrawer;

	private void drawTextureFromTo(final Constants constants, final Graphics2D g, final double timeFrom, final int x0,
			final int x1, final int y, final ShowlightType type) {
		final int w = x1 - x0;
		if (w <= 0) {
			return;
		}

		final BufferedImage texture = getTexture(constants, type);
		if (texture == null) {
			return;
		}

		final Shape previousClip = g.getClip();
		g.setClip(x0, y, x1 - x0, constants.base.laneHeight);

		int x = x0 - x0 % constants.textureWidth - positionToX(timeFrom) % constants.textureWidth
				- constants.textureWidth;
		while (x < x1) {
			g.drawImage(texture, null, x, y);
			x += constants.textureWidth;
		}

		g.setClip(previousClip);
	}

	private void drawShowlights(final Constants constants, final FrameData frameData, final List<Showlight> showlights,
			final ShowlightType defaultValue, final int width, final int y, final double timeFrom,
			final double timeTo) {
		int x = Math.max(0, positionToX(0, frameData.time));
		ShowlightType type = defaultValue;
		for (final Showlight showlight : showlights) {
			final double position = showlight.position(frameData.beats);
			final int newX = positionToX(position, frameData.time);
			if (position > timeFrom) {
				drawTextureFromTo(constants, frameData.g, timeFrom, x, min(newX, width), y, type);

				if (position > timeTo) {
					return;
				}
			}

			x = newX;
			for (final ShowlightType nextType : showlight.types) {
				type = nextType;
			}
		}

		final int endX = positionToX(frameData.songLength, frameData.time);
		drawTextureFromTo(constants, frameData.g, timeFrom, x, min(endX, width), y, type);
	}

	private void drawShowlightMarkers(final Constants constants, final FrameData frameData, final int width,
			final double timeFrom, final double timeTo) {
		frameData.g.setColor(new Color(160, 160, 160));
		for (final Showlight showlight : frameData.showlights) {
			final double position = showlight.position(frameData.beats);
			final int x = positionToX(position, frameData.time);
			if (position < timeFrom) {
				continue;
			}
			if (position > timeTo) {
				return;
			}

			frameData.g.drawLine(x, constants.base.lanesTop, x, constants.base.lanesTop + constants.base.lanesHeight);
		}
	}

	private void splitShowlights(final List<Showlight> showlights, final List<Showlight> fog,
			final List<Showlight> nonFog) {
		for (final Showlight showlight : showlights) {
			final List<ShowlightType> fogTypes = new ArrayList<>();
			final List<ShowlightType> nonFogTypes = new ArrayList<>();
			for (final ShowlightType type : showlight.types) {
				(type.isFog ? fogTypes : nonFogTypes).add(type);
			}

			if (!fogTypes.isEmpty()) {
				fog.add(new Showlight(showlight.position(), fogTypes));
			}
			if (!nonFogTypes.isEmpty()) {
				nonFog.add(new Showlight(showlight.position(), nonFogTypes));
			}
		}
	}

	private String typesToText(final List<ShowlightType> types) {
		return types.stream().map(t -> t.label.label()).collect(Collectors.joining(", "));
	}

	private void drawShowlightText(final Constants constants, final Graphics2D g, final String text, final int x,
			final int y) {
		new TextWithBackground(new Position2D(x, y), constants.labelFont, text, ColorLabel.SHOWLIGHT_LABEL_TEXT,
				ColorLabel.SHOWLIGHT_LABEL_BG, constants.labelTextSpace).draw(g);
	}

	private void drawLeftSideLabel(final Constants constants, final Graphics2D g, final Showlight showlight,
			final int nextX, final int y) {
		final String text = typesToText(showlight.types);
		final ShapeSize expectedSize = TextWithBackground.getExpectedSize(g, constants.labelFont, text,
				constants.labelTextSpace);
		final int x = min(0, nextX - expectedSize.width);
		drawShowlightText(constants, g, text, x, y);
	}

	private void drawLabels(final Constants constants, final FrameData frameData, final List<Showlight> showlights,
			final int width, final int y, final double timeFrom, final double timeTo) {
		Showlight last = null;
		boolean leftSideDrawn = false;
		for (final Showlight showlight : showlights) {
			final double position = showlight.position(frameData.beats);
			if (position > timeFrom) {
				if (position > timeTo) {
					if (!leftSideDrawn) {
						if (last != null) {
							drawLeftSideLabel(constants, frameData.g, last, width, y);
						}
					}
					return;
				}

				final String text = typesToText(showlight.types);
				final int x = positionToX(position, frameData.time);
				drawShowlightText(constants, frameData.g, text, x, y);

				if (!leftSideDrawn) {
					if (last != null) {
						drawLeftSideLabel(constants, frameData.g, last, x, y);
					}
					leftSideDrawn = true;
				}
			}

			last = showlight;
		}

		if (!leftSideDrawn) {
			if (last != null) {
				drawLeftSideLabel(constants, frameData.g, last, width, y);
			}
		}
	}

	private void drawShowlightsInfo(final Constants constants, final FrameData frameData, final int width,
			final double timeFrom, final double timeTo) {
		drawShowlightMarkers(constants, frameData, width, timeFrom, timeTo);

		final List<Showlight> fog = new ArrayList<>(frameData.showlightsFog.size());
		final List<Showlight> nonFog = new ArrayList<>(frameData.showlights.size());
		splitShowlights(frameData.showlights, fog, nonFog);
		drawLabels(constants, frameData, fog, width, constants.fogLabelY, timeFrom, timeTo);
		drawLabels(constants, frameData, nonFog, width, constants.beamLabelY, timeFrom, timeTo);
	}

	private void drawHighlight(final Constants constants, final Graphics2D g, final int x, final ColorLabel color) {
		final ShapePositionWithSize position = new ShapePositionWithSize(x - 1, constants.base.lanesTop, 2,
				constants.base.lanesHeight);
		strokedRectangle(position, color).draw(g);
	}

	@SuppressWarnings("unchecked")
	private void drawSelected(final Constants constants, final FrameData frameData, final int width,
			final double timeFrom, final double timeTo) {
		if (!frameData.selection.isSelected(frameData.chartPanel.editPlace())
				|| frameData.selection.type() != PositionType.SHOWLIGHT) {
			return;
		}

		final List<Showlight> selectedShowlights = ((ISelectionAccessor<Showlight>) frameData.selection)
				.getSelectedElements(frameData.chartPanel.editPlace());

		for (final Showlight showlight : selectedShowlights) {
			final double position = showlight.position().position(frameData.beats);
			if (position < timeFrom) {
				continue;
			}
			if (position > timeTo) {
				return;
			}

			final int x = positionToX(position, frameData.time);
			drawHighlight(constants, frameData.g, x, ColorLabel.SELECT);
		}
	}

	private void drawHighlight(final Constants constants, final FrameData frameData) {
		if (frameData.highlightData.type != PositionType.SHOWLIGHT) {
			return;
		}

		if (frameData.highlightData.id.isPresent()) {
			final Showlight showlight = frameData.showlights.get(frameData.highlightData.id.get().id);
			final int x = positionToX(showlight.position(frameData.beats), frameData.time);
			drawHighlight(constants, frameData.g, x, ColorLabel.BASE_HIGHLIGHT);
		} else {
			frameData.highlightData.highlightedNonIdPositions.forEach(highlightPosition -> {
				final int x = positionToX(highlightPosition.position, frameData.time);
				drawHighlight(constants, frameData.g, x, ColorLabel.BASE_HIGHLIGHT);
			});
		}
	}

	public void draw(final FrameData frameData) {
		final Constants constants = new Constants(frameData.constants);

		waveFormDrawer.draw(frameData);
		beatsDrawer.draw(frameData);

		final int width = chartPanel.getWidth();
		final double timeFrom = xToPosition(-1, frameData.time);
		final double timeTo = xToPosition(width + 1, frameData.time);

		drawShowlights(constants, frameData, frameData.showlightsFog, ShowlightType.FOG_GREEN, width,
				constants.fogLaneY, timeFrom, timeTo);
		drawShowlights(constants, frameData, frameData.showlightsBeam, ShowlightType.BEAMS_OFF, width,
				constants.beamLaneY, timeFrom, timeTo);
		drawShowlights(constants, frameData, frameData.showlightsLaser, ShowlightType.LASERS_OFF, width,
				constants.beamLaneY, timeFrom, timeTo);
		drawShowlightsInfo(constants, frameData, width, timeFrom, timeTo);
		drawSelected(constants, frameData, width, timeFrom, timeTo);
		drawHighlight(constants, frameData);
	}

}
