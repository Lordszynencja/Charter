package log.charter.services.editModes;

import static java.lang.System.nanoTime;
import static log.charter.data.ChordTemplateFingerSetter.setSuggestedFingers;
import static log.charter.gui.chartPanelDrawers.common.DrawerUtils.constants;
import static log.charter.util.CollectionUtils.lastBefore;
import static log.charter.util.CollectionUtils.lastBeforeEqual;
import static log.charter.util.Utils.nvl;

import java.util.List;
import java.util.stream.Collectors;

import log.charter.data.ChartData;
import log.charter.data.config.values.InstrumentConfig;
import log.charter.data.song.BeatsMap.ImmutableBeatsMap;
import log.charter.data.song.ChordTemplate;
import log.charter.data.song.EventPoint;
import log.charter.data.song.FHP;
import log.charter.data.song.HandShape;
import log.charter.data.song.ToneChange;
import log.charter.data.song.notes.ChordOrNote;
import log.charter.data.song.notes.Note;
import log.charter.data.song.position.FractionalPosition;
import log.charter.data.song.position.fractional.IConstantFractionalPosition;
import log.charter.data.types.PositionType;
import log.charter.data.types.PositionWithIdAndType;
import log.charter.data.undoSystem.UndoSystem;
import log.charter.gui.ChartPanel;
import log.charter.gui.CharterFrame;
import log.charter.gui.chartPanelDrawers.common.DrawerUtils.DrawerConstants;
import log.charter.gui.components.tabs.chordEditor.ChordTemplatesEditorTab;
import log.charter.gui.components.tabs.selectionEditor.CurrentSelectionEditor;
import log.charter.gui.panes.songEdits.FHPPane;
import log.charter.gui.panes.songEdits.GuitarEventPointPane;
import log.charter.gui.panes.songEdits.HandShapePane;
import log.charter.gui.panes.songEdits.ToneChangePane;
import log.charter.io.Logger;
import log.charter.services.ActionHandler.TypingPart;
import log.charter.services.CharterContext.Initiable;
import log.charter.services.data.ChartItemsHandler;
import log.charter.services.data.ChartItemsHandler.Insertable;
import log.charter.services.data.GuitarSoundsHandler;
import log.charter.services.data.GuitarSoundsStatusesHandler;
import log.charter.services.data.fixers.ArrangementFixer;
import log.charter.services.data.selection.Selection;
import log.charter.services.data.selection.SelectionManager;
import log.charter.services.editModes.EditMode.EditPlace;
import log.charter.services.mouseAndKeyboard.ChartPanelMouseButtonPressReleaseHandler.MouseButtonPressReleaseData;
import log.charter.services.mouseAndKeyboard.HighlightManager;
import log.charter.services.mouseAndKeyboard.PositionWithStringOrNoteId;
import log.charter.util.collections.Pair;

public class GuitarModeHandler implements Initiable, ModeHandler {
	private static final long scrollTimeoutForUndo = 1000;
	private static final int typingPartTimeout = 2000;

	private ArrangementFixer arrangementFixer;
	private ChartData chartData;
	private ChartItemsHandler chartItemsHandler;
	private CharterFrame charterFrame;
	private ChordTemplatesEditorTab chordTemplatesEditorTab;
	private CurrentSelectionEditor currentSelectionEditor;
	private GuitarSoundsHandler guitarSoundsHandler;
	private GuitarSoundsStatusesHandler guitarSoundsStatusesHandler;
	private HighlightManager highlightManager;
	private SelectionManager selectionManager;
	private UndoSystem undoSystem;

	private long lastScrollTime = -scrollTimeoutForUndo;
	private int lastFretNumber = 0;
	private long fretNumberTimer = 0;
	private int typingNumber = 0;
	private boolean typingClear = true;

	private final Thread t = new Thread(this::checkTypingRefresh);

	@Override
	public void init() {
		t.setName("GuitarModeHandler.checkTypingRefresh");
		t.start();
	}

	private void checkTypingRefresh() {
		try {
			while (true) {
				long sleepTime = typingPartTimeout;

				synchronized (this) {
					final long time = nanoTime() / 1_000_000;
					if (fretNumberTimer < time) {
						if (!typingClear) {
							clearNumbers();
						}
					} else {
						sleepTime = fretNumberTimer - time;
					}
				}

				Thread.sleep(sleepTime);
			}
		} catch (final InterruptedException e) {
			Logger.error("Interruption in GuitarModeHandler.checkTypingRefresh", e);
		}
	}

