package log.charter.services.data;

import static java.util.Arrays.asList;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.stream.Collectors;

import log.charter.data.ChartData;
import log.charter.data.song.BendValue;
import log.charter.data.song.ChordTemplate;
import log.charter.data.song.enums.BassPickingTechnique;
import log.charter.data.song.enums.HOPO;
import log.charter.data.song.enums.Harmonic;
import log.charter.data.song.enums.Mute;
import log.charter.data.song.notes.Chord;
import log.charter.data.song.notes.ChordNote;
import log.charter.data.song.notes.ChordOrNote;
import log.charter.data.song.notes.CommonNote;
import log.charter.data.song.notes.CommonNoteWithFret;
import log.charter.data.song.notes.GuitarSound;
import log.charter.data.song.notes.Note;
import log.charter.data.song.notes.NoteInterface;
import log.charter.data.song.position.FractionalPosition;
import log.charter.data.types.PositionType;
import log.charter.data.undoSystem.UndoSystem;
import log.charter.gui.components.tabs.chordEditor.ChordTemplatesEditorTab;
import log.charter.gui.components.tabs.selectionEditor.CurrentSelectionEditor;
import log.charter.services.data.fixers.ArrangementFixer;
import log.charter.services.data.selection.ISelectionAccessor;
import log.charter.services.data.selection.Selection;
import log.charter.services.data.selection.SelectionManager;
import log.charter.services.editModes.EditMode.EditPlace;
import log.charter.util.collections.Pair;

public class GuitarSoundsStatusesHandler {
	private static Map<Mute, Mute> mutesCycleMap = getCycleMap(asList(Mute.NONE, Mute.PALM, Mute.FULL));
	private static Map<BassPickingTechnique, BassPickingTechnique> popSlapCycleMap = getCycleMap(
			asList(BassPickingTechnique.NONE, BassPickingTechnique.SLAP, BassPickingTechnique.POP));
	private static Map<HOPO, HOPO> hoposCycleMap = getCycleMap(
			asList(HOPO.NONE, HOPO.HAMMER_ON, HOPO.PULL_OFF, HOPO.TAP));
	private static Map<Harmonic, Harmonic> harmonicsCycleMap = getCycleMap(
			asList(Harmonic.NONE, Harmonic.NORMAL, Harmonic.PINCH));
	private static Map<Boolean, Boolean> booleanCycleMap = getCycleMap(asList(false, true));

	private static <T> T getNextCyclicalValue(final List<T> values, final T value) {
		return values.get((values.indexOf(value) + 1) % values.size());
	}

	private static <T> Map<T, T> getCycleMap(final List<T> values) {
		final Map<T, T> map = new HashMap<>();
		for (final T value : values) {
			map.put(value, getNextCyclicalValue(values, value));
		}

		return map;
	}

	private ArrangementFixer arrangementFixer;
	private ChartData chartData;
	private ChordTemplatesEditorTab chordTemplatesEditorTab;
	private CurrentSelectionEditor currentSelectionEditor;
	private SelectionManager selectionManager;
	private UndoSystem undoSystem;

	public <T> void singleToggleOnAllSelectedNotesWithBaseValue(final EditPlace editPlace,
			final Function<ChordOrNote, T> baseValueGetter, final BiConsumer<ChordOrNote, T> handler) {
		final ISelectionAccessor<ChordOrNote> selectedAccessor = selectionManager.accessor(editPlace,
				PositionType.GUITAR_NOTE);
		if (!selectedAccessor.isSelected(editPlace)) {
			return;
		}

		final List<Selection<ChordOrNote>> selected = selectedAccessor.getSelected(editPlace);
		final T baseValue = baseValueGetter.apply(selected.get(0).selectable);

		undoSystem.addUndo(editPlace);
		selected.forEach(selectedValue -> handler.accept(selectedValue.selectable, baseValue));

		currentSelectionEditor.selectionChanged(false);
	}

	private <T> T getNewValueNotes(final Map<T, T> cycleMap, final ChordOrNote sound, final Set<Integer> editedStrings,
			final Function<CommonNote, T> getter, final T defaultValue) {
		return cycleMap.get(sound.notes()//
				.filter(n -> editedStrings.contains(n.string()))//
				.findFirst()//
				.map(getter)//
				.orElse(defaultValue));
	}

