package log.charter.services;

import static java.lang.Math.abs;
import static java.lang.Math.max;
import static java.lang.Math.min;
import static java.util.Arrays.asList;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import log.charter.data.ChartData;
import log.charter.data.config.Config;
import log.charter.data.config.Localization.Label;
import log.charter.data.config.ZoomUtils;
import log.charter.data.config.values.GridConfig;
import log.charter.data.undoSystem.UndoSystem;
import log.charter.gui.ChartPanel;
import log.charter.gui.CharterFrame;
import log.charter.gui.chartPanelDrawers.common.waveform.WaveFormDrawer;
import log.charter.gui.components.simple.ChartMap;
import log.charter.gui.components.tabs.selectionEditor.CurrentSelectionEditor;
import log.charter.gui.components.toolbar.IChartToolbar;
import log.charter.gui.components.utils.ComponentUtils;
import log.charter.io.Logger;
import log.charter.services.CharterContext.Initiable;
import log.charter.services.audio.AudioHandler;
import log.charter.services.audio.ClapsHandler;
import log.charter.services.audio.MetronomeHandler;
import log.charter.services.data.BeatsService;
import log.charter.services.data.ChartItemsHandler;
import log.charter.services.data.ChartTimeHandler;
import log.charter.services.data.GuitarSoundsHandler;
import log.charter.services.data.GuitarSoundsStatusesHandler;
import log.charter.services.data.HandShapesHandler;
import log.charter.services.data.ShowlightsHandler;
import log.charter.services.data.VocalsHandler;
import log.charter.services.data.beats.BPMDoubler;
import log.charter.services.data.beats.BPMHalver;
import log.charter.services.data.copy.CopyManager;
import log.charter.services.data.files.SongFileHandler;
import log.charter.services.data.files.newProject.NewEmptyProjectCreator;
import log.charter.services.data.selection.SelectionManager;
import log.charter.services.editModes.EditMode;
import log.charter.services.editModes.EditMode.EditPlace;
import log.charter.services.editModes.GuitarModeHandler;
import log.charter.services.editModes.ModeManager;
import log.charter.services.mouseAndKeyboard.KeyboardHandler;

public class ActionHandler implements Initiable {
	private static interface RunnableWithChartPanel {
		void runFor(ChartPanel chartPanel);
	}

	private static interface RunnableWithEditPlace {
		void runFor(EditPlace editPlace);
	}

	public static record TypingPart(int value, int part, int totalParts) {
	}

	private AudioHandler audioHandler;
	private BeatsService beatsService;
	private BPMDoubler bpmDoubler;
	private BPMHalver bpmHalver;
	private ChartData chartData;
	private CharterFrame charterFrame;
	private ChartItemsHandler chartItemsHandler;
	private ChartMap chartMap;
	private ChartTimeHandler chartTimeHandler;
	private IChartToolbar chartToolbar;
	private CharterContext charterContext;
	private ChartPanel chartPanel;
	private ClapsHandler clapsHandler;
	private CopyManager copyManager;
	private CurrentSelectionEditor currentSelectionEditor;
	private GuitarModeHandler guitarModeHandler;
	private GuitarSoundsHandler guitarSoundsHandler;
	private GuitarSoundsStatusesHandler guitarSoundsStatusesHandler;
	private HandShapesHandler handShapesHandler;
	private KeyboardHandler keyboardHandler;
	private MetronomeHandler metronomeHandler;
	private ModeManager modeManager;
	private NewEmptyProjectCreator newEmptyProjectCreator;
	private RepeatManager repeatManager;
	private SelectionManager selectionManager;
	private ShowlightsHandler showlightsHandler;
	private SongFileHandler songFileHandler;
	private UndoSystem undoSystem;
	private VocalsHandler vocalsHandler;
	private WaveFormDrawer waveFormDrawer;
	private WindowedPreviewHandler windowedPreviewHandler;

	private void switchTo(final EditMode editMode, final int id) {
		switch (editMode) {
			case VOCALS:
				modeManager.setVocalPath(id);
				break;
			case GUITAR:
				modeManager.setArrangement(id);
				break;
			default:
				modeManager.setMode(editMode);
				break;
		}
	}

