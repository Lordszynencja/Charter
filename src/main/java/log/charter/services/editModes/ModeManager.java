package log.charter.services.editModes;

import java.util.HashMap;
import java.util.Map;

import log.charter.data.ChartData;
import log.charter.gui.CharterFrame;
import log.charter.gui.components.simple.ChartMap;
import log.charter.gui.components.tabs.chordEditor.ChordTemplatesEditorTab;
import log.charter.gui.components.toolbar.ChartToolbar;
import log.charter.gui.components.utils.TitleUpdater;
import log.charter.gui.menuHandlers.CharterMenuBar;
import log.charter.services.CharterContext;
import log.charter.services.CharterContext.Initiable;
import log.charter.services.audio.AudioHandler;
import log.charter.services.data.selection.SelectionManager;

public class ModeManager implements Initiable {
	private AudioHandler audioHandler;
	private ChartData chartData;
	private ChartMap chartMap;
	private CharterContext charterContext;
	private CharterFrame charterFrame;
	private CharterMenuBar charterMenuBar;
	private ChartToolbar chartToolbar;
	private ChordTemplatesEditorTab chordTemplatesEditorTab;
	private SelectionManager selectionManager;
	private TitleUpdater titleUpdater;

	private EditMode editMode = EditMode.EMPTY;

	private final EmptyModeHandler emptyModeHandler = new EmptyModeHandler();
	private final GuitarModeHandler guitarModeHandler = new GuitarModeHandler();
	private final TempoMapModeHandler tempoMapModeHandler = new TempoMapModeHandler();
	private final ShowlightsModeHandler showlightsModeHandler = new ShowlightsModeHandler();
	private final VocalModeHandler vocalModeHandler = new VocalModeHandler();

	private final Map<EditMode, ModeHandler> modeHandlers = new HashMap<>();

	public ModeManager() {
		modeHandlers.put(EditMode.EMPTY, emptyModeHandler);
		modeHandlers.put(EditMode.GUITAR, guitarModeHandler);
		modeHandlers.put(EditMode.SHOWLIGHTS, showlightsModeHandler);
		modeHandlers.put(EditMode.TEMPO_MAP, tempoMapModeHandler);
		modeHandlers.put(EditMode.VOCALS, vocalModeHandler);
	}

	@Override
	public void init() {
		charterContext.initObject(guitarModeHandler);
		charterContext.initObject(showlightsModeHandler);
		charterContext.initObject(tempoMapModeHandler);
		charterContext.initObject(vocalModeHandler);
	}

	public ModeHandler getHandler(final EditMode editMode) {
		return modeHandlers.get(editMode);
	}

	public void setMode(final EditMode editMode) {
		if (editMode == this.editMode) {
			return;
		}

		audioHandler.stopMusic();
		selectionManager.clear();

		this.editMode = editMode;

		chartToolbar.updateValues();
		charterMenuBar.refreshMenus();
		charterFrame.updateSizes();
		titleUpdater.updateTitle();
		chartMap.redraw();
		chordTemplatesEditorTab.refreshTemplates();
	}

	public void resetVocalPath() {
		audioHandler.stopMusic();
		selectionManager.clear();

		chartData.currentArrangement = -1;
		chartData.currentLevel = 0;
		editMode = EditMode.VOCALS;

		chartToolbar.updateValues();
		charterMenuBar.refreshMenus();
		charterFrame.updateSizes();
		titleUpdater.updateTitle();
		chartMap.redraw();
		chordTemplatesEditorTab.refreshTemplates();
	}

	public void setVocalPath(final int vocalPathId) {
		if (vocalPathId == chartData.currentVocals && editMode == EditMode.VOCALS) {
			return;
		}

		audioHandler.stopMusic();
		selectionManager.clear();

		chartData.currentVocals = vocalPathId;
		chartData.currentArrangement = -1;
		chartData.currentLevel = 0;
		editMode = EditMode.VOCALS;

		chartToolbar.updateValues();
		charterMenuBar.refreshMenus();
		charterFrame.updateSizes();
		titleUpdater.updateTitle();
		chartMap.redraw();
		chordTemplatesEditorTab.refreshTemplates();
	}

	public void resetArrangement() {
		audioHandler.stopMusic();
		selectionManager.clear();

		chartData.currentLevel = 0;
		editMode = EditMode.GUITAR;

		chartToolbar.updateValues();
		charterMenuBar.refreshMenus();
		charterFrame.updateSizes();
		titleUpdater.updateTitle();
		chartMap.redraw();
		chordTemplatesEditorTab.refreshTemplates();
	}

	public void setArrangement(final int arrangementId) {
		if (arrangementId == chartData.currentArrangement && editMode == EditMode.GUITAR) {
			return;
		}

		audioHandler.stopMusic();
		selectionManager.clear();

		chartData.currentArrangement = arrangementId;
		chartData.currentLevel = 0;
		editMode = EditMode.GUITAR;

		chartToolbar.updateValues();
		charterMenuBar.refreshMenus();
		charterFrame.updateSizes();
		titleUpdater.updateTitle();
		chartMap.redraw();
		chordTemplatesEditorTab.refreshTemplates();
	}

	public void setLevel(final int level) {
		if (chartData.currentLevel == level) {
			return;
		}

		audioHandler.stopMusic();
		selectionManager.clear();

		chartData.currentLevel = level;

		charterMenuBar.refreshMenus();
		chartMap.redraw();
	}

	public void reloadCurrent() {
		audioHandler.stopMusic();
		selectionManager.clear();
		chartToolbar.updateValues();
		charterMenuBar.refreshMenus();
		charterFrame.updateSizes();
		titleUpdater.updateTitle();
		chartMap.redraw();
		chordTemplatesEditorTab.refreshTemplates();
	}

	public EditMode getMode() {
		return editMode;
	}

	public boolean modeIs(final EditMode... modes) {
		for (final EditMode mode : modes) {
			if (mode == editMode) {
				return true;
			}
		}

		return false;
	}

	public void clearNumbers() {
		modeHandlers.values().forEach(ModeHandler::clearNumbers);
	}

	public TempoMapModeHandler getTempoMapModeHandler() {
		return tempoMapModeHandler;
	}

	public GuitarModeHandler getGuitarModeHandler() {
		return guitarModeHandler;
	}
}