	private void addOrUpdateEventPoint(final EditPlace editPlace, final Insertable<EventPoint> insertable) {
		selectionManager.clear();

		if (insertable.item != null) {
			new GuitarEventPointPane(chartData, charterFrame, undoSystem, editPlace, insertable.item, () -> {});
			return;
		}

		undoSystem.addUndo(editPlace);
		final EventPoint eventPoint = new EventPoint(insertable.position);
		final List<EventPoint> eventPoints = chartData.eventPoints(editPlace);
		final int id = insertable.itemId == null ? 0 : insertable.itemId + 1;
		eventPoints.add(id, eventPoint);

		new GuitarEventPointPane(chartData, charterFrame, undoSystem, editPlace, eventPoint, () -> {
			undoSystem.undo(editPlace);
			undoSystem.removeRedo();
		});
	}

	public void insertEventPoint(final EditPlace editPlace) {
		addOrUpdateEventPoint(editPlace, chartItemsHandler.getItemForInsert(chartData.eventPoints(editPlace)));
	}

	private void rightClickEventPoint(final EditPlace editPlace, final PositionWithIdAndType eventPointPosition) {
		final FractionalPosition position = eventPointPosition.toFraction(chartData.beats()).position();
		Integer itemId = eventPointPosition.id;
		if (itemId == null) {
			itemId = lastBeforeEqual(chartData.eventPoints(editPlace), position).findId();
		}
		final EventPoint item = eventPointPosition.eventPoint;

		addOrUpdateEventPoint(editPlace, new Insertable<>(position, itemId, item));
	}

	private void addOrUpdateToneChange(final EditPlace editPlace, final Insertable<ToneChange> insertable) {
		selectionManager.clear();

		if (insertable.item != null) {
			new ToneChangePane(chartData, charterFrame, undoSystem, editPlace, insertable.item, () -> {});
			return;
		}

		undoSystem.addUndo(editPlace);
		final ToneChange toneChange = new ToneChange(insertable.position);
		final List<ToneChange> toneChanges = chartData.toneChanges(editPlace);
		final int id = insertable.itemId == null ? 0 : insertable.itemId + 1;
		toneChanges.add(id, toneChange);

		new ToneChangePane(chartData, charterFrame, undoSystem, editPlace, toneChange, () -> {
			undoSystem.undo(editPlace);
			undoSystem.removeRedo();
		});
	}

	public void insertToneChange(final EditPlace editPlace) {
		addOrUpdateToneChange(editPlace, chartItemsHandler.getItemForInsert(chartData.toneChanges(editPlace)));
	}

	private void rightClickToneChange(final EditPlace editPlace, final PositionWithIdAndType toneChangePosition) {
		final FractionalPosition position = toneChangePosition.toFraction(chartData.beats()).position();
		Integer itemId = toneChangePosition.id;
		if (itemId == null) {
			itemId = lastBeforeEqual(chartData.toneChanges(editPlace), position).findId();
		}
		final ToneChange item = toneChangePosition.toneChange;

		addOrUpdateToneChange(editPlace, new Insertable<>(position, itemId, item));
	}

	private void addOrUpdateFHP(final EditPlace editPlace, final Insertable<FHP> insertable) {
		selectionManager.clear();

		if (insertable.item != null) {
			new FHPPane(chartData, charterFrame, undoSystem, editPlace, insertable.item, () -> {});
			return;
		}

		undoSystem.addUndo(editPlace);
		final FHP fhp = new FHP(insertable.position);
		final List<FHP> fhps = chartData.fhps(editPlace);
		final int id = insertable.itemId == null ? 0 : insertable.itemId + 1;
		fhps.add(id, fhp);

		new FHPPane(chartData, charterFrame, undoSystem, editPlace, fhp, () -> {
			undoSystem.undo(editPlace);
			undoSystem.removeRedo();
		});
	}

	public void insertFHP(final EditPlace editPlace) {
		addOrUpdateFHP(editPlace, chartItemsHandler.getItemForInsert(chartData.fhps(editPlace)));
	}

	private void rightClickFHP(final EditPlace editPlace, final PositionWithIdAndType fhpPosition) {
		final FractionalPosition position = fhpPosition.toFraction(chartData.beats()).position();
		Integer itemId = fhpPosition.id;
		if (itemId == null) {
			itemId = lastBeforeEqual(chartData.fhps(editPlace), position).findId();
		}
		final FHP item = fhpPosition.fhp;

		addOrUpdateFHP(editPlace, new Insertable<>(position, itemId, item));
	}