	private void nextArrangement() {
		EditMode currentMode = modeManager.getMode();
		if (currentMode == EditMode.EMPTY) {
			return;
		}

		int currentPath = switch (currentMode) {
			case TEMPO_MAP -> 0;
			case SHOWLIGHTS -> 0;
			case VOCALS -> chartData.currentVocals;
			case GUITAR -> chartData.currentArrangement;
			default -> throw new IllegalArgumentException("Unexpected value: " + currentMode);
		};
		boolean foundNext = false;
		while (!foundNext) {
			switch (currentMode) {
				case TEMPO_MAP:
					currentMode = EditMode.SHOWLIGHTS;
					currentPath = 0;
					break;
				case SHOWLIGHTS:
					currentMode = EditMode.VOCALS;
					currentPath = 0;
					break;
				case VOCALS:
					currentPath++;
					if (currentPath >= chartData.songChart.vocalPaths.size()) {
						currentMode = EditMode.GUITAR;
						currentPath = 0;
					}
					break;
				case GUITAR:
					currentPath++;
					if (currentPath >= chartData.songChart.arrangements.size()) {
						currentMode = EditMode.TEMPO_MAP;
						currentPath = 0;
					}
					break;
				default:
					throw new IllegalArgumentException("Unexpected value: " + currentMode);
			}

			foundNext = switch (currentMode) {
				case TEMPO_MAP -> true;
				case SHOWLIGHTS -> true;
				case VOCALS -> currentPath < chartData.songChart.vocalPaths.size();
				case GUITAR -> currentPath < chartData.songChart.arrangements.size();
				default -> throw new IllegalArgumentException("Unexpected value: " + currentMode);
			};
		}

		switchTo(currentMode, currentPath);
	}

	private void previousArrangement() {
		EditMode currentMode = modeManager.getMode();
		if (currentMode == EditMode.EMPTY) {
			return;
		}

		int currentPath = switch (currentMode) {
			case TEMPO_MAP -> 0;
			case SHOWLIGHTS -> 0;
			case VOCALS -> chartData.currentVocals;
			case GUITAR -> chartData.currentArrangement;
			default -> throw new IllegalArgumentException("Unexpected value: " + currentMode);
		};
		boolean foundNext = false;
		while (!foundNext) {
			switch (currentMode) {
				case GUITAR:
					currentPath--;
					if (currentPath < 0) {
						currentMode = EditMode.VOCALS;
						currentPath = chartData.songChart.vocalPaths.size() - 1;
					}
					break;
				case VOCALS:
					currentPath--;
					if (currentPath < 0) {
						currentMode = EditMode.SHOWLIGHTS;
					}
					break;
				case SHOWLIGHTS:
					currentMode = EditMode.TEMPO_MAP;
					break;
				case TEMPO_MAP:
					currentMode = EditMode.GUITAR;
					currentPath = chartData.songChart.arrangements.size() - 1;
					break;
				default:
					throw new IllegalArgumentException("Unexpected value: " + currentMode);
			}

			foundNext = switch (currentMode) {
				case TEMPO_MAP -> true;
				case SHOWLIGHTS -> true;
				case VOCALS -> currentPath >= 0;
				case GUITAR -> currentPath >= 0;
				default -> throw new IllegalArgumentException("Unexpected value: " + currentMode);
			};
		}

		switchTo(currentMode, currentPath);
	}

	private void handleNumber(final ChartPanel chartPanel, final int number) {
		modeManager.getHandler(chartPanel.editPlace().editMode).handleNumber(chartPanel, number);

		chartToolbar.updateTypingPartValue(chartPanel.editPlace().editMode);
	}

	private void doubleGridSize() {
		if (GridConfig.gridSize <= 512) {
			GridConfig.gridSize *= 2;
			Config.markChanged();

			chartToolbar.updateValues();
		}
	}

	private void halveGridSize() {
		if (GridConfig.gridSize % 2 == 0) {
			GridConfig.gridSize /= 2;
			Config.markChanged();

			chartToolbar.updateValues();
		}
	}

	private void addGridTriplet() {
		if (GridConfig.gridSize % 2 == 0) {
			GridConfig.gridSize = GridConfig.gridSize * 3 / 2;
			Config.markChanged();

			chartToolbar.updateValues();
		}
	}

	private void removeGridTriplet() {
		if (GridConfig.gridSize % 3 == 0) {
			GridConfig.gridSize = GridConfig.gridSize * 2 / 3;
			Config.markChanged();

			chartToolbar.updateValues();
		}
	}

	private void bookmark(final int number) {
		final Double bookmark = chartData.songChart.bookmarks.get(number);
		if (bookmark == null) {
			chartData.songChart.bookmarks.put(number, chartTimeHandler.time());
		} else if (bookmark != chartTimeHandler.time()) {
			chartTimeHandler.nextTime(bookmark);
		} else {
			chartData.songChart.bookmarks.remove(number);
		}
	}