	private List<? extends CommonNote> getNotesToChange(final List<Selection<ChordOrNote>> selected,
			final Set<Integer> editedStrings) {
		return selected.stream().flatMap(v -> v.selectable.notes()).filter(n -> editedStrings.contains(n.string()))
				.collect(Collectors.toList());
	}

	public <T> void cyclicalToggleNotes(final EditPlace editPlace, final Map<T, T> cycleMap,
			final Function<CommonNote, T> getter, final BiConsumer<CommonNote, T> setter, final T defaultValue) {
		final ISelectionAccessor<ChordOrNote> selectedAccessor = selectionManager.accessor(editPlace,
				PositionType.GUITAR_NOTE);
		if (!selectedAccessor.isSelected(editPlace)) {
			return;
		}

		final List<Selection<ChordOrNote>> selected = selectedAccessor.getSelected(editPlace);
		final Set<Integer> editedStrings = currentSelectionEditor.getEditedStrings();
		final T valueToSet = getNewValueNotes(cycleMap, selected.get(0).selectable, editedStrings, getter,
				defaultValue);

		final List<? extends CommonNote> notesToChange = getNotesToChange(selected, editedStrings);
		if (notesToChange.isEmpty()) {
			return;
		}

		undoSystem.addUndo(editPlace);
		notesToChange.forEach(n -> setter.accept(n, valueToSet));
		currentSelectionEditor.selectionChanged(false);
	}

	public <T> void independentCyclicalToggleNotes(final EditPlace editPlace, final Map<T, T> cycleMap,
			final Function<CommonNote, T> getter, final BiConsumer<CommonNote, T> setter) {
		final ISelectionAccessor<ChordOrNote> selectedAccessor = selectionManager.accessor(editPlace,
				PositionType.GUITAR_NOTE);
		if (!selectedAccessor.isSelected(editPlace)) {
			return;
		}

		final List<Selection<ChordOrNote>> selected = selectedAccessor.getSelected(editPlace);
		final Set<Integer> editedStrings = currentSelectionEditor.getEditedStrings();

		final List<? extends CommonNote> notesToChange = getNotesToChange(selected, editedStrings);
		if (notesToChange.isEmpty()) {
			return;
		}

		undoSystem.addUndo(editPlace);
		notesToChange.forEach(n -> setter.accept(n, cycleMap.get(getter.apply(n))));
		currentSelectionEditor.selectionChanged(false);
	}

	public <T> void cyclicalToggleSound(final EditPlace editPlace, final Map<T, T> cycleMap,
			final Function<GuitarSound, T> getter, final BiConsumer<GuitarSound, T> setter) {
		final ISelectionAccessor<ChordOrNote> selectedAccessor = selectionManager.accessor(editPlace,
				PositionType.GUITAR_NOTE);
		if (!selectedAccessor.isSelected(editPlace)) {
			return;
		}

		final List<Selection<ChordOrNote>> selected = selectedAccessor.getSelected(editPlace);
		final T valueToSet = cycleMap.get(getter.apply(selected.get(0).selectable.asGuitarSound()));

		undoSystem.addUndo(editPlace);
		selected.forEach(selectedValue -> setter.accept(selectedValue.selectable.asGuitarSound(), valueToSet));
		currentSelectionEditor.selectionChanged(false);
	}

	public <T> void independentCyclicalToggleSound(final EditPlace editPlace, final Map<T, T> cycleMap,
			final Function<GuitarSound, T> getter, final BiConsumer<GuitarSound, T> setter) {
		final ISelectionAccessor<ChordOrNote> selectedAccessor = selectionManager.accessor(editPlace,
				PositionType.GUITAR_NOTE);
		if (!selectedAccessor.isSelected(editPlace)) {
			return;
		}

		final List<Selection<ChordOrNote>> selected = selectedAccessor.getSelected(editPlace);

		undoSystem.addUndo(editPlace);
		selected.forEach(selectedValue -> {
			final GuitarSound sound = selectedValue.selectable.asGuitarSound();
			setter.accept(sound, cycleMap.get(getter.apply(sound)));
		});
		currentSelectionEditor.selectionChanged(false);
	}

