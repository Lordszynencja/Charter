package log.charter.gui.chartPanelDrawers;

import static log.charter.gui.chartPanelDrawers.common.DrawerUtils.constants;

import java.awt.Graphics2D;

import log.charter.data.ChartData;
import log.charter.gui.ChartPanel;
import log.charter.gui.chartPanelDrawers.common.LyricLinesDrawer;
import log.charter.gui.chartPanelDrawers.data.FrameData;
import log.charter.gui.chartPanelDrawers.data.HighlightData;
import log.charter.gui.chartPanelDrawers.instruments.ShowlightsDrawer;
import log.charter.gui.chartPanelDrawers.instruments.TempoMapDrawer;
import log.charter.gui.chartPanelDrawers.instruments.VocalsDrawer;
import log.charter.gui.chartPanelDrawers.instruments.guitar.GuitarDrawer;
import log.charter.gui.chartPanelDrawers.instruments.guitar.GuitarDrawerUtils;
import log.charter.services.CharterContext;
import log.charter.services.CharterContext.Initiable;
import log.charter.services.RepeatManager;
import log.charter.services.data.ProjectAudioHandler;
import log.charter.services.data.selection.SelectionManager;
import log.charter.services.mouseAndKeyboard.HighlightManager;
import log.charter.services.mouseAndKeyboard.KeyboardHandler;

public class ArrangementDrawer implements Initiable {
	private CharterContext charterContext;
	private ChartData chartData;
	private GuitarDrawerUtils guitarDrawerUtils;
	private HighlightManager highlightManager;
	private KeyboardHandler keyboardHandler;
	private ProjectAudioHandler projectAudioHandler;
	private RepeatManager repeatManager;
	private SelectionManager selectionManager;

	private final GuitarDrawer guitarDrawer = new GuitarDrawer();
	private final LyricLinesDrawer lyricLinesDrawer = new LyricLinesDrawer();
	private final TempoMapDrawer tempoMapDrawer = new TempoMapDrawer();
	private final ShowlightsDrawer showlightsDrawer = new ShowlightsDrawer();
	private final VocalsDrawer vocalsDrawer = new VocalsDrawer();

	@Override
	public void init() {
		charterContext.initObject(guitarDrawer);
		guitarDrawer.lyricLinesDrawer(lyricLinesDrawer);
		charterContext.initObject(lyricLinesDrawer);
		charterContext.initObject(tempoMapDrawer);
		tempoMapDrawer.guitarDrawer(guitarDrawer);
		tempoMapDrawer.lyricLinesDrawer(lyricLinesDrawer);
		charterContext.initObject(showlightsDrawer);
		charterContext.initObject(vocalsDrawer);
		vocalsDrawer.lyricLinesDrawer(lyricLinesDrawer);
	}

	private HighlightData generateHighlightData(final ChartPanel chartPanel, final double time) {
		return HighlightData.getCurrentHighlight(time, chartData, chartPanel, guitarDrawerUtils, highlightManager,
				keyboardHandler, selectionManager);
	}

	private FrameData generateFrameData(final ChartPanel chartPanel, final Graphics2D g, final double time) {
		return new FrameData(constants(chartData, chartPanel.editPlace()), //
				chartData.beats().getClone().immutable, //
				chartPanel, //
				chartData.songChart.bookmarks, //
				chartData.showlights(), //
				chartData.showlightsFog(), //
				chartData.showlightsBeam(), //
				chartData.showlightsLaser(), //
				chartData.vocals(chartPanel.editPlace()), //
				chartData.arrangement(chartPanel.editPlace()), //
				chartData.level(chartPanel.editPlace()), //
				repeatManager.repeatSpan(), //
				selectionManager.selectedAccessor(chartPanel.editPlace()), //
				selectionManager.selectedEmpty(chartPanel.editPlace()), //
				time, //
				projectAudioHandler.audioLengthMs(), //
				g, //
				chartPanel.getWidth(), //
				generateHighlightData(chartPanel, time), //
				keyboardHandler.ctrl());
	}

	public void draw(final ChartPanel chartPanel, final Graphics2D g, final double time) {
		final FrameData frameData = generateFrameData(chartPanel, g, time);

		switch (chartPanel.editPlace().editMode) {
			case TEMPO_MAP -> tempoMapDrawer.draw(frameData);
			case SHOWLIGHTS -> showlightsDrawer.draw(frameData);
			case VOCALS -> vocalsDrawer.draw(frameData);
			case GUITAR -> guitarDrawer.draw(frameData);
			default -> {}
		}
	}

}
