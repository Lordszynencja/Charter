package log.charter.gui.chartPanelDrawers.common.waveform;

import static java.lang.Math.max;
import static java.lang.Math.min;
import static log.charter.gui.chartPanelDrawers.common.waveform.WaveformMap.getSpanForLevel;
import static log.charter.util.ScalingUtils.positionToX;
import static log.charter.util.ScalingUtils.xToPosition;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.List;

import log.charter.data.config.ChartPanelColors.ColorLabel;
import log.charter.data.config.ZoomUtils;
import log.charter.gui.ChartPanel;
import log.charter.gui.chartPanelDrawers.common.DrawerUtils.DrawerConstants;
import log.charter.gui.chartPanelDrawers.data.FrameData;
import log.charter.gui.chartPanelDrawers.drawableShapes.QualitySettingsFor2D;
import log.charter.gui.components.toolbar.ChartToolbar;
import log.charter.services.data.ProjectAudioHandler;
import log.charter.services.editModes.EditMode;
import log.charter.services.editModes.ModeManager;
import log.charter.sound.data.AudioData;
import log.charter.util.collections.Pair;

public class WaveFormDrawer {
	private static class Constants {
		public final int middle;
		public final int height;

		public Constants(final DrawerConstants constants) {
			middle = (constants.lanesBottom + constants.lanesTop) / 2;
			height = (int) ((constants.lanesBottom - constants.lanesTop) / 2.05);
		}
	}

	private ChartToolbar chartToolbar;
	private ModeManager modeManager;
	private ProjectAudioHandler projectAudioHandler;

	private WaveformMap map = null;
	private boolean drawWaveForm;
	private boolean showRMS;

	public void toggle() {
		drawWaveForm = !drawWaveForm;
		chartToolbar.updateValues();
	}

	public void recalculateMap() {
		map = null;
		new Thread(() -> map = new WaveformMap(projectAudioHandler.getAudio())).start();
	}

	public void toggleRMS() { //
		showRMS = !showRMS;
		chartToolbar.updateValues();
	}

	public boolean rms() { //
		return showRMS;
	}

	public boolean drawing() {
		return drawWaveForm || modeManager.getMode() == EditMode.TEMPO_MAP;
	}

	private void setQuickRendering(final Graphics2D g) {
		g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
		g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
		g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_SPEED);
		g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_OFF);
	}

	private void drawFromMap(final Constants constants, final FrameData frameData) {
		final WaveformMap map = this.map;
		if (map == null) {
			return;
		}

		final Graphics2D g = frameData.g;
		final double time = frameData.time;
		setQuickRendering(g);

		final Pair<Integer, List<WaveformInformation>> level = map.getLevel(1 / ZoomUtils.zoom);
		final int timeSpan = getSpanForLevel(level.a);

		final int width = frameData.panelWidth;
		final int start = max(0, (int) (xToPosition(0, time) / timeSpan));
		final int end = min(level.b.size() - 1, (int) (xToPosition(width, time) / timeSpan));

		final int[] heights = new int[width];
		final boolean[] rms = new boolean[width];

		for (int i = start; i <= end; i++) {
			final WaveformInformation information = level.b.get(i);
			final int x = positionToX(i * timeSpan, time);
			if (x < 0 || x >= width) {
				continue;
			}

			final int height = (int) (information.height * constants.height);
			heights[x] = max(heights[x], height);
			rms[x] |= showRMS && information.rms;
		}

		final Color normalColor = ColorLabel.WAVEFORM_COLOR.color();
		final Color highIntensityColor = ColorLabel.WAVEFORM_RMS_COLOR.color();
		final int xStart = max(0, positionToX(0, time));
		final int xEnd = min(width - 1, positionToX(projectAudioHandler.audioLengthMs(), time));
		for (int x = xStart; x <= xEnd; x++) {
			g.setColor(rms[x] ? highIntensityColor : normalColor);
			final int height = heights[x];

			if (height > 0) {
				g.fillRect(x, constants.middle - height, 1, 2 * height + 1);
			} else {
				g.fillRect(x, constants.middle, 1, 1);
			}
		}

		QualitySettingsFor2D.setQuality(g);
	}

	private void drawFull(final Constants constants, final ChartPanel chartPanel, final Graphics g, final double time) {
		final AudioData audio = projectAudioHandler.getAudio();
		final float timeToFrameMultiplier = audio.format.getFrameRate() / 1000;

		int start = (int) (xToPosition(0, time) * timeToFrameMultiplier);
		start = max(1, start);
		int end = (int) (xToPosition(chartPanel.getWidth(), time) * timeToFrameMultiplier);
		end = min(audio.frames(), end);

		float sample = audio.getSample(start, 0);

		int x0 = 0;
		int x1 = positionToX((int) ((start - 1) / timeToFrameMultiplier), time);
		int y0 = 0;
		int y1 = (int) (sample * constants.height);
		final RMSCalculator rmsCalculator = new RMSCalculator((int) timeToFrameMultiplier);

		final Color normalColorZoomed = ColorLabel.WAVEFORM_COLOR.colorWithAlpha(32);
		final Color highIntensityColorZoomed = ColorLabel.WAVEFORM_RMS_COLOR.colorWithAlpha(64);

		for (int frame = start; frame < end; frame++) {
			sample = audio.getSample(frame, 0);
			x0 = x1;
			x1 = positionToX(frame / timeToFrameMultiplier, time);
			y0 = y1;
			y1 = (int) (sample * constants.height);

			rmsCalculator.addValue(sample);

			g.setColor(rmsCalculator.getRMS() > 4 ? highIntensityColorZoomed : normalColorZoomed);
			g.drawLine(x0, constants.middle + y0, x1, constants.middle + y1);
		}
	}

	public void draw(final FrameData frameData) {
		if (!drawing()) {
			return;
		}

		final Constants constants = new Constants(frameData.constants);

		if (ZoomUtils.zoom > 10) {
			drawFull(constants, frameData.chartPanel, frameData.g, frameData.time);
		} else {
			drawFromMap(constants, frameData);
		}
	}
}