	public void changeLength(final EditPlace editPlace, final int change) {
		if (chartData.isEmpty) {
			return;
		}

		try {
			if (keyboardHandler.ctrl()) {
				final int zoomChange = change * (keyboardHandler.shift() ? 8 : 1);
				ZoomUtils.changeZoom(zoomChange);
				return;
			}

			if (!selectionManager.selectedAccessor(editPlace).isSelected(editPlace)) {
				return;
			}

			modeManager.getHandler(editPlace.editMode).changeLength(editPlace, change);
		} catch (final Exception ex) {
			Logger.error("Exception on length change", ex);
		}
	}

	private void changeSpeed(final int change) {
		final int divideRest = Config.stretchedMusicSpeed % abs(change);
		if (divideRest != 0) {
			if (change < 0) {
				Config.stretchedMusicSpeed = max(1, min(1000, Config.stretchedMusicSpeed - divideRest));
			} else {
				Config.stretchedMusicSpeed = max(1, min(1000, Config.stretchedMusicSpeed + change - divideRest));
			}
		} else {
			Config.stretchedMusicSpeed = max(1, min(1000, Config.stretchedMusicSpeed + change));
		}

		chartToolbar.updateValues();
	}

	private void switchTypingPart(final EditPlace editPlace) {
		switch (editPlace.editMode) {
			case TEMPO_MAP -> modeManager.getTempoMapModeHandler().switchTypingPart();
			case GUITAR -> modeManager.getGuitarModeHandler().switchTypingPart();
			default -> throw new IllegalArgumentException("Unexpected value: " + editPlace.editMode);
		}

		chartToolbar.updateTypingPartValue(editPlace.editMode);
	}

	public TypingPart getTypingPart(final EditMode editMode) {
		return switch (editMode) {
			case TEMPO_MAP -> modeManager.getTempoMapModeHandler().getTypingPart();
			case GUITAR -> modeManager.getGuitarModeHandler().getTypingPart();
			default -> new TypingPart(0, 0, 0);
		};
	}

	public void changeZoom(final int change) {
		ZoomUtils.changeZoom(change);
	}

	private final Map<Action, RunnableWithChartPanel> actionWithChartPanelHandlers = new HashMap<>();
	private final Map<Action, RunnableWithEditPlace> actionWithEditPlaceHandlers = new HashMap<>();
	private final Map<Action, Runnable> actionHandlers = new HashMap<>();
	private final Map<Action, Runnable> actionReleaseHandlers = new HashMap<>();