	private ChordOrNote addSound(final EditPlace editPlace, final Note note) {
		final List<ChordOrNote> sounds = chartData.sounds(editPlace);
		final ChordOrNote sound = ChordOrNote.from(note);
		final Integer previousId = lastBefore(sounds, note).findId();
		final int id = nvl(previousId, -1) + 1;
		sounds.add(id, sound);

		if (previousId != null) {
			arrangementFixer.fixSoundLength(previousId, sounds);
		}
		selectionManager.addSoundSelection(editPlace, id);

		final Pair<Integer, ChordOrNote> previousSound = ChordOrNote.findPreviousSoundWithIdOnString(note.string,
				id - 1, chartData.sounds(editPlace));
		if (previousSound != null) {
			guitarSoundsStatusesHandler.updateLinkedNote(editPlace, previousSound.a);
		}

		return sound;
	}

	private int toggleStringForSound(final EditPlace editPlace, final FractionalPosition position, final int string,
			final Integer id, final ChordOrNote chordOrNote) {
		if (string < 0 || string >= chartData.strings(editPlace)) {
			selectionManager.addSoundSelection(editPlace, id);
			return 0;
		}

		if (chordOrNote == null) {
			addSound(editPlace, new Note(position, string, 0));
			return 1;
		}

		if (chordOrNote.isNote() && chordOrNote.note().string == string) {
			chartData.sounds(editPlace).remove((int) id);
			final Pair<Integer, ChordOrNote> previousSound = ChordOrNote.findPreviousSoundWithIdOnString(string, id - 1,
					chartData.sounds(editPlace));
			if (previousSound != null) {
				arrangementFixer.fixNoteLengths(chartData.sounds(editPlace), previousSound.a, previousSound.a);
				guitarSoundsStatusesHandler.updateLinkedNote(editPlace, previousSound.a);
			}

			return -1;
		}

		final List<ChordOrNote> sounds = chartData.sounds(editPlace);

		if (chordOrNote.isChord()) {
			final List<ChordTemplate> chordTemplates = chartData.chordTemplates(editPlace);
			final ChordTemplate chordTemplate = new ChordTemplate(chordTemplates.get(chordOrNote.chord().templateId()));
			if (chordTemplate.frets.containsKey(string)) {
				chordTemplate.frets.remove(string);
			} else {
				final int fret = chordTemplate.frets.values().stream().collect(Collectors.minBy(Integer::compare))
						.orElse(0);
				chordTemplate.frets.put(string, fret);
			}

			setSuggestedFingers(chordTemplate);

			final int newTemplateId = chartData.arrangement(editPlace).getChordTemplateIdWithSave(chordTemplate);
			chordOrNote.chord().updateTemplate(newTemplateId, chordTemplate);
			if (chordTemplate.frets.size() == 1) {
				sounds.set(id, chordOrNote.asNote(chordTemplates));
			}
		} else {
			final ChordTemplate chordTemplate = new ChordTemplate();
			chordTemplate.frets.put(chordOrNote.note().string, chordOrNote.note().fret);
			chordTemplate.frets.put(string, chordOrNote.note().fret);
			setSuggestedFingers(chordTemplate);

			final int chordId = chartData.arrangement(editPlace).getChordTemplateIdWithSave(chordTemplate);
			sounds.set(id, chordOrNote.asChord(chordId, chordTemplate));
		}

		selectionManager.addSoundSelection(editPlace, id);
		return 0;
	}

	private int toggleStringForHandShape(final EditPlace editPlace, final int string, final Integer id,
			final HandShape handShape) {
		if (string < 0 || string >= chartData.strings(editPlace)) {
			selectionManager.addSelection(editPlace, PositionType.HAND_SHAPE, id);
			return 0;
		}

		final List<ChordTemplate> chordTemplates = chartData.chordTemplates(editPlace);
		final ChordTemplate chordTemplate = new ChordTemplate(chordTemplates.get(handShape.templateId));

		if (chordTemplate.frets.size() == 1 && chordTemplate.frets.containsKey(string)) {
			chartData.handShapes(editPlace).remove((int) id);
			return -1;
		}

		if (chordTemplate.frets.containsKey(string)) {
			chordTemplate.frets.remove(string);
		} else {
			final int fret = chordTemplate.frets.values().stream().collect(Collectors.minBy(Integer::compare))
					.orElse(0);
			chordTemplate.frets.put(string, fret);
		}

		setSuggestedFingers(chordTemplate);

		handShape.templateId = chartData.arrangement(editPlace).getChordTemplateIdWithSave(chordTemplate);

		selectionManager.addSelection(editPlace, PositionType.HAND_SHAPE, id);
		return 0;
	}

