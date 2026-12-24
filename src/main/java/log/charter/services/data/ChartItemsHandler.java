package log.charter.services.data;

import static java.util.Arrays.asList;
import static log.charter.util.CollectionUtils.getFromTo;
import static log.charter.util.CollectionUtils.map;

import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import log.charter.data.ChartData;
import log.charter.data.song.Arrangement;
import log.charter.data.song.BeatsMap.ImmutableBeatsMap;
import log.charter.data.song.EventPoint;
import log.charter.data.song.FHP;
import log.charter.data.song.HandShape;
import log.charter.data.song.Level;
import log.charter.data.song.ToneChange;
import log.charter.data.song.notes.ChordOrNote;
import log.charter.data.song.notes.CommonNote;
import log.charter.data.song.position.FractionalPosition;
import log.charter.data.song.position.fractional.IConstantFractionalPosition;
import log.charter.data.song.position.time.ConstantPosition;
import log.charter.data.song.position.virtual.IVirtualConstantPosition;
import log.charter.data.song.position.virtual.IVirtualPosition;
import log.charter.data.song.position.virtual.IVirtualPositionWithEnd;
import log.charter.data.song.vocals.Vocal;
import log.charter.data.types.PositionType;
import log.charter.data.undoSystem.UndoSystem;
import log.charter.services.data.fixers.ArrangementFixer;
import log.charter.services.data.fixers.LinkedNotesFixer;
import log.charter.services.data.selection.ISelectionAccessor;
import log.charter.services.data.selection.Selection;
import log.charter.services.data.selection.SelectionManager;
import log.charter.services.editModes.EditMode.EditPlace;
import log.charter.util.CollectionUtils;

public class ChartItemsHandler {
	public static class Insertable<T extends IConstantFractionalPosition> {
		public final FractionalPosition position;
		public final Integer itemId;
		public final T item;

		public Insertable(final FractionalPosition position, final Integer itemId, final T item) {
			this.position = position;
			this.itemId = itemId;
			this.item = item;
		}
	}

	private ArrangementFixer arrangementFixer;
	private ChartData chartData;
	private ChartTimeHandler chartTimeHandler;
	private SelectionManager selectionManager;
	private UndoSystem undoSystem;

	public void delete(final EditPlace editPlace) {
		final ISelectionAccessor<IVirtualConstantPosition> selectedAccessor = selectionManager
				.selectedAccessor(editPlace);
		if (selectedAccessor.type() == PositionType.NONE || selectedAccessor.type() == PositionType.BEAT) {
			return;
		}
		if (!selectedAccessor.isSelected(editPlace)) {
			return;
		}

		final List<Selection<IVirtualConstantPosition>> selected = selectedAccessor.getSelected(editPlace);

		undoSystem.addUndo(editPlace);
		selectionManager.clear();
		delete(editPlace, selectedAccessor.type(),
				selected.stream().map(selection -> selection.id).collect(Collectors.toList()));
	}

	private void deleteFromTo(final List<? extends IConstantFractionalPosition> items,
			final IConstantFractionalPosition from, final IConstantFractionalPosition to) {
		final Integer fromId = CollectionUtils.firstAfterEqual(items, from).findId();
		final Integer toId = CollectionUtils.lastBeforeEqual(items, to).findId();
		if (fromId == null || toId == null) {
			return;
		}

		for (int i = toId; i >= fromId; i--) {
			items.remove(i);
		}
	}

	private void deleteRelatedToNotes(final EditPlace editPlace, final PositionType type,
			final List<IVirtualConstantPosition> selectedElements) {
		final FractionalPosition selectionStart = selectedElements.get(0).toFraction(chartData.beats()).position();
		final IVirtualConstantPosition lastElement = selectedElements.get(selectedElements.size() - 1);
		FractionalPosition selectionEnd;
		if (lastElement instanceof FHP) {
			selectionEnd = ((FHP) lastElement).position();
		} else if (lastElement instanceof ChordOrNote) {
			selectionEnd = ((ChordOrNote) lastElement).endPosition();
		} else if (lastElement instanceof HandShape) {
			selectionEnd = ((HandShape) lastElement).endPosition();
		} else {
			selectionEnd = lastElement.toFraction(chartData.beats()).position();
		}

		undoSystem.addUndo(editPlace);
		selectionManager.clear();

		deleteFromTo(chartData.fhps(editPlace), selectionStart, selectionEnd);
		deleteFromTo(chartData.sounds(editPlace), selectionStart, selectionEnd);
		deleteFromTo(chartData.handShapes(editPlace), selectionStart, selectionEnd);

		arrangementFixer.fixNoteLengths(chartData.sounds(editPlace));
	}

	public void deleteRelated(final EditPlace editPlace) {
		final ISelectionAccessor<IVirtualConstantPosition> selectedAccessor = selectionManager
				.selectedAccessor(editPlace);
		if (!selectedAccessor.isSelected(editPlace)) {
			return;
		}

		switch (selectedAccessor.type()) {
			case FHP:
			case GUITAR_NOTE:
			case HAND_SHAPE:
				deleteRelatedToNotes(editPlace, selectedAccessor.type(),
						selectedAccessor.getSelectedElements(editPlace));
				break;
			default:
				delete(editPlace);
				break;
		}
	}