	public <T> void cyclicalToggleChord(final EditPlace editPlace, final Map<T, T> cycleMap,
			final Function<Chord, T> getter, final BiConsumer<Chord, T> setter, final boolean independently) {
		final ISelectionAccessor<ChordOrNote> selectedAccessor = selectionManager.accessor(editPlace,
				PositionType.GUITAR_NOTE);
		if (!selectedAccessor.isSelected(editPlace)) {
			return;
		}

		final List<Selection<ChordOrNote>> selected = selectedAccessor.getSelected(editPlace);
		final List<Chord> chords = selected.stream().filter(s -> s.selectable.isChord())//
				.map(s -> s.selectable.chord())//
				.collect(Collectors.toList());
		if (chords.isEmpty()) {
			return;
		}

		undoSystem.addUndo(editPlace);
		if (independently) {
			chords.forEach(chord -> setter.accept(chord, cycleMap.get(getter.apply(chord))));
			currentSelectionEditor.selectionChanged(false);
		} else {
			final T valueToSet = cycleMap.get(getter.apply(chords.get(0)));
			chords.forEach(chord -> setter.accept(chord, valueToSet));
			currentSelectionEditor.selectionChanged(false);
		}
	}

	public void toggleAccent(final EditPlace editPlace) {
		cyclicalToggleSound(editPlace, booleanCycleMap, sound -> sound.accent,
				(sound, accent) -> sound.accent = accent);
	}

	public void toggleAccentIndependently(final EditPlace editPlace) {
		independentCyclicalToggleSound(editPlace, booleanCycleMap, sound -> sound.accent,
				(sound, accent) -> sound.accent = accent);
	}

	public void toggleHarmonic(final EditPlace editPlace) {
		cyclicalToggleNotes(editPlace, harmonicsCycleMap, CommonNote::harmonic, CommonNote::harmonic, Harmonic.NONE);
	}

	public void toggleHarmonicIndependently(final EditPlace editPlace) {
		independentCyclicalToggleNotes(editPlace, harmonicsCycleMap, CommonNote::harmonic, CommonNote::harmonic);
	}

	public void toggleHOPO(final EditPlace editPlace) {
		cyclicalToggleNotes(editPlace, hoposCycleMap, CommonNote::hopo, CommonNote::hopo, HOPO.NONE);
	}

	public void toggleHOPOIndependently(final EditPlace editPlace) {
		independentCyclicalToggleNotes(editPlace, hoposCycleMap, CommonNote::hopo, CommonNote::hopo);
	}

	public void toggleIgnore(final EditPlace editPlace) {
		cyclicalToggleSound(editPlace, booleanCycleMap, sound -> sound.ignore,
				(sound, ignore) -> sound.ignore = ignore);
	}

	public void toggleIgnoreIndependently(final EditPlace editPlace) {
		independentCyclicalToggleSound(editPlace, booleanCycleMap, sound -> sound.ignore,
				(sound, ignore) -> sound.ignore = ignore);
	}

	public void toggleMute(final EditPlace editPlace) {
		cyclicalToggleNotes(editPlace, mutesCycleMap, CommonNote::mute, CommonNote::mute, Mute.NONE);
	}

	public void toggleMuteIndependently(final EditPlace editPlace) {
		independentCyclicalToggleNotes(editPlace, mutesCycleMap, CommonNote::mute, CommonNote::mute);
	}

	public void toggleOnlyBox(final EditPlace editPlace, final boolean independently) {
		cyclicalToggleChord(editPlace, booleanCycleMap, chord -> chord.forceNoNotes,
				(chord, forceNoNotes) -> chord.forceNoNotes = forceNoNotes, independently);
	}

	public void togglePassNotes(final EditPlace editPlace) {
		cyclicalToggleSound(editPlace, booleanCycleMap, sound -> sound.passOtherNotes,
				(sound, passOtherNotes) -> sound.passOtherNotes = passOtherNotes);
	}

	public void togglePassNotesIndependently(final EditPlace editPlace) {
		independentCyclicalToggleSound(editPlace, booleanCycleMap, sound -> sound.passOtherNotes,
				(sound, passOtherNotes) -> sound.passOtherNotes = passOtherNotes);
	}