	@Override
	public void init() {
		guitarModeHandler = modeManager.getGuitarModeHandler();

		actionHandlers.put(Action.ADD_GRID_TRIPLET, this::addGridTriplet);
		actionHandlers.put(Action.ARRANGEMENT_NEXT, this::nextArrangement);
		actionHandlers.put(Action.ARRANGEMENT_PREVIOUS, this::previousArrangement);
		actionWithChartPanelHandlers.put(Action.BEAT_ADD, beatsService::addBeat);
		actionWithChartPanelHandlers.put(Action.BEAT_REMOVE, beatsService::removeBeat);
		actionHandlers.put(Action.BOOKMARK_0, () -> bookmark(0));
		actionHandlers.put(Action.BOOKMARK_1, () -> bookmark(1));
		actionHandlers.put(Action.BOOKMARK_2, () -> bookmark(2));
		actionHandlers.put(Action.BOOKMARK_3, () -> bookmark(3));
		actionHandlers.put(Action.BOOKMARK_4, () -> bookmark(4));
		actionHandlers.put(Action.BOOKMARK_5, () -> bookmark(5));
		actionHandlers.put(Action.BOOKMARK_6, () -> bookmark(6));
		actionHandlers.put(Action.BOOKMARK_7, () -> bookmark(7));
		actionHandlers.put(Action.BOOKMARK_8, () -> bookmark(8));
		actionHandlers.put(Action.BOOKMARK_9, () -> bookmark(9));
		actionWithChartPanelHandlers.put(Action.BPM_DOUBLE, bpmDoubler::doubleBPM);
		actionWithChartPanelHandlers.put(Action.BPM_HALVE, bpmHalver::halveBPM);
		actionHandlers.put(Action.CHANGE_GRID, chartToolbar::focusGrid);
		actionWithEditPlaceHandlers.put(Action.CHANGE_TO_POWER_CHORD_BIG, guitarSoundsHandler::changeToPowerChordBig);
		actionWithEditPlaceHandlers.put(Action.CHANGE_TO_POWER_CHORD_SMALL,
				guitarSoundsHandler::changeToPowerChordSmall);
		actionWithEditPlaceHandlers.put(Action.COPY, copyManager::copy);
		actionWithEditPlaceHandlers.put(Action.CUT, copyManager::cut);
		actionWithEditPlaceHandlers.put(Action.DECREASE_LENGTH, editPlace -> changeLength(editPlace, -1));
		actionWithEditPlaceHandlers.put(Action.DECREASE_LENGTH_FAST, editPlace -> changeLength(editPlace, -4));
		actionWithEditPlaceHandlers.put(Action.DELETE, chartItemsHandler::delete);
		actionWithEditPlaceHandlers.put(Action.DELETE_RELATED, chartItemsHandler::deleteRelated);
		actionHandlers.put(Action.DOUBLE_GRID, this::doubleGridSize);
		actionWithEditPlaceHandlers.put(Action.EDIT_VOCALS, vocalsHandler::editVocals);
		actionHandlers.put(Action.EXIT, charterContext::exit);
		actionWithEditPlaceHandlers.put(Action.FINGER_1, editPlace -> guitarSoundsHandler.setFinger(editPlace, 1));
		actionWithEditPlaceHandlers.put(Action.FINGER_2, editPlace -> guitarSoundsHandler.setFinger(editPlace, 2));
		actionWithEditPlaceHandlers.put(Action.FINGER_3, editPlace -> guitarSoundsHandler.setFinger(editPlace, 3));
		actionWithEditPlaceHandlers.put(Action.FINGER_4, editPlace -> guitarSoundsHandler.setFinger(editPlace, 4));
		actionWithEditPlaceHandlers.put(Action.FINGER_T, editPlace -> guitarSoundsHandler.setFinger(editPlace, 0));
		actionHandlers.put(Action.HALVE_GRID, this::halveGridSize);
		actionWithEditPlaceHandlers.put(Action.INCREASE_LENGTH, editPlace -> changeLength(editPlace, 1));
		actionWithEditPlaceHandlers.put(Action.INCREASE_LENGTH_FAST, editPlace -> changeLength(editPlace, 4));
		actionWithEditPlaceHandlers.put(Action.INSERT_EVENT_POINT, guitarModeHandler::insertEventPoint);
		actionWithEditPlaceHandlers.put(Action.INSERT_FHP, guitarModeHandler::insertFHP);
		actionWithEditPlaceHandlers.put(Action.INSERT_HAND_SHAPE, guitarModeHandler::insertHandShape);
		actionWithEditPlaceHandlers.put(Action.INSERT_SHOWLIGHT, showlightsHandler::insertShowlight);
		actionWithEditPlaceHandlers.put(Action.INSERT_TONE_CHANGE, guitarModeHandler::insertToneChange);
		actionWithEditPlaceHandlers.put(Action.INSERT_VOCAL, vocalsHandler::insertVocal);
		actionWithEditPlaceHandlers.put(Action.MARK_HAND_SHAPE, handShapesHandler::markHandShape);
		actionWithChartPanelHandlers.put(Action.MEASURE_ADD, beatsService::addMeasure);
		actionWithChartPanelHandlers.put(Action.MEASURE_REMOVE, beatsService::removeMeasure);
		actionWithEditPlaceHandlers.put(Action.MOVE_STRING_DOWN,
				editPlace -> guitarSoundsHandler.moveStringsWithFretChange(editPlace, -1));
		actionWithEditPlaceHandlers.put(Action.MOVE_STRING_DOWN_SIMPLE,
				editPlace -> guitarSoundsHandler.moveStringsWithoutFretChange(editPlace, -1));
		actionWithEditPlaceHandlers.put(Action.MOVE_STRING_UP,
				editPlace -> guitarSoundsHandler.moveStringsWithFretChange(editPlace, 1));
		actionWithEditPlaceHandlers.put(Action.MOVE_STRING_UP_SIMPLE,
				editPlace -> guitarSoundsHandler.moveStringsWithoutFretChange(editPlace, 1));
		actionWithEditPlaceHandlers.put(Action.MOVE_FRET_DOWN,
				editPlace -> guitarSoundsHandler.moveFret(editPlace, -1));
		actionWithEditPlaceHandlers.put(Action.MOVE_FRET_DOWN_OCTAVE,
				editPlace -> guitarSoundsHandler.moveFret(editPlace, -12));
		actionWithEditPlaceHandlers.put(Action.MOVE_FRET_UP, editPlace -> guitarSoundsHandler.moveFret(editPlace, 1));
		actionWithEditPlaceHandlers.put(Action.MOVE_FRET_UP_OCTAVE,
				editPlace -> guitarSoundsHandler.moveFret(editPlace, 12));
		actionHandlers.put(Action.MOVE_TO_END, chartTimeHandler::moveToEnd);
		actionWithEditPlaceHandlers.put(Action.MOVE_TO_FIRST_ITEM, chartTimeHandler::moveToFirstItem);
		actionWithEditPlaceHandlers.put(Action.MOVE_TO_LAST_ITEM, chartTimeHandler::moveToLastItem);
		actionHandlers.put(Action.MOVE_TO_START, chartTimeHandler::moveToBeginning);
		actionHandlers.put(Action.NEW_PROJECT, newEmptyProjectCreator::newProject);
		actionHandlers.put(Action.NEXT_BEAT, chartTimeHandler::moveToNextBeat);
		actionHandlers.put(Action.NEXT_GRID_POSITION, chartTimeHandler::moveToNextGrid);
		actionWithEditPlaceHandlers.put(Action.NEXT_ITEM, chartTimeHandler::moveToNextItem);
		actionWithEditPlaceHandlers.put(Action.NEXT_ITEM_TYPE, selectionManager::nextItemType);
		actionWithEditPlaceHandlers.put(Action.NEXT_ITEM_WITH_SELECT,
				editPlace -> chartTimeHandler.moveToNextItemWithSelect(editPlace, false, false));
		actionWithEditPlaceHandlers.put(Action.NEXT_ITEM_WITH_SELECT_CTRL,
				editPlace -> chartTimeHandler.moveToNextItemWithSelect(editPlace, true, false));
		actionWithEditPlaceHandlers.put(Action.NEXT_ITEM_WITH_SELECT_CTRL_SHIFT,
				editPlace -> chartTimeHandler.moveToNextItemWithSelect(editPlace, true, true));
		actionWithEditPlaceHandlers.put(Action.NEXT_ITEM_WITH_SELECT_SHIFT,
				editPlace -> chartTimeHandler.moveToNextItemWithSelect(editPlace, false, true));
		for (int i = 0; i < 10; i++) {
			final int number = i;
			final Action action = Action.valueOf("NUMBER_" + number);
			actionWithChartPanelHandlers.put(action, chartPanel -> handleNumber(chartPanel, number));
		}
		actionHandlers.put(Action.OPEN_PROJECT, songFileHandler::open);
		actionWithEditPlaceHandlers.put(Action.PASTE, copyManager::paste);
		actionWithEditPlaceHandlers.put(Action.PLACE_LYRIC_FROM_TEXT, vocalsHandler::placeLyricFromText);
		actionHandlers.put(Action.PLAY_AUDIO, audioHandler::togglePlaySetSpeed);
		actionHandlers.put(Action.PREVIOUS_BEAT, chartTimeHandler::moveToPreviousBeat);
		actionHandlers.put(Action.PREVIOUS_GRID_POSITION, chartTimeHandler::moveToPreviousGrid);
		actionWithEditPlaceHandlers.put(Action.PREVIOUS_ITEM, chartTimeHandler::moveToPreviousItem);
		actionWithEditPlaceHandlers.put(Action.PREVIOUS_ITEM_TYPE, selectionManager::previousItemType);
		actionWithEditPlaceHandlers.put(Action.PREVIOUS_ITEM_WITH_SELECT,
				editPlace -> chartTimeHandler.moveToPreviousItemWithSelect(editPlace, false, false));
		actionWithEditPlaceHandlers.put(Action.PREVIOUS_ITEM_WITH_SELECT_CTRL,
				editPlace -> chartTimeHandler.moveToPreviousItemWithSelect(editPlace, true, false));
		actionWithEditPlaceHandlers.put(Action.PREVIOUS_ITEM_WITH_SELECT_CTRL_SHIFT,
				editPlace -> chartTimeHandler.moveToPreviousItemWithSelect(editPlace, true, true));
		actionWithEditPlaceHandlers.put(Action.PREVIOUS_ITEM_WITH_SELECT_SHIFT,
				editPlace -> chartTimeHandler.moveToPreviousItemWithSelect(editPlace, false, true));
		actionWithEditPlaceHandlers.put(Action.REDO, undoSystem::redo);
		actionHandlers.put(Action.REMOVE_GRID_TRIPLET, this::removeGridTriplet);
		actionHandlers.put(Action.SAVE_PROJECT, songFileHandler::save);
		actionHandlers.put(Action.SAVE_PROJECT_AS, songFileHandler::saveAs);
		actionWithChartPanelHandlers.put(Action.SELECT_ALL, selectionManager::selectAll);
		actionWithEditPlaceHandlers.put(Action.SELECT_LIKE, guitarSoundsHandler::selectLike);
		actionWithEditPlaceHandlers.put(Action.SET_HAND_SHAPE_TEMPLATE_ON_CHORDS,
				guitarSoundsHandler::setHandShapeTemplateOnChords);
		actionWithEditPlaceHandlers.put(Action.SNAP_ALL, chartItemsHandler::snapAll);
		actionWithEditPlaceHandlers.put(Action.SNAP_SELECTED, chartItemsHandler::snapSelected);
		actionWithEditPlaceHandlers.put(Action.SPECIAL_PASTE, copyManager::specialPaste);
		actionHandlers.put(Action.SPEED_DECREASE, () -> changeSpeed(-5));
		actionHandlers.put(Action.SPEED_DECREASE_FAST, () -> changeSpeed(-25));
		actionHandlers.put(Action.SPEED_INCREASE, () -> changeSpeed(5));
		actionHandlers.put(Action.SPEED_INCREASE_FAST, () -> changeSpeed(25));
		for (int i = 0; i < 9; i++) {
			final int string = i;
			final Action action = Action.valueOf("STRING_" + (string + 1));
			actionHandlers.put(action, () -> currentSelectionEditor.toggleString(string));
		}
		actionWithEditPlaceHandlers.put(Action.SWITCH_TYPING_PART, this::switchTypingPart);
		actionWithEditPlaceHandlers.put(Action.TOGGLE_ACCENT, guitarSoundsStatusesHandler::toggleAccent);
		actionWithEditPlaceHandlers.put(Action.TOGGLE_ACCENT_INDEPENDENTLY,
				guitarSoundsStatusesHandler::toggleAccentIndependently);
		actionWithChartPanelHandlers.put(Action.TOGGLE_ANCHOR, beatsService::toggleAnchor);
		actionHandlers.put(Action.TOGGLE_BAND_PASS_FILTER, audioHandler::toggleBandPassFilter);
		actionHandlers.put(Action.TOGGLE_BORDERLESS_PREVIEW_WINDOW,
				windowedPreviewHandler::switchBorderlessWindowedPreview);
		actionHandlers.put(Action.TOGGLE_CLAPS, clapsHandler::toggleClaps);
		actionWithEditPlaceHandlers.put(Action.TOGGLE_HARMONIC, guitarSoundsStatusesHandler::toggleHarmonic);
		actionWithEditPlaceHandlers.put(Action.TOGGLE_HARMONIC_INDEPENDENTLY,
				guitarSoundsStatusesHandler::toggleHarmonicIndependently);
		actionHandlers.put(Action.TOGGLE_HIGH_PASS_FILTER, audioHandler::toggleHighPassFilter);
		actionWithEditPlaceHandlers.put(Action.TOGGLE_HOPO, guitarSoundsStatusesHandler::toggleHOPO);
		actionWithEditPlaceHandlers.put(Action.TOGGLE_HOPO_INDEPENDENTLY,
				guitarSoundsStatusesHandler::toggleHOPOIndependently);
		actionWithEditPlaceHandlers.put(Action.TOGGLE_IGNORE, guitarSoundsStatusesHandler::toggleIgnore);
		actionWithEditPlaceHandlers.put(Action.TOGGLE_IGNORE_INDEPENDENTLY,
				guitarSoundsStatusesHandler::toggleIgnoreIndependently);
		actionWithEditPlaceHandlers.put(Action.TOGGLE_LINK_NEXT, guitarSoundsStatusesHandler::toggleLinkNext);
		actionWithEditPlaceHandlers.put(Action.TOGGLE_LINK_NEXT_INDEPENDENTLY,
				guitarSoundsStatusesHandler::toggleLinkNextIndependently);
		actionHandlers.put(Action.TOGGLE_LOW_PASS_FILTER, audioHandler::toggleLowPassFilter);
		actionHandlers.put(Action.TOGGLE_METRONOME, metronomeHandler::toggleMetronome);
		actionHandlers.put(Action.TOGGLE_MIDI, audioHandler::toggleMidiNotes);
		actionWithEditPlaceHandlers.put(Action.TOGGLE_MUTE, guitarSoundsStatusesHandler::toggleMute);
		actionWithEditPlaceHandlers.put(Action.TOGGLE_MUTE_INDEPENDENTLY,
				guitarSoundsStatusesHandler::toggleMuteIndependently);
		for (int i = 0; i < 9; i++) {
			final int string = i;
			final Action action = Action.valueOf("TOGGLE_NOTE_" + (string + 1));
			actionWithEditPlaceHandlers.put(action, editPlace -> guitarModeHandler.toggleString(editPlace, string));
		}
		actionWithEditPlaceHandlers.put(Action.TOGGLE_ONLY_BOX,
				editPlace -> guitarSoundsStatusesHandler.toggleOnlyBox(editPlace, false));
		actionWithEditPlaceHandlers.put(Action.TOGGLE_ONLY_BOX_INDEPENDENTLY,
				editPlace -> guitarSoundsStatusesHandler.toggleOnlyBox(editPlace, true));
		actionWithEditPlaceHandlers.put(Action.TOGGLE_PASS_NOTES, guitarSoundsStatusesHandler::togglePassNotes);
		actionWithEditPlaceHandlers.put(Action.TOGGLE_PASS_NOTES_INDEPENDENTLY,
				guitarSoundsStatusesHandler::togglePassNotesIndependently);
		actionWithEditPlaceHandlers.put(Action.TOGGLE_PHRASE_END, vocalsHandler::togglePhraseEnd);
		actionWithEditPlaceHandlers.put(Action.TOGGLE_SLAP_POP, guitarSoundsStatusesHandler::toggleSlapPop);
		actionWithEditPlaceHandlers.put(Action.TOGGLE_SLAP_POP_INDEPENDENTLY,
				guitarSoundsStatusesHandler::toggleSlapPopIndependently);
		actionWithEditPlaceHandlers.put(Action.TOGGLE_SPLIT,
				editPlace -> guitarSoundsStatusesHandler.toggleSplit(editPlace, false));
		actionWithEditPlaceHandlers.put(Action.TOGGLE_SPLIT_INDEPENDENTLY,
				editPlace -> guitarSoundsStatusesHandler.toggleSplit(editPlace, true));
		actionHandlers.put(Action.TOGGLE_PREVIEW_WINDOW, windowedPreviewHandler::switchWindowedPreview);
		actionHandlers.put(Action.TOGGLE_REPEAT_START, repeatManager::toggleRepeatStart);
		actionHandlers.put(Action.TOGGLE_REPEAT_END, repeatManager::toggleRepeatEnd);
		actionHandlers.put(Action.TOGGLE_REPEATER, repeatManager::toggle);
		actionWithEditPlaceHandlers.put(Action.TOGGLE_TREMOLO, guitarSoundsStatusesHandler::toggleTremolo);
		actionWithEditPlaceHandlers.put(Action.TOGGLE_TREMOLO_INDEPENDENTLY,
				guitarSoundsStatusesHandler::toggleTremoloIndependently);
		actionWithEditPlaceHandlers.put(Action.TOGGLE_VIBRATO, guitarSoundsStatusesHandler::toggleVibrato);
		actionWithEditPlaceHandlers.put(Action.TOGGLE_VIBRATO_INDEPENDENTLY,
				guitarSoundsStatusesHandler::toggleVibratoIndependently);
		actionHandlers.put(Action.TOGGLE_WAVEFORM_GRAPH, waveFormDrawer::toggle);
		actionWithEditPlaceHandlers.put(Action.TOGGLE_WORD_PART, vocalsHandler::toggleWordPart);
		actionWithEditPlaceHandlers.put(Action.UNDO, undoSystem::undo);
		actionHandlers.put(Action.ZOOM_IN, () -> changeZoom(1));
		actionHandlers.put(Action.ZOOM_IN_FAST, () -> changeZoom(16));
		actionHandlers.put(Action.ZOOM_OUT, () -> changeZoom(-1));
		actionHandlers.put(Action.ZOOM_OUT_FAST, () -> changeZoom(-16));

		actionReleaseHandlers.put(Action.PLACE_LYRIC_FROM_TEXT, vocalsHandler::setEndForLastVocalPlaced);
	}

