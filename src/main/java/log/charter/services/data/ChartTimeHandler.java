package log.charter.services.data;

import static java.lang.Math.max;
import static java.lang.Math.min;
import static log.charter.data.song.position.virtual.IVirtualConstantPosition.comparator;
import static log.charter.util.CollectionUtils.firstAfter;
import static log.charter.util.CollectionUtils.lastBefore;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.jcodec.common.logging.Logger;

import log.charter.data.ChartData;
import log.charter.data.song.Arrangement;
import log.charter.data.song.BeatsMap.ImmutableBeatsMap;
import log.charter.data.song.Level;
import log.charter.data.song.position.FractionalPosition;
import log.charter.data.song.position.fractional.IConstantFractionalPosition;
import log.charter.data.song.position.time.ConstantPosition;
import log.charter.data.song.position.time.IConstantPosition;
import log.charter.data.song.position.time.Position;
import log.charter.data.song.position.virtual.IVirtualConstantPosition;
import log.charter.data.types.PositionType;
import log.charter.services.Action;
import log.charter.services.data.selection.SelectionManager;
import log.charter.services.editModes.EditMode;
import log.charter.services.editModes.EditMode.EditPlace;
import log.charter.services.editModes.ModeManager;
import log.charter.services.mouseAndKeyboard.KeyboardHandler;
import log.charter.util.CollectionUtils;
import log.charter.util.ScalingUtils;
import log.charter.util.collections.Pair;

public class ChartTimeHandler {
	private static class MaxPositionAccumulator {
		public double maxTime = 1;

		public void add(final double time) {
			maxTime = max(maxTime, time);
		}

		public void add(final List<? extends IConstantPosition> positions) {
			if (!positions.isEmpty()) {
				maxTime = max(maxTime, positions.get(positions.size() - 1).position());
			}
		}

		public void addFractional(final ImmutableBeatsMap beats,
				final List<? extends IConstantFractionalPosition> positions) {
			if (!positions.isEmpty()) {
				try {
					maxTime = max(maxTime, positions.get(positions.size() - 1).position().getPosition(beats));
				} catch (final Exception e) {
					Logger.error("Couldn't add fractional position to max position accumulator", e);
				}
			}
		}
	}

	private ChartData chartData;
	private KeyboardHandler keyboardHandler;
	private ModeManager modeManager;
	private ProjectAudioHandler projectAudioHandler;
	private SelectionManager selectionManager;
	private VocalsHandler vocalsHandler;

	private double time = 0;
	private FractionalPosition fractionalTime = new FractionalPosition();
	private double nextTime = 0;
	private FractionalPosition nextFractionalTime = new FractionalPosition();

	public double nextTime() {
		return nextTime;
	}

	public void nextTime(final double t) {
		nextTime = max(0, min(maxTime(), t));
		nextFractionalTime = FractionalPosition.fromTime(chartData.beats(), (int) nextTime);
	}

	public void nextTime(final IConstantPosition t) {
		nextTime(t.position());
	}

	public FractionalPosition nextFractionalTime() {
		return nextFractionalTime;
	}

	public void nextFractionalTime(final IConstantFractionalPosition t) {
		nextFractionalTime = t.position();
		nextTime = nextFractionalTime.getPosition(chartData.beats());
	}

	public void nextTime(final IVirtualConstantPosition p) {
		if (p.isFraction()) {
			nextFractionalTime(p.asConstantFraction());
		} else {
			nextTime(p.asConstantPosition());
		}
	}

	public double time() {
		return time;
	}

	public FractionalPosition timeFractional() {
		return fractionalTime;
	}

	public double maxNonBeatTime() {
		final MaxPositionAccumulator accumulator = new MaxPositionAccumulator();

		if (modeManager.getMode() != EditMode.EMPTY) {
			final ImmutableBeatsMap beats = chartData.beats();
			accumulator.add(audioTime());

			for (final Arrangement arrangement : chartData.songChart.arrangements) {
				accumulator.addFractional(beats, arrangement.eventPoints);
				accumulator.addFractional(beats, arrangement.toneChanges);

				for (final Level level : arrangement.levels) {
					accumulator.addFractional(beats, level.fhps);
					accumulator.addFractional(beats, level.sounds);
					accumulator.addFractional(beats, level.handShapes);
				}
			}
		}

		return accumulator.maxTime;
	}