	public void toggleSlapPop(final EditPlace editPlace) {
		cyclicalToggleNotes(editPlace, popSlapCycleMap, CommonNote::bassPicking, CommonNote::bassPicking,
				BassPickingTechnique.NONE);
	}

	public void toggleSlapPopIndependently(final EditPlace editPlace) {
		independentCyclicalToggleNotes(editPlace, popSlapCycleMap, CommonNote::bassPicking, CommonNote::bassPicking);
	}

	public void toggleSplit(final EditPlace editPlace, final boolean independently) {
		cyclicalToggleChord(editPlace, booleanCycleMap, chord -> chord.splitIntoNotes,
				(chord, splitIntoNotes) -> chord.splitIntoNotes = splitIntoNotes, independently);
	}

	public void toggleTremolo(final EditPlace editPlace) {
		cyclicalToggleNotes(editPlace, booleanCycleMap, CommonNote::tremolo, CommonNote::tremolo, false);
	}

	public void toggleTremoloIndependently(final EditPlace editPlace) {
		independentCyclicalToggleNotes(editPlace, booleanCycleMap, CommonNote::tremolo, CommonNote::tremolo);
	}

	public void toggleVibrato(final EditPlace editPlace) {
		cyclicalToggleNotes(editPlace, booleanCycleMap, CommonNote::vibrato, CommonNote::vibrato, false);
	}

	public void toggleVibratoIndependently(final EditPlace editPlace) {
		independentCyclicalToggleNotes(editPlace, booleanCycleMap, CommonNote::vibrato, CommonNote::vibrato);
	}

	private void updateLinkedNotesFrets(final CommonNoteWithFret note, final Note nextNote) {
		nextNote.fret = note.slideTo() == null ? note.fret() : note.slideTo();
	}

	private void updateLinkedNotesFrets(final EditPlace editPlace, final CommonNoteWithFret note,
			final Chord nextChord) {
		final int fret = note.slideTo() == null ? note.fret() : note.slideTo();
		final int string = note.string();
		final ChordTemplate chordTemplate = new ChordTemplate(
				chartData.chordTemplates(editPlace).get(nextChord.templateId()));
		if (chordTemplate.frets.get(string) == fret) {
			return;
		}

		chordTemplate.frets.put(string, fret);
		nextChord.updateTemplate(chartData.arrangement(editPlace).getChordTemplateIdWithSave(chordTemplate),
				chordTemplate);
		chordTemplatesEditorTab.refreshTemplates();
	}

	private void updateLinkedNotesBends(final CommonNote note, final NoteInterface nextNote) {
		if (note.bendValues().isEmpty()) {
			return;
		}

		final BigDecimal lastBendValue = note.bendValues().get(note.bendValues().size() - 1).bendValue;
		if (nextNote.bendValues().isEmpty() && lastBendValue.compareTo(BigDecimal.ZERO) != 0) {
			nextNote.bendValues().add(new BendValue(nextNote.position(), lastBendValue));
			return;
		}

		if (lastBendValue.compareTo(BigDecimal.ZERO) == 0 && nextNote.bendValues().isEmpty()) {
			return;
		}

		final BendValue firstBend = nextNote.bendValues().get(0);
		if (firstBend.compareTo(nextNote) != 0) {
			nextNote.bendValues().add(new BendValue(new FractionalPosition(), lastBendValue));
		} else if (firstBend.bendValue.compareTo(lastBendValue) != 0) {
			firstBend.bendValue = lastBendValue;
		}
	}