	private static final List<Action> actionsNotClearingMousePress = asList(//
			Action.FAST_BACKWARD, //
			Action.FAST_FORWARD, //
			Action.MOVE_BACKWARD, //
			Action.MOVE_FORWARD, //
			Action.SLOW_BACKWARD, //
			Action.SLOW_FORWARD);
	private static final List<Action> actionsNotStoppingAudio = asList(//
			Action.PLACE_LYRIC_FROM_TEXT, //
			Action.PLAY_AUDIO, //
			Action.SPEED_DECREASE, //
			Action.SPEED_DECREASE_FAST, //
			Action.SPEED_INCREASE, //
			Action.SPEED_INCREASE_FAST, //
			Action.TOGGLE_CLAPS, //
			Action.TOGGLE_METRONOME, //
			Action.TOGGLE_MIDI, //
			Action.TOGGLE_WAVEFORM_GRAPH);
	private static final List<Action> actionsNotChangingChartMap = asList(//
			Action.CHANGE_GRID, //
			Action.COPY, //
			Action.DOUBLE_GRID, //
			Action.EDIT_VOCALS, //
			Action.EXIT, //
			Action.FAST_BACKWARD, //
			Action.FAST_FORWARD, //
			Action.HALVE_GRID, //
			Action.MOVE_BACKWARD, //
			Action.MOVE_FORWARD, //
			Action.MOVE_TO_END, //
			Action.MOVE_TO_FIRST_ITEM, //
			Action.MOVE_TO_LAST_ITEM, //
			Action.MOVE_TO_START, //
			Action.NEXT_BEAT, //
			Action.NEXT_GRID_POSITION, //
			Action.NEXT_ITEM, //
			Action.NEXT_ITEM_TYPE, //
			Action.NEXT_ITEM_TYPE, //
			Action.PLAY_AUDIO, //
			Action.PREVIOUS_BEAT, //
			Action.PREVIOUS_GRID_POSITION, //
			Action.PREVIOUS_ITEM, //
			Action.PREVIOUS_ITEM_TYPE, //
			Action.SLOW_BACKWARD, //
			Action.SLOW_FORWARD, //
			Action.SPEED_DECREASE, //
			Action.SPEED_DECREASE_FAST, //
			Action.SPEED_INCREASE, //
			Action.SPEED_INCREASE_FAST, //
			Action.STRING_1, //
			Action.STRING_2, //
			Action.STRING_3, //
			Action.STRING_4, //
			Action.STRING_5, //
			Action.STRING_6, //
			Action.STRING_7, //
			Action.STRING_8, //
			Action.STRING_9, //
			Action.SWITCH_TYPING_PART, //
			Action.TOGGLE_BAND_PASS_FILTER, //
			Action.TOGGLE_BORDERLESS_PREVIEW_WINDOW, //
			Action.TOGGLE_CLAPS, //
			Action.TOGGLE_HIGH_PASS_FILTER, //
			Action.TOGGLE_LOW_PASS_FILTER, //
			Action.TOGGLE_METRONOME, //
			Action.TOGGLE_MIDI, //
			Action.TOGGLE_PREVIEW_WINDOW, //
			Action.TOGGLE_REPEATER, //
			Action.TOGGLE_WAVEFORM_GRAPH, //
			Action.ZOOM_IN, //
			Action.ZOOM_IN_FAST, //
			Action.ZOOM_OUT, //
			Action.ZOOM_OUT_FAST);