	public double maxTime() {
		final MaxPositionAccumulator accumulator = new MaxPositionAccumulator();

		if (modeManager.getMode() != EditMode.EMPTY) {
			final ImmutableBeatsMap beats = chartData.beats();
			accumulator.add(audioTime());
			accumulator.add(beats);

			for (final Arrangement arrangement : chartData.songChart.arrangements) {
				accumulator.addFractional(beats, arrangement.eventPoints);
				accumulator.addFractional(beats, arrangement.toneChanges);

				for (final Level level : arrangement.levels) {
					accumulator.addFractional(beats, level.fhps);
					accumulator.addFractional(beats, level.sounds);
					accumulator.addFractional(beats, level.handShapes);
				}
			}
		}

		return accumulator.maxTime;
	}

	public FractionalPosition maxTimeFractional() {
		return FractionalPosition.fromTime(chartData.beats(), maxTime());
	}

	public double audioTime() {
		return projectAudioHandler.audioLengthMs();
	}

	public int positionToX(final double position) {
		return ScalingUtils.positionToX(position, time());
	}

	public double xToPosition(final int x) {
		return ScalingUtils.xToPosition(x, time());
	}

	private Pair<PositionType, List<? extends IVirtualConstantPosition>> getCurrentItemsWithType(
			final EditPlace editPlace) {
		PositionType selectedType = selectionManager.selectedType(editPlace);
		if (selectedType == PositionType.NONE) {
			selectedType = selectionManager.selectedEmpty(editPlace);
		}
		if (selectedType != PositionType.NONE) {
			return new Pair<>(selectedType, selectedType.getPositions(chartData, editPlace));
		}

		return switch (editPlace.editMode) {
			case GUITAR -> new Pair<>(PositionType.GUITAR_NOTE, chartData.sounds(editPlace));
			case TEMPO_MAP -> new Pair<>(PositionType.BEAT, chartData.songChart.beatsMap.beats);
			case SHOWLIGHTS -> new Pair<>(PositionType.SHOWLIGHT, chartData.showlights());
			case VOCALS -> new Pair<>(PositionType.VOCAL, chartData.vocals(editPlace).vocals);
			default -> new Pair<>(PositionType.NONE, new ArrayList<>());
		};
	}

	private List<? extends IVirtualConstantPosition> getCurrentItems(final EditPlace editPlace) {
		return getCurrentItemsWithType(editPlace).b;
	}

	public void moveToBeginning() {
		nextTime(0);
	}

	public void moveToPreviousGrid() {
		nextTime(chartData.beats().addGrid(new Position(time()), -1));
	}

	private IConstantPosition getPrevious(final List<? extends IConstantPosition> positions) {
		final IConstantPosition timePosition = new ConstantPosition(time());
		final IConstantPosition position = lastBefore(positions, timePosition).find();
		if (position == null) {
			return timePosition;
		}

		return position;
	}

	private IConstantFractionalPosition getPreviousFractional(
			final List<? extends IConstantFractionalPosition> positions) {
		final IConstantFractionalPosition timePosition = FractionalPosition.fromTime(chartData.beats(), time());
		final IConstantFractionalPosition position = lastBefore(positions, timePosition).find();
		if (position == null) {
			return timePosition;
		}

		return position;
	}

	public void moveToPreviousBeat() {
		final IConstantFractionalPosition timePosition = timeFractional();
		int beatId = timePosition.position().beatId;
		if (timePosition.position().fraction.numerator == 0) {
			beatId--;
		}
		nextTime(new FractionalPosition(beatId));
	}

	@SuppressWarnings("unchecked")
	public void moveToPreviousItem(final EditPlace editPlace) {
		final List<? extends IVirtualConstantPosition> currentItems = getCurrentItems(editPlace);
		if (currentItems.isEmpty()) {
			return;
		}

		if (currentItems.get(0).isFraction()) {
			nextFractionalTime(getPreviousFractional((List<? extends IConstantFractionalPosition>) currentItems));
		} else {
			nextTime(getPrevious((List<? extends IConstantPosition>) currentItems));
		}
	}

	public void moveToPreviousItemWithSelect(final EditPlace editPlace, final boolean ctrl, final boolean shift) {
		final Pair<PositionType, List<? extends IVirtualConstantPosition>> currentItems = getCurrentItemsWithType(
				editPlace);
		if (currentItems.b.isEmpty()) {
			return;
		}

		final Integer lastIdBefore = lastBefore(currentItems.b, new ConstantPosition(time()),
				comparator(chartData.beats())).findId();
		if (lastIdBefore == null) {
			return;
		}

		final IVirtualConstantPosition position = currentItems.b.get(lastIdBefore);
		if (position.isFraction()) {
			nextFractionalTime(position.asConstantFraction());
		} else {
			nextTime(position.asConstantPosition());
		}

		selectionManager.addSelectionwithModifiers(currentItems.a, lastIdBefore, ctrl, shift);
	}