	public void delete(final EditPlace editPlace, final PositionType type, final List<Integer> idsToDelete) {
		if (type == PositionType.NONE || type == PositionType.BEAT//
				|| idsToDelete.isEmpty()) {
			return;
		}

		idsToDelete.sort((a, b) -> -Integer.compare(a, b));
		final List<?> items = type.manager().getItems(chartData, editPlace);
		idsToDelete.forEach(id -> items.remove((int) id));

		if (type == PositionType.TONE_CHANGE) {
			chartData.arrangement(editPlace).tones = chartData.arrangement(editPlace).toneChanges.stream()//
					.map(toneChange -> toneChange.toneName)//
					.collect(Collectors.toCollection(HashSet::new));
		}

		switch (type) {
			case GUITAR_NOTE:
				arrangementFixer.fixNoteLengths(chartData.sounds(editPlace));
				break;
			default:
				break;
		}
	}

	private <T extends IVirtualPosition> void snapPositions(final Stream<T> positions, final List<T> allPositions) {
		positions.forEach(p -> chartData.beats().snap(p));
		if (allPositions != null) {
			clearRepeatedPositions(allPositions);
		}
	}

	private <T extends IVirtualConstantPosition> void clearRepeatedPositions(final List<T> positions) {
		if (positions.isEmpty()) {
			return;
		}

		final Comparator<IVirtualConstantPosition> comparator = IVirtualConstantPosition.comparator(chartData.beats());
		for (int i = positions.size() - 1; i > 0; i--) {
			if (comparator.compare(positions.get(i), positions.get(i - 1)) == 0) {
				positions.remove(i);
			}
		}
	}

	private void snapNotePositions(final EditPlace editPlace, Stream<ChordOrNote> positions) {
		positions = positions.peek(c -> (c.isNote() ? c.note().bendValues.stream()
				: c.chord().chordNotes.values().stream().flatMap(n -> n.bendValues.stream()))//
				.forEach(p -> chartData.beats().snap(p)));

		final List<ChordOrNote> sounds = chartData.sounds(editPlace);
		snapPositions(positions, sounds);

		arrangementFixer.fixNoteLengths(sounds);
	}

	private <T extends IVirtualPositionWithEnd> void snapPositionsWithLength(final Stream<T> positions,
			final List<T> allPositions) {
		snapPositions(positions, allPositions);
		arrangementFixer.fixLengths(allPositions);
	}

	private <C extends IVirtualConstantPosition> void reselectAfterSnapping(final EditPlace editPlace,
			final PositionType type, final Collection<Selection<C>> selected) {
		final List<C> selectedPositions = map(selected, s -> s.selectable);

		selectionManager.clear();
		selectionManager.addSelectionForPositions(editPlace, type, selectedPositions);
	}

	public <T extends IVirtualPosition> void snapSelected(final EditPlace editPlace) {
		final ISelectionAccessor<T> accessor = selectionManager.selectedAccessor(editPlace);
		if (!accessor.isSelected(editPlace) || asList(PositionType.BEAT, PositionType.NONE).contains(accessor.type())) {
			return;
		}

		undoSystem.addUndo(editPlace);

		final List<Selection<T>> selected = accessor.getSelected(editPlace);
		switch (accessor.type()) {
			case EVENT_POINT:
				snapPositions(selected.stream().map(selection -> (EventPoint) selection.selectable),
						chartData.eventPoints(editPlace));
				clearRepeatedPositions(chartData.eventPoints(editPlace));
				break;
			case FHP:
				snapPositions(selected.stream().map(selection -> (FHP) selection.selectable),
						chartData.fhps(editPlace));
				break;
			case TONE_CHANGE:
				snapPositions(selected.stream().map(selection -> (ToneChange) selection.selectable),
						chartData.toneChanges(editPlace));
				break;
			case GUITAR_NOTE:
				snapNotePositions(editPlace, selected.stream().map(selection -> (ChordOrNote) selection.selectable));
				break;
			case HAND_SHAPE:
				snapPositionsWithLength(selected.stream().map(selection -> (HandShape) selection.selectable),
						chartData.handShapes(editPlace));
				break;
			case VOCAL:
				snapPositionsWithLength(selected.stream().map(selection -> (Vocal) selection.selectable),
						chartData.vocals(editPlace).vocals);
				break;
			default:
				break;
		}

		reselectAfterSnapping(editPlace, accessor.type(), selected);
	}

	private void snapAllOnVocals(final EditPlace editPlace, final ISelectionAccessor<Vocal> accessor) {
		undoSystem.addUndo(editPlace);

		final List<Selection<Vocal>> selected = accessor.getSelected(editPlace);
		final FractionalPosition from = new FractionalPosition(
				selected.get(0).selectable.toFraction(chartData.beats()).position());
		final FractionalPosition to = new FractionalPosition(
				selected.get(selected.size() - 1).selectable.toFraction(chartData.beats()).position());
		snapPositionsWithLength(getFromTo(chartData.vocals(editPlace).vocals, from, to).stream(),
				chartData.vocals(editPlace).vocals);

		reselectAfterSnapping(editPlace, accessor.type(), selected);
	}