	public void fireAction(ChartPanel firingPanel, final Action action) {
		if (firingPanel == null) {
			firingPanel = chartPanel;
		}

		try {
			if (!action.editModes.contains(firingPanel.editPlace().editMode)) {
				return;
			}

			if (!actionsNotClearingMousePress.contains(action)) {
				// mouseHandler.cancelAllActions();
			}
			if (!actionsNotStoppingAudio.contains(action)) {
				audioHandler.stopMusic();
			}

			final Runnable actionHandler = actionHandlers.get(action);
			if (actionHandler != null) {
				actionHandler.run();
			} else {
				final RunnableWithChartPanel actionHandlerWithChartHandler = actionWithChartPanelHandlers.get(action);
				if (actionHandlerWithChartHandler != null) {
					actionHandlerWithChartHandler.runFor(firingPanel);
				} else {
					final RunnableWithEditPlace actionHandlerWithEditPlace = actionWithEditPlaceHandlers.get(action);
					if (actionHandlerWithEditPlace != null) {
						actionHandlerWithEditPlace.runFor(firingPanel.editPlace());
					} else {
						return;
					}
				}
			}

			if (firingPanel.editPlace().editMode == EditMode.SHOWLIGHTS) {
				chartData.songChart.refreshShowlightsLists();
			}

			if (!actionsNotChangingChartMap.contains(action)) {
				chartMap.redraw();
			}
		} catch (final Exception ex) {
			Logger.error("Exception on action " + action, ex);
			ComponentUtils.showPopup(charterFrame, Label.ERROR, ex.getLocalizedMessage());
		}
	}

	public void stopAction(final Action action) {
		final Runnable actionHandler = actionReleaseHandlers.get(action);
		if (actionHandler != null) {
			actionHandler.run();
		}

		if (!actionsNotChangingChartMap.contains(action)) {
			chartMap.redraw();
		}
	}

	public void clearNumbers() {
		modeManager.clearNumbers();
	}
}