	public void moveToFirstItem(final EditPlace editPlace) {
		final List<? extends IVirtualConstantPosition> items = getCurrentItems(editPlace);
		if (items.isEmpty()) {
			return;
		}

		nextTime(items.get(0));
	}

	private double getNext(final List<? extends IConstantPosition> positions) {
		final IConstantPosition position = firstAfter(positions, new Position(time())).find();
		if (position == null) {
			return time();
		}

		return position.position();
	}

	private IConstantFractionalPosition getNextFractional(final List<? extends IConstantFractionalPosition> positions) {
		final IConstantFractionalPosition timePosition = FractionalPosition.fromTime(chartData.beats(), time());
		final IConstantFractionalPosition position = firstAfter(positions, timePosition).find();
		if (position == null) {
			return timePosition;
		}

		return position;
	}

	public void moveToEnd() {
		nextTime(maxTime());
	}

	public void moveToNextBeat() {
		if (time() < chartData.beats().get(0).position()) {
			nextTime(new FractionalPosition(0));
		} else {
			nextTime(new FractionalPosition(timeFractional().position().beatId + 1));
		}
	}

	public void moveToNextGrid() {
		nextTime(chartData.beats().addGrid(new Position(time()), 1));
	}

	@SuppressWarnings("unchecked")
	public void moveToNextItem(final EditPlace editPlace) {
		final List<? extends IVirtualConstantPosition> currentItems = getCurrentItems(editPlace);
		if (currentItems.isEmpty()) {
			return;
		}

		if (currentItems.get(0).isFraction()) {
			nextFractionalTime(getNextFractional((List<? extends IConstantFractionalPosition>) currentItems));
		} else {
			nextTime(getNext((List<? extends IConstantPosition>) currentItems));
		}
	}

	public void moveToNextItemWithSelect(final EditPlace editPlace, final boolean ctrl, final boolean shift) {
		final Pair<PositionType, List<? extends IVirtualConstantPosition>> currentItems = getCurrentItemsWithType(
				editPlace);
		if (currentItems.b.isEmpty()) {
			return;
		}

		final Integer nextIdAfter = firstAfter(currentItems.b, new ConstantPosition(time()),
				comparator(chartData.beats())).findId();
		if (nextIdAfter == null) {
			return;
		}

		final IVirtualConstantPosition position = currentItems.b.get(nextIdAfter);
		if (position.isFraction()) {
			nextFractionalTime(position.asConstantFraction());
		} else {
			nextTime(position.asConstantPosition());
		}

		selectionManager.addSelectionwithModifiers(currentItems.a, nextIdAfter, ctrl, shift);
	}

	public void moveToLastItem(final EditPlace editPlace) {
		final List<? extends IVirtualConstantPosition> items = getCurrentItems(editPlace);
		if (items.isEmpty()) {
			return;
		}

		nextTime(items.get(items.size() - 1));
	}

	private static final Map<Action, Double> moveSpeeds = CollectionUtils.toMap(//
			new Pair<>(Action.FAST_FORWARD, 32.0), //
			new Pair<>(Action.FAST_BACKWARD, -32.0), //
			new Pair<>(Action.MOVE_FORWARD, 4.0), //
			new Pair<>(Action.MOVE_BACKWARD, -4.0), //
			new Pair<>(Action.SLOW_FORWARD, 0.25), //
			new Pair<>(Action.SLOW_BACKWARD, -0.25));

	private void moveFromArrows(final double frameTime) {
		final Optional<Action> heldAction = keyboardHandler.heldAction();
		if (heldAction.filter(moveSpeeds::containsKey).isEmpty()) {
			return;
		}

		final double speed = moveSpeeds.get(heldAction.get()) * frameTime * 1000;
		nextTime(time() + speed);
	}

	public void frame(final double frameTime) {
		moveFromArrows(frameTime);

		time = nextTime;
		fractionalTime = nextFractionalTime;
		nextTime = time;
		nextFractionalTime = fractionalTime;

		if (keyboardHandler.heldAction().filter(a -> a == Action.PLACE_LYRIC_FROM_TEXT).isPresent()) {
			vocalsHandler.updateEndForLastPlacedVocal();
		}
	}
}
