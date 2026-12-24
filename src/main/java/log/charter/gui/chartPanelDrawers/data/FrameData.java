package log.charter.gui.chartPanelDrawers.data;

import java.awt.Graphics2D;
import java.util.List;
import java.util.Map;

import log.charter.data.song.Arrangement;
import log.charter.data.song.BeatsMap.ImmutableBeatsMap;
import log.charter.data.song.Level;
import log.charter.data.song.Showlight;
import log.charter.data.song.position.virtual.IVirtualConstantPosition;
import log.charter.data.song.vocals.VocalPath;
import log.charter.data.types.PositionType;
import log.charter.gui.ChartPanel;
import log.charter.gui.chartPanelDrawers.common.DrawerUtils.DrawerConstants;
import log.charter.services.data.selection.ISelectionAccessor;
import log.charter.util.collections.Pair;

public class FrameData {
	public final DrawerConstants constants;
	public final ImmutableBeatsMap beats;
	public final ChartPanel chartPanel;
	public final Map<Integer, Double> bookmarks;
	public final List<Showlight> showlights;
	public final List<Showlight> showlightsFog;
	public final List<Showlight> showlightsBeam;
	public final List<Showlight> showlightsLaser;
	public final VocalPath vocals;
	public final Arrangement arrangement;
	public final Level level;
	public final Pair<Double, Double> repeaterSpan;
	public final ISelectionAccessor<? extends IVirtualConstantPosition> selection;
	public final PositionType emptySelection;
	public final double time;
	public final double songLength;
	public final Graphics2D g;
	public final int panelWidth;
	public final HighlightData highlightData;
	public final boolean ctrlPressed;

	public FrameData(final DrawerConstants constants, final ImmutableBeatsMap beats, final ChartPanel chartPanel,
			final Map<Integer, Double> bookmarks, final List<Showlight> showlights, final List<Showlight> showlightsFog,
			final List<Showlight> showlightsBeam, final List<Showlight> showlightsLaser, final VocalPath vocals,
			final Arrangement arrangement, final Level level, final Pair<Double, Double> repeaterSpan,
			final ISelectionAccessor<? extends IVirtualConstantPosition> selection, final PositionType emptySelection,
			final double time, final double songLength, final Graphics2D g, final int panelWidth,
			final HighlightData highlightData, final boolean ctrlPressed) {
		this.constants = constants;
		this.beats = beats;
		this.chartPanel = chartPanel;
		this.bookmarks = bookmarks;
		this.showlights = showlights;
		this.showlightsFog = showlightsFog;
		this.showlightsBeam = showlightsBeam;
		this.showlightsLaser = showlightsLaser;
		this.vocals = vocals;
		this.arrangement = arrangement;
		this.level = level;
		this.repeaterSpan = repeaterSpan;
		this.selection = selection;
		this.emptySelection = emptySelection;
		this.time = time;
		this.songLength = songLength;
		this.g = g;
		this.panelWidth = panelWidth;
		this.highlightData = highlightData;
		this.ctrlPressed = ctrlPressed;
	}

	public FrameData spawnSubData(final Graphics2D g) {
		return new FrameData(constants, beats, chartPanel, bookmarks, showlights, showlightsFog, showlightsBeam,
				showlightsLaser, vocals, arrangement, level, repeaterSpan, selection, emptySelection, time, songLength,
				g, panelWidth, highlightData, ctrlPressed);
	}

}
