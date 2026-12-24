package log.charter.services.mouseAndKeyboard;

import static java.lang.Math.abs;
import static log.charter.gui.chartPanelDrawers.common.DrawerUtils.constants;
import static log.charter.services.mouseAndKeyboard.PositionWithStringOrNoteId.fromNoteId;
import static log.charter.services.mouseAndKeyboard.PositionWithStringOrNoteId.fromPosition;
import static log.charter.util.CollectionUtils.closest;
import static log.charter.util.CollectionUtils.firstAfter;
import static log.charter.util.CollectionUtils.lastBefore;
import static log.charter.util.CollectionUtils.max;
import static log.charter.util.CollectionUtils.min;
import static log.charter.util.ScalingUtils.xToPosition;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import log.charter.data.ChartData;
import log.charter.data.song.Beat;
import log.charter.data.song.BeatsMap.ImmutableBeatsMap;
import log.charter.data.song.EventPoint;
import log.charter.data.song.ToneChange;
import log.charter.data.song.notes.ChordOrNote;
import log.charter.data.song.position.FractionalPosition;
import log.charter.data.song.position.fractional.IConstantFractionalPosition;
import log.charter.data.song.position.time.ConstantPosition;
import log.charter.data.song.position.time.IConstantPosition;
import log.charter.data.song.position.time.Position;
import log.charter.data.song.position.virtual.IVirtualConstantPosition;
import log.charter.data.types.PositionType;
import log.charter.data.types.PositionWithIdAndType;
import log.charter.data.types.SpecialPositionType;
import log.charter.gui.ChartPanel;
import log.charter.gui.chartPanelDrawers.common.DrawerUtils.DrawerConstants;
import log.charter.gui.chartPanelDrawers.instruments.guitar.GuitarDrawerUtils;
import log.charter.gui.chartPanelDrawers.instruments.guitar.GuitarDrawerUtils.ItemWithDrawingPosition;
import log.charter.services.data.ChartTimeHandler;
import log.charter.services.data.selection.SelectionManager;
import log.charter.services.editModes.EditMode;
import log.charter.services.editModes.EditMode.EditPlace;
import log.charter.util.CollectionUtils;
import log.charter.util.collections.Pair;
import log.charter.util.grid.GridPosition;

public class HighlightManager {
	private class PositionsWithStringsCalculator {
		private final EditPlace editPlace;
		private final double fromPosition;
		private final double toPosition;
		private final FractionalPosition fromPositionFractional;
		private final FractionalPosition toPositionFractional;
		private final int fromY;
		private final int toY;

		private final List<PositionWithStringOrNoteId> positions = new ArrayList<>();
		private final List<PositionWithStringOrNoteId> noteChordPositions = new ArrayList<>();

		public PositionsWithStringsCalculator(final EditPlace editPlace, final double fromPosition,
				final double toPosition, final int fromY, final int toY) {
			this.editPlace = editPlace;
			this.fromPosition = fromPosition;
			this.toPosition = toPosition;
			fromPositionFractional = FractionalPosition.fromTime(chartData.beats(), fromPosition);
			toPositionFractional = FractionalPosition.fromTime(chartData.beats(), toPosition);
			this.fromY = fromY;
			this.toY = toY;
		}

		private int getLane(final double position) {
			final DrawerConstants constants = constants(chartData, editPlace);

			final double distance = position - fromPosition;
			final double maxDistance = toPosition - fromPosition;
			if (distance == 0 || maxDistance == 0) {
				return constants.yToString(fromY, chartData.strings(editPlace));
			}

			final int y = (int) (fromY + (toY - fromY) * distance / maxDistance);
			return constants.yToString(y, chartData.strings(editPlace));
		}

		private void addAvailablePositions() {
			final ImmutableBeatsMap beats = chartData.beats();
			final GridPosition<Beat> gridPosition = GridPosition.create(beats, fromPositionFractional);

			while (gridPosition.compareTo(toPositionFractional) <= 0) {
				final FractionalPosition position = gridPosition.fractionalPosition();
				final int lane = getLane(position.toPosition(beats).position());
				positions.add(fromPosition(position, lane));

				gridPosition.next();
			}
		}