	private <T extends IVirtualPosition> void snapAllOnGuitar(final EditPlace editPlace,
			final ISelectionAccessor<T> accessor) {
		undoSystem.addUndo(editPlace);

		final List<Selection<T>> selected = accessor.getSelected(editPlace);
		final FractionalPosition from = new FractionalPosition(
				selected.get(0).selectable.toFraction(chartData.beats()).position());
		final FractionalPosition to = new FractionalPosition(
				selected.get(selected.size() - 1).selectable.toFraction(chartData.beats()).position());
		final Arrangement arrangement = chartData.arrangement(editPlace);
		final Level level = chartData.level(editPlace);
		final Comparator<IVirtualConstantPosition> comparator = IVirtualConstantPosition.comparator(chartData.beats());

		snapPositions(getFromTo(arrangement.eventPoints, from, to, comparator).stream(), arrangement.eventPoints);
		snapPositions(getFromTo(arrangement.toneChanges, from, to, comparator).stream(), arrangement.toneChanges);
		snapPositions(getFromTo(level.fhps, from, to, comparator).stream(), level.fhps);
		snapNotePositions(editPlace, getFromTo(level.sounds, from, to, comparator).stream());
		snapPositionsWithLength(getFromTo(level.handShapes, from, to, comparator).stream(), level.handShapes);

		reselectAfterSnapping(editPlace, accessor.type(), selected);
	}

	@SuppressWarnings("unchecked")
	public <T extends IVirtualPosition> void snapAll(final EditPlace editPlace) {
		final ISelectionAccessor<T> accessor = selectionManager.selectedAccessor(editPlace);
		if (!accessor.isSelected(editPlace)) {
			return;
		}

		switch (editPlace.editMode) {
			case GUITAR:
				snapAllOnGuitar(editPlace, accessor);
				break;
			case VOCALS:
				if (accessor.type() == PositionType.VOCAL) {
					snapAllOnVocals(editPlace, (ISelectionAccessor<Vocal>) accessor);
				}
				break;
			case TEMPO_MAP:
			case EMPTY:
			default:
				break;
		}
	}

	public void mapSounds(final EditPlace editPlace, final Function<ChordOrNote, ChordOrNote> mapper) {
		final List<ChordOrNote> sounds = chartData.sounds(editPlace);
		final List<Selection<ChordOrNote>> selected = selectionManager.getSelected(editPlace, PositionType.GUITAR_NOTE);

		for (final Selection<ChordOrNote> selection : selected) {
			sounds.set(selection.id, mapper.apply(selection.selectable));
		}
	}

	private <P extends IVirtualPositionWithEnd> void changePositionLength(final ImmutableBeatsMap beats,
			final P position, final int gridsChange) {
		position.endPosition(beats, beats.addGrid(position.endPosition(), gridsChange));
	}

	public <P extends IVirtualPositionWithEnd> void changePositionsWithLengthsByGrid(final List<P> toChange,
			final List<P> allPositions, final int gridsChange) {
		final ImmutableBeatsMap beats = chartData.beats();
		for (final P selected : toChange) {
			changePositionLength(beats, selected, gridsChange);
		}

		arrangementFixer.fixLengths(allPositions);
	}

	private void changeNoteLength(final ImmutableBeatsMap beats, final List<ChordOrNote> sounds, final CommonNote note,
			final int id, final int gridsChange) {
		if (note.linkNext()) {
			LinkedNotesFixer.fixLinkedNote(note, id, sounds);
			return;
		}

		IVirtualConstantPosition endPosition = note.endPosition();
		endPosition = beats.addGrid(endPosition, gridsChange);
		note.endPosition(endPosition.toFraction(beats).position());

		arrangementFixer.fixNoteLengthWithoutCutting(note, id, sounds);
	}

	public void changeSoundsLength(final EditPlace editPlace, final List<Selection<ChordOrNote>> toChange,
			final int gridsChange, final Set<Integer> editedStrings) {
		final ImmutableBeatsMap beats = chartData.beats();
		final List<ChordOrNote> sounds = chartData.sounds(editPlace);

		for (final Selection<ChordOrNote> selected : toChange) {
			selected.selectable.notes().forEach(note -> {
				if (!editedStrings.contains(note.string())) {
					return;
				}

				changeNoteLength(beats, sounds, note, selected.id, gridsChange);
			});
		}
	}

	public <T extends IConstantFractionalPosition> Insertable<T> getItemForInsert(final List<T> items) {
		final FractionalPosition position = chartData.beats()
				.getPositionFromGridClosestTo(new ConstantPosition(chartTimeHandler.time()));

		final Integer id = CollectionUtils.lastBeforeEqual(items, position).findId();
		final T item = id == null ? null : items.get(id);
		if (item != null && item.position().equals(position)) {
			return new Insertable<>(position, id, item);
		}

		return new Insertable<>(position, id, null);
	}
}