	private void updateLinkedNote(final EditPlace editPlace, final List<ChordOrNote> sounds, final int id) {
		final ChordOrNote sound = sounds.get(id);
		sound.notesWithFrets(chartData.chordTemplates(editPlace)).forEach(n -> {
			if (n.slideTo() != null) {
				n.unpitchedSlide(!n.linkNext());
			}

			CommonNoteWithFret currentSound = n;
			int currentId = id;
			while (currentSound != null && currentSound.linkNext()) {
				final Pair<Integer, ChordOrNote> nextSound = ChordOrNote.findNextSoundWithIdOnString(n.string(),
						currentId + 1, sounds);
				if (nextSound == null) {
					break;
				}

				if (nextSound.b.isNote()) {
					final Note nextNote = nextSound.b.note();
					updateLinkedNotesFrets(currentSound, nextNote);
					updateLinkedNotesBends(currentSound, nextNote);
					currentSound = new CommonNoteWithFret(nextNote);
				} else {
					final Chord nextChord = nextSound.b.chord();
					final ChordNote nextNote = nextChord.chordNotes.get(n.string());
					updateLinkedNotesFrets(editPlace, currentSound, nextChord);
					updateLinkedNotesBends(currentSound, nextNote);

					final ChordTemplate chordTemplate = chartData.chordTemplates(editPlace).get(nextChord.templateId());
					final int fret = chordTemplate.frets.get(n.string());
					final Integer finger = chordTemplate.fingers.get(n.string());
					currentSound = new CommonNoteWithFret(nextChord, n.string(), fret, finger);
				}

				currentId = nextSound.a;
			}

			final ChordOrNote previousSound = ChordOrNote.findPreviousSoundOnString(n.string(), id - 1, sounds);
			if (previousSound != null && previousSound.linkNext(n.string())) {
				if (previousSound.isNote()) {
					final Note previousNote = previousSound.note();
					if (previousNote.fret == n.fret()) {
						previousNote.slideTo = null;
					} else {
						previousNote.slideTo = n.fret();
					}

					previousNote.unpitchedSlide = false;
				} else {
					final Chord previousChord = previousSound.chord();
					final ChordNote previousNote = previousChord.chordNotes.get(n.string());
					final ChordTemplate chordTemplate = chartData.chordTemplates(editPlace)
							.get(previousChord.templateId());
					if (chordTemplate.frets.get(n.string()) == n.fret()) {
						previousNote.slideTo = null;
					} else {
						previousNote.slideTo = n.fret();
					}
				}
			}
		});
	}

	public void updateLinkedNote(final EditPlace editPlace, final int id) {
		updateLinkedNote(editPlace, chartData.sounds(editPlace), id);
	}

	public void updateLinkedNotes(final EditPlace editPlace, final List<Integer> ids) {
		ids.sort(null);
		final List<ChordOrNote> sounds = chartData.sounds(editPlace);

		for (final int id : ids) {
			updateLinkedNote(editPlace, sounds, id);
		}
	}

	public void toggleLinkNext(final EditPlace editPlace) {
		final ISelectionAccessor<ChordOrNote> selectedAccessor = selectionManager.accessor(editPlace,
				PositionType.GUITAR_NOTE);
		if (!selectedAccessor.isSelected(editPlace)) {
			return;
		}

		cyclicalToggleNotes(editPlace, booleanCycleMap, CommonNote::linkNext, CommonNote::linkNext, false);

		final List<Selection<ChordOrNote>> selected = selectedAccessor.getSelected(editPlace);
		arrangementFixer.fixNoteLengths(chartData.sounds(editPlace), selected.get(0).id,
				selected.get(selected.size() - 1).id);

		updateLinkedNotes(editPlace, selected.stream().map(s -> s.id).collect(Collectors.toCollection(ArrayList::new)));

		currentSelectionEditor.selectionChanged(false);
	}

	public void toggleLinkNextIndependently(final EditPlace editPlace) {
		final ISelectionAccessor<ChordOrNote> selectedAccessor = selectionManager.accessor(editPlace,
				PositionType.GUITAR_NOTE);
		if (!selectedAccessor.isSelected(editPlace)) {
			return;
		}

		independentCyclicalToggleNotes(editPlace, booleanCycleMap, CommonNote::linkNext, CommonNote::linkNext);

		final List<Selection<ChordOrNote>> selected = selectedAccessor.getSelected(editPlace);
		arrangementFixer.fixNoteLengths(chartData.sounds(editPlace), selected.get(0).id,
				selected.get(selected.size() - 1).id);
		updateLinkedNotes(editPlace, selected.stream().map(s -> s.id).collect(Collectors.toCollection(ArrayList::new)));

		currentSelectionEditor.selectionChanged(false);
	}
}