	private void toggleSingleNote(final EditPlace editPlace, final MouseButtonPressReleaseData clickData) {
		final DrawerConstants constants = constants(chartData, editPlace);
		final FractionalPosition position = clickData.pressHighlight.toFraction(chartData.beats()).position();
		final int string = constants.yToString(clickData.pressPosition.y, chartData.strings(editPlace));
		toggleStringForSound(editPlace, position, string, clickData.pressHighlight.id,
				clickData.pressHighlight.chordOrNote);
	}

	private void toggleMultipleNotes(final ChartPanel chartPanel, final MouseButtonPressReleaseData clickData) {
		final List<PositionWithStringOrNoteId> positions = highlightManager.getPositionsWithStrings(chartPanel,
				clickData.pressHighlight.toPosition(chartData.beats()).position(), //
				clickData.releaseHighlight.toPosition(chartData.beats()).position(), //
				clickData.pressPosition.y, //
				clickData.releasePosition.y);

		int noteIdChange = 0;
		final ImmutableBeatsMap beats = chartData.beats();
		for (final PositionWithStringOrNoteId position : positions) {
			noteIdChange += toggleStringForSound(chartPanel.editPlace(), position.toFraction(beats).position(),
					position.string, position.noteId == null ? null : (position.noteId + noteIdChange), position.sound);
		}
	}

	private void rightClickGuitarNote(final ChartPanel chartPanel, final MouseButtonPressReleaseData clickData) {
		selectionManager.clear();
		undoSystem.addUndo(chartPanel.editPlace());

		if (!clickData.isXDrag()) {
			toggleSingleNote(chartPanel.editPlace(), clickData);
		} else {
			toggleMultipleNotes(chartPanel, clickData);
		}

		chordTemplatesEditorTab.refreshTemplates();
	}

	private void toggleStringInSounds(final EditPlace editPlace, final List<Selection<ChordOrNote>> soundSelections,
			final int string) {
		selectionManager.clear();
		int idDifference = 0;
		for (final Selection<ChordOrNote> selection : soundSelections) {
			idDifference += toggleStringForSound(editPlace, selection.selectable.position(), string,
					selection.id + idDifference, selection.selectable);
		}
	}

	private void toggleStringInHandShapes(final EditPlace editPlace,
			final List<Selection<HandShape>> handShapeSelections, final int string) {
		selectionManager.clear();
		int idDifference = 0;
		for (final Selection<HandShape> selection : handShapeSelections) {
			idDifference += toggleStringForHandShape(editPlace, string, selection.id + idDifference,
					selection.selectable);
		}
	}

	private void toggleStringForInsertable(final EditPlace editPlace, final Insertable<ChordOrNote> insertable,
			final int string) {
		selectionManager.clear();
		toggleStringForSound(editPlace, insertable.position, string, insertable.itemId, insertable.item);
	}

	public void toggleString(final EditPlace editPlace, final int string) {
		switch (selectionManager.selectedType(editPlace)) {
			case GUITAR_NOTE:
				final List<Selection<ChordOrNote>> selectedSounds = selectionManager.getSelected(editPlace,
						PositionType.GUITAR_NOTE);
				if (selectedSounds.size() > 1) {
					toggleStringInSounds(editPlace, selectedSounds, string);
					return;
				}
				break;
			case HAND_SHAPE:
				toggleStringInHandShapes(editPlace, selectionManager.getSelected(editPlace, PositionType.HAND_SHAPE),
						string);
				return;
			default:
				break;
		}

		toggleStringForInsertable(editPlace, chartItemsHandler.getItemForInsert(chartData.sounds(editPlace)), string);
	}

	public void insertHandShape(final EditPlace editPlace) {
		final Insertable<HandShape> insertable = chartItemsHandler.getItemForInsert(chartData.handShapes(editPlace));

		selectionManager.clear();

		if (insertable.item != null) {
			new HandShapePane(chartData, charterFrame, chordTemplatesEditorTab, editPlace, insertable.item, () -> {});
			return;
		}

		undoSystem.addUndo(editPlace);

		final FractionalPosition endPosition = chartData.beats().getMinEndPositionAfter(insertable.position)
				.toFraction(chartData.beats()).position();

		final HandShape handShape = new HandShape(insertable.position, endPosition);
		final List<HandShape> handShapes = chartData.handShapes(editPlace);
		final int id = insertable.itemId == null ? 0 : insertable.itemId + 1;
		handShapes.add(id, handShape);
		arrangementFixer.fixLengths(handShapes);

		new HandShapePane(chartData, charterFrame, chordTemplatesEditorTab, editPlace, handShape, () -> {
			undoSystem.undo(editPlace);
			undoSystem.removeRedo();
		});
	}