		private void addGuitarNotePositions() {
			final List<ChordOrNote> sounds = chartData.sounds(editPlace);
			final int idFrom = lastBefore(sounds, fromPositionFractional).findId(0);
			final int idTo = firstAfter(sounds, toPositionFractional).findId(sounds.size() - 1);

			final ImmutableBeatsMap beats = chartData.beats();
			for (int i = idFrom; i <= idTo; i++) {
				final ChordOrNote chordOrNote = sounds.get(i);
				if (chordOrNote.compareTo(fromPositionFractional) >= 0
						&& chordOrNote.compareTo(toPositionFractional) <= 0) {
					noteChordPositions.add(fromNoteId(i, chordOrNote, getLane(chordOrNote.position(beats))));
				}
			}
		}

		public List<PositionWithStringOrNoteId> getPositionsWithStrings() {
			addAvailablePositions();
			addGuitarNotePositions();

			final List<PositionWithStringOrNoteId> finalPositions = new ArrayList<>();

			final ImmutableBeatsMap beats = chartData.beats();
			for (final PositionWithStringOrNoteId position : positions) {
				boolean isCloseToNoteOrChord = false;
				for (final PositionWithStringOrNoteId noteOrChord : noteChordPositions) {
					if (abs(noteOrChord.position(beats) - position.position(beats)) < 20) {
						isCloseToNoteOrChord = true;
						break;
					}
				}

				if (!isCloseToNoteOrChord) {
					finalPositions.add(position);
				}
			}
			finalPositions.addAll(noteChordPositions);
			finalPositions.sort(IConstantFractionalPosition::compareTo);

			return finalPositions;
		}
	}

	private ChartData chartData;
	private ChartTimeHandler chartTimeHandler;
	private GuitarDrawerUtils guitarDrawerUtils;
	private SelectionManager selectionManager;

	private IConstantPosition snapBeat(final double position) {
		final Beat beat = closest(chartData.beats(), new Position(position), IConstantPosition::compareTo,
				p -> p.position()).find();
		return new ConstantPosition(beat == null ? position : beat.position());
	}

	private IConstantFractionalPosition snapNotFHP(final double position) {
		return chartData.beats().getPositionFromGridClosestTo(new Position(position)).toFraction(chartData.beats());
	}

	private IConstantFractionalPosition snapFHP(final EditPlace editPlace, final double position) {
		final FractionalPosition closestGridPosition = chartData.beats()
				.getPositionFromGridClosestTo(new Position(position));

		final ChordOrNote closestSound = closest(chartData.sounds(editPlace),
				closestGridPosition.toFraction(chartData.beats())).find();
		if (closestSound == null) {
			return closestGridPosition;
		}

		final FractionalPosition closestNotePosition = closestSound.position();

		if (abs(closestGridPosition.position(chartData.beats()) - position)
				- abs(closestNotePosition.position(chartData.beats()) - position) < 10) {
			return closestGridPosition;
		}

		return closestNotePosition;
	}

	private IVirtualConstantPosition snapPosition(final EditPlace editPlace, final PositionType positionType,
			final double position) {
		if (positionType == PositionType.BEAT) {
			return snapBeat(position);
		}
		if (positionType != PositionType.FHP) {
			return snapNotFHP(position);
		}

		return snapFHP(editPlace, position);
	}

	private Pair<IConstantFractionalPosition, SpecialPositionType> checkSpecialPositions(final ChartPanel chartPanel,
			final int x, final int y, final PositionType positionType) {
		final DrawerConstants constants = constants(chartData, chartPanel.editPlace());

		if (positionType == PositionType.EVENT_POINT) {
			if (y > constants.sectionNamesY && y <= constants.phraseNamesY) {
				final ItemWithDrawingPosition<EventPoint> previousSection = guitarDrawerUtils
						.findPreviousSection(chartPanel);
				if (previousSection != null && x < previousSection.x1) {
					return new Pair<>(previousSection.item, SpecialPositionType.SECTION_PREVIOUS);
				}

				final ItemWithDrawingPosition<EventPoint> nextSection = guitarDrawerUtils.findNextSection(chartPanel);
				if (nextSection != null && x >= nextSection.x0) {
					return new Pair<>(nextSection.item, SpecialPositionType.SECTION_NEXT);
				}
			}

			if (y > constants.phraseNamesY && y <= constants.eventNamesY) {
				final ItemWithDrawingPosition<EventPoint> previousPhrase = guitarDrawerUtils
						.findPreviousPhrase(chartPanel);
				if (previousPhrase != null && x < previousPhrase.x1) {
					return new Pair<>(previousPhrase.item, SpecialPositionType.PHRASE_PREVIOUS);
				}

				final ItemWithDrawingPosition<EventPoint> nextPhrase = guitarDrawerUtils.findNextPhrase(chartPanel);
				if (nextPhrase != null && x >= nextPhrase.x0) {
					return new Pair<>(nextPhrase.item, SpecialPositionType.PHRASE_NEXT);
				}
			}
		}

		if (positionType == PositionType.TONE_CHANGE) {
			final ItemWithDrawingPosition<ToneChange> previousToneChange = guitarDrawerUtils
					.findPreviousToneChange(chartPanel);
			if (previousToneChange != null && x < previousToneChange.x1) {
				return new Pair<>(previousToneChange.item, SpecialPositionType.TONE_PREVIOUS);
			}

			final ItemWithDrawingPosition<ToneChange> nextToneChange = guitarDrawerUtils.findNextToneChange(chartPanel);
			if (nextToneChange != null && x >= nextToneChange.x0) {
				return new Pair<>(nextToneChange.item, SpecialPositionType.TONE_NEXT);
			}
		}

		return null;
	}