	private void addNewHandShape(final EditPlace editPlace, final FractionalPosition position) {
		final FractionalPosition endPosition = chartData.beats().addGrid(position, 1).toFraction(chartData.beats())
				.position();

		final HandShape handShape = new HandShape(position, endPosition);
		final List<HandShape> handShapes = chartData.handShapes(editPlace);
		handShapes.add(handShape);
		handShapes.sort(IConstantFractionalPosition::compareTo);

		new HandShapePane(chartData, charterFrame, chordTemplatesEditorTab, editPlace, handShape, () -> {
			undoSystem.undo(editPlace);
			undoSystem.removeRedo();
		});
	}

	private void rightClickHandShape(final EditPlace editPlace, final PositionWithIdAndType handShapePosition) {
		selectionManager.clear();

		undoSystem.addUndo(editPlace);
		if (handShapePosition.handShape != null) {
			chartData.level(editPlace).handShapes.remove((int) handShapePosition.id);
			return;
		}

		addNewHandShape(editPlace, handShapePosition.toFraction(chartData.beats()).position());
	}

	@Override
	public void rightClick(final ChartPanel chartPanel, final MouseButtonPressReleaseData clickData) {
		if (clickData.pressHighlight.type == PositionType.EVENT_POINT) {
			if (clickData.isXDrag()) {
				return;
			}

			rightClickEventPoint(chartPanel.editPlace(), clickData.pressHighlight);
			return;
		}
		if (clickData.pressHighlight.type == PositionType.TONE_CHANGE) {
			if (clickData.isXDrag()) {
				return;
			}

			rightClickToneChange(chartPanel.editPlace(), clickData.pressHighlight);
			return;
		}
		if (clickData.pressHighlight.type == PositionType.FHP) {
			if (clickData.isXDrag()) {
				return;
			}

			rightClickFHP(chartPanel.editPlace(), clickData.pressHighlight);
			return;
		}
		if (clickData.pressHighlight.type == PositionType.GUITAR_NOTE) {
			rightClickGuitarNote(chartPanel, clickData);
			return;
		}
		if (clickData.pressHighlight.type == PositionType.HAND_SHAPE) {
			if (clickData.isXDrag()) {
				return;
			}

			rightClickHandShape(chartPanel.editPlace(), clickData.pressHighlight);
			return;
		}
	}

	private void changeNotesLength(final EditPlace editPlace, final int change) {
		chartItemsHandler.changeSoundsLength(editPlace,
				selectionManager.getSelected(editPlace, PositionType.GUITAR_NOTE), change,
				currentSelectionEditor.getEditedStrings());
	}

	private void changeHandShapesLength(final EditPlace editPlace, final int change) {
		chartItemsHandler.changePositionsWithLengthsByGrid(
				selectionManager.getSelectedElements(editPlace, PositionType.HAND_SHAPE),
				chartData.handShapes(editPlace), change);
	}

	@Override
	public void changeLength(final EditPlace editPlace, final int change) {
		if (System.currentTimeMillis() - lastScrollTime > scrollTimeoutForUndo) {
			undoSystem.addUndo(editPlace);
		}

		changeNotesLength(editPlace, change);
		changeHandShapesLength(editPlace, change);

		currentSelectionEditor.selectionChanged(false);
		lastScrollTime = System.currentTimeMillis();
	}

	private void setFretNumberTimer() {
		fretNumberTimer = nanoTime() / 1_000_000 + typingPartTimeout;
		typingClear = false;
	}

	@Override
	public void handleNumber(final ChartPanel chartPanel, final int number) {
		synchronized (this) {
			if (nanoTime() / 1_000_000 <= fretNumberTimer) {
				if (lastFretNumber * 10 + number <= InstrumentConfig.frets) {
					lastFretNumber = lastFretNumber * 10 + number;
				} else {
					lastFretNumber = number;
				}
			} else {
				clearNumbers();
				lastFretNumber = number;
			}

			setFretNumberTimer();
		}

		guitarSoundsHandler.setFret(chartPanel.editPlace(), lastFretNumber, typingNumber);
	}

	@Override
	public void clearNumbers() {
		fretNumberTimer = 0;
		lastFretNumber = 0;
		typingNumber = 0;
		typingClear = true;
	}

	public void switchTypingPart() {
		synchronized (this) {
			typingNumber++;
			lastFretNumber = 0;
			setFretNumberTimer();
		}
	}

	public TypingPart getTypingPart() {
		return new TypingPart(lastFretNumber, typingNumber % 2, 2);
	}
}