	private PositionWithIdAndType findCloseBeatOnTempoMap(final EditPlace editPlace) {
		if (editPlace.editMode != EditMode.TEMPO_MAP) {
			return null;
		}

		final Integer closestBeatId = CollectionUtils.closest(chartData.beats(), new Position(chartTimeHandler.time()))
				.findId();
		if (closestBeatId == null) {
			return null;
		}

		final Beat beat = chartData.beats().get(closestBeatId);
		if (Math.abs(beat.position() - chartTimeHandler.time()) < 10) {
			return PositionWithIdAndType.of(chartData.beats(), closestBeatId, beat);
		}

		return null;
	}

	public PositionWithIdAndType getHighlight(final ChartPanel chartPanel, final int x, final int y,
			final boolean mousePress) {
		final PositionType positionType = PositionType.fromY(chartData, chartPanel.editPlace(), y);

		final ImmutableBeatsMap beats = chartData.beats();
		final Pair<IConstantFractionalPosition, SpecialPositionType> specialPosition = checkSpecialPositions(chartPanel,
				x, y, positionType);
		if (specialPosition != null) {
			return PositionWithIdAndType.of(beats, specialPosition.a, specialPosition.b);
		}

		final PositionWithIdAndType existingPosition = selectionManager.findExistingPosition(chartPanel.editPlace(), x,
				y);
		if (existingPosition != null) {
			return existingPosition;
		}

		if (!mousePress) {
			final PositionWithIdAndType closeBeatPosition = findCloseBeatOnTempoMap(chartPanel.editPlace());
			if (closeBeatPosition != null) {
				return closeBeatPosition;
			}
		}

		final double mouseTime = xToPosition(x, chartTimeHandler.time());
		if (positionType == PositionType.BEAT) {
			return PositionWithIdAndType.of(beats, mouseTime, positionType);
		}

		final Comparator<IVirtualConstantPosition> comparator = IVirtualConstantPosition.comparator(beats);
		IVirtualConstantPosition position = snapPosition(chartPanel.editPlace(), positionType, mouseTime);
		position = max(comparator, new FractionalPosition(),
				min(comparator, new Position(chartTimeHandler.maxTime()), position));
		final int positionX = chartTimeHandler.positionToX(position.toPosition(beats).position());

		final PositionWithIdAndType existingPositionCloseToGrid = selectionManager
				.findExistingPosition(chartPanel.editPlace(), positionX, y);
		if (existingPositionCloseToGrid != null) {
			return existingPositionCloseToGrid;
		}

		return PositionWithIdAndType.of(beats, position, positionType);
	}

	public PositionWithIdAndType getHighlight(final ChartPanel chartPanel) {
		return getHighlight(chartPanel, chartPanel.mouseHandler.getMouseX(), chartPanel.mouseHandler.getMouseY(),
				false);
	}

	public List<PositionWithStringOrNoteId> getPositionsWithStrings(final ChartPanel chartPanel,
			final double fromPosition, final double toPosition, final int fromY, final int toY) {
		final PositionsWithStringsCalculator calculator;
		if (fromPosition > toPosition) {
			calculator = new PositionsWithStringsCalculator(chartPanel.editPlace(), toPosition, fromPosition, toY,
					fromY);
		} else {
			calculator = new PositionsWithStringsCalculator(chartPanel.editPlace(), fromPosition, toPosition, fromY,
					toY);
		}

		return calculator.getPositionsWithStrings();
	}
}
