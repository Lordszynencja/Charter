package log.charter.services.data.selection;

import static java.util.Arrays.asList;
import static java.util.Collections.emptyList;
import static log.charter.data.config.Config.selectNotesByTails;
import static log.charter.util.CollectionUtils.closest;
import static log.charter.util.ScalingUtils.xToPosition;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import log.charter.data.ChartData;
import log.charter.data.song.BeatsMap.ImmutableBeatsMap;
import log.charter.data.song.position.fractional.IConstantFractionalPosition;
import log.charter.data.song.position.fractional.IConstantFractionalPositionWithEnd;
import log.charter.data.song.position.time.ConstantPosition;
import log.charter.data.song.position.time.IConstantPosition;
import log.charter.data.song.position.virtual.IVirtualConstantPosition;
import log.charter.data.song.vocals.Vocal;
import log.charter.data.types.PositionType;
import log.charter.data.types.PositionWithIdAndType;
import log.charter.gui.ChartPanel;
import log.charter.gui.components.tabs.selectionEditor.CurrentSelectionEditor;
import log.charter.services.CharterContext;
import log.charter.services.CharterContext.Initiable;
import log.charter.services.data.ChartTimeHandler;
import log.charter.services.editModes.EditMode;
import log.charter.services.editModes.EditMode.EditPlace;
import log.charter.services.mouseAndKeyboard.ChartPanelMouseButtonPressReleaseHandler.MouseButtonPressReleaseData;
import log.charter.services.mouseAndKeyboard.ChartPanelMouseHandler;
import log.charter.util.CollectionUtils;

public class SelectionManager implements Initiable {
	private static Map<EditMode, List<PositionType>> typeCycles = new HashMap<>();

	static {
		typeCycles.put(EditMode.GUITAR, asList(PositionType.EVENT_POINT, PositionType.TONE_CHANGE, PositionType.FHP,
				PositionType.GUITAR_NOTE, PositionType.HAND_SHAPE));
	}

	private CharterContext charterContext;
	private ChartData chartData;
	private ChartTimeHandler chartTimeHandler;
	private CurrentSelectionEditor currentSelectionEditor;
	private ChartPanelMouseHandler mouseHandler;

	private EditPlace selectPlace = new EditPlace();
	private final Map<PositionType, SelectionList<?, ?, ?>> selectionLists = new HashMap<>();
	private PositionType emptySelect = PositionType.NONE;

	@Override
	public void init() {
		for (final PositionType type : PositionType.values()) {
			final SelectionList<?, ?, ?> typeSelectionManager = new SelectionList<>(type);
			charterContext.initObject(typeSelectionManager);
			selectionLists.put(type, typeSelectionManager);
		}
	}

	private void clearSelectionsExcept(final PositionType typeNotToClear) {
		selectionLists.forEach((type, manager) -> {
			if (type != typeNotToClear) {
				manager.clear();
			}
		});
		emptySelect = PositionType.NONE;
	}

	private class PositionWithLink implements IConstantPosition {
		private final double position;
		public final PositionWithIdAndType link;

		public PositionWithLink(final double position, final PositionWithIdAndType link) {
			this.position = position;
			this.link = link;
		}

		@Override
		public double position() {
			return position;
		}
	}

	private List<PositionWithLink> generateLinks(final List<PositionWithIdAndType> positions) {
		final List<PositionWithLink> newPositions = new ArrayList<>(positions.size());

		final ImmutableBeatsMap beats = chartData.beats();
		for (final PositionWithIdAndType position : positions) {
			newPositions.add(new PositionWithLink(position.toPosition(beats).position(), position));
		}

		return newPositions;
	}

	private List<PositionWithLink> generateLinksWithLength(final List<PositionWithIdAndType> positions) {
		final List<PositionWithLink> newPositions = new ArrayList<>(positions.size() * 2);

		final ImmutableBeatsMap beats = chartData.beats();
		for (final PositionWithIdAndType position : positions) {
			newPositions.add(new PositionWithLink(position.toPosition(beats).position(), position));
			newPositions.add(new PositionWithLink(position.endPosition().toPosition(beats).position(), position));
		}

		return newPositions;
	}

	private PositionWithIdAndType findExisting(final int x, final List<PositionWithLink> positionsWithLinks) {
		final double position = xToPosition(x, chartTimeHandler.time());
		final PositionWithLink closestLink = closest(positionsWithLinks, new ConstantPosition(position)).find();
		if (closestLink == null) {
			return null;
		}

		final PositionWithIdAndType closest = closestLink.link;
		final int closestX = chartTimeHandler.positionToX(closest.asConstantPosition().position());
		if (x - closestX < -20 || x - closestX > 20) {
			return null;
		}

		return closest;
	}

	private PositionWithIdAndType findWithLengthExisting(final int x, final List<PositionWithLink> positionsWithLinks) {
		final double position = xToPosition(x, chartTimeHandler.time());
		final PositionWithLink closestLink = closest(positionsWithLinks, new ConstantPosition(position)).find();
		if (closestLink == null) {
			return null;
		}

		final PositionWithIdAndType closest = closestLink.link;
		final int closestX = chartTimeHandler.positionToX(closest.asConstantPosition().position());
		final int closestEndX = chartTimeHandler.positionToX(closest.endPosition().asConstantPosition().position());
		if (x - closestX < -20 || x - closestEndX > 20) {
			return null;
		}

		return closest;
	}

	public PositionWithIdAndType findExistingPosition(final EditPlace editPlace, final int x, final int y) {
		final PositionType positionType = PositionType.fromY(chartData, editPlace, y);
		final List<PositionWithIdAndType> positions = positionType.getPositionsWithIdsAndTypes(chartData, editPlace);

		if (positionType == PositionType.VOCAL//
				|| positionType == PositionType.HAND_SHAPE//
				|| (positionType == PositionType.GUITAR_NOTE && selectNotesByTails)) {
			return findWithLengthExisting(x, generateLinksWithLength(positions));
		}

		return findExisting(x, generateLinks(positions));
	}

	public void click(final EditPlace editPlace, final MouseButtonPressReleaseData clickData, final boolean ctrl,
			final boolean shift) {
		if (chartData.isEmpty) {
			return;
		}

		if (!clickData.pressHighlight.existingPosition) {
			if (!ctrl) {
				clearSelectionsExcept(PositionType.NONE);
			}

			currentSelectionEditor.selectionChanged(true);
			return;
		}

		clearSelectionsExcept(clickData.pressHighlight.type);

		final SelectionList<?, ?, ?> selectionList = selectionLists.get(clickData.pressHighlight.type);
		if (selectionList == null) {
			currentSelectionEditor.selectionChanged(true);
			return;
		}

		selectPlace = editPlace;
		selectionList.addSelectablesWithModifiers(clickData.pressHighlight.id, ctrl, shift);
		currentSelectionEditor.selectionChanged(true);
	}

	public void clear() {
		clearSelectionsExcept(PositionType.NONE);
		emptySelect = PositionType.NONE;
		currentSelectionEditor.selectionChanged(true);
	}

	@SuppressWarnings("unchecked")
	public <T extends IVirtualConstantPosition> ISelectionAccessor<T> accessor(final EditPlace editPlace,
			final PositionType type) {
		if (!editPlace.equals(selectPlace)) {
			return new NoneSelectionAccessor<>();
		}

		final SelectionList<?, ?, ?> selectionList = selectionLists.get(type);
		if (selectionList == null) {
			return new NoneSelectionAccessor<>();
		}

		return (ISelectionAccessor<T>) selectionList.getAccessor();
	}

	public List<Integer> getSelectedIds(final EditPlace editPlace, final PositionType type) {
		if (!editPlace.equals(selectPlace)) {
			return emptyList();
		}

		return accessor(editPlace, type).getSelectedIds(type);
	}

	public <T extends IVirtualConstantPosition> List<Selection<T>> getSelected(final EditPlace editPlace,
			final PositionType type) {
		if (!editPlace.equals(selectPlace)) {
			return emptyList();
		}

		return this.<T>accessor(editPlace, type).getSelected(editPlace);
	}

	public <T extends IVirtualConstantPosition> List<Selection<T>> getSelectedWithTemporary(final ChartPanel chartPanel,
			final PositionType type) {
		if (!chartPanel.editPlace().equals(selectPlace)) {
			return emptyList();
		}

		return this.<T>accessor(chartPanel.editPlace(), type).getSelectedWithTemporary(chartPanel);
	}

	public <T extends IVirtualConstantPosition> List<T> getSelectedElements(final EditPlace editPlace,
			final PositionType type) {
		return this.<T>accessor(editPlace, type).getSelectedElements(editPlace);
	}

	public <T extends IVirtualConstantPosition> List<T> getSelectedElementsWithTemporary(final ChartPanel chartPanel,
			final PositionType type) {
		return this.<T>accessor(chartPanel.editPlace(), type).getSelectedElementsWithTemporary(chartPanel);
	}

	public List<Selection<Vocal>> getSelectedVocals(final EditPlace editPlace) {
		return getSelected(editPlace, PositionType.VOCAL);
	}

	public List<Selection<Vocal>> getSelectedVocalsWithTemporary(final ChartPanel chartPanel) {
		return getSelectedWithTemporary(chartPanel, PositionType.VOCAL);
	}

	public PositionType selectedType(final EditPlace editPlace) {
		if (!selectPlace.equals(editPlace)) {
			return PositionType.NONE;
		}

		for (final SelectionList<?, ?, ?> selectionList : selectionLists.values()) {
			if (selectionList.getAccessor().isSelected(editPlace)) {
				return selectionList.type;
			}
		}

		return PositionType.NONE;
	}

	public PositionType selectedEmpty(final EditPlace editPlace) {
		return selectedType(editPlace) == PositionType.NONE ? emptySelect : PositionType.NONE;
	}

	@SuppressWarnings("unchecked")
	public <T extends IVirtualConstantPosition> ISelectionAccessor<T> selectedAccessor(final EditPlace editPlace) {
		if (!selectPlace.equals(editPlace)) {
			return new NoneSelectionAccessor<T>();
		}

		for (final SelectionList<?, ?, ?> selectionList : selectionLists.values()) {
			final ISelectionAccessor<T> accessor = (ISelectionAccessor<T>) selectionList.getAccessor();
			if (accessor.isSelected(editPlace)) {
				return accessor;
			}
		}

		return new NoneSelectionAccessor<T>();
	}

	public void selectAll(final EditPlace editPlace) {
		PositionType positionTypeToSelect = selectedTypeWithEmpty(editPlace);
		if (positionTypeToSelect == PositionType.NONE) {
			positionTypeToSelect = switch (editPlace.editMode) {
				case VOCALS -> PositionType.VOCAL;
				case SHOWLIGHTS -> PositionType.SHOWLIGHT;
				case GUITAR -> {
					PositionType positionType = selectedType(editPlace);
					if (positionType != PositionType.NONE) {
						yield positionType;
					}

					positionType = mouseHandler.getMouseHoverPositionType();
					yield positionType == PositionType.NONE ? PositionType.GUITAR_NOTE : positionType;
				}
				default -> PositionType.NONE;
			};
		}

		clear();
		selectPlace = editPlace;
		selectionLists.get(positionTypeToSelect).addAll(editPlace);
		currentSelectionEditor.selectionChanged(true);
	}

	public void addSelection(final EditPlace editPlace, final PositionType type, final int id) {
		if (!editPlace.equals(selectPlace)) {
			clear();
			selectPlace = editPlace;
		}

		selectionLists.get(type).add(id);
		currentSelectionEditor.selectionChanged(true);
	}

	public void addSelectionwithModifiers(final PositionType type, final int id, final boolean ctrl,
			final boolean shift) {
		selectionLists.get(type).addSelectablesWithModifiers(id, ctrl, shift);
		currentSelectionEditor.selectionChanged(true);
	}

	public void addSoundSelection(final EditPlace editPlace, final int id) {
		addSelection(editPlace, PositionType.GUITAR_NOTE, id);
	}

	public void addSoundSelection(final List<Integer> ids) {
		selectionLists.get(PositionType.GUITAR_NOTE).add(ids);
		currentSelectionEditor.selectionChanged(true);
	}

	public void setSelection(final EditPlace editPlace, final PositionType type, final int id) {
		clearSelectionsExcept(PositionType.NONE);
		addSelection(editPlace, type, id);
	}

	@SuppressWarnings("unchecked")
	public <C extends IVirtualConstantPosition> void addSelectionForPositions(final EditPlace editPlace,
			final PositionType type, final Collection<C> positions) {
		selectPlace = editPlace;
		((SelectionList<C, ?, ?>) selectionLists.get(type)).addPositions(editPlace, positions);
		currentSelectionEditor.selectionChanged(type == PositionType.GUITAR_NOTE);
	}

	private PositionType selectedTypeWithEmpty(final EditPlace editPlace) {
		final PositionType currentlySelected = selectedType(editPlace);
		return currentlySelected == PositionType.NONE ? emptySelect : currentlySelected;
	}

	private void setEmptyType(final EditPlace editPlace, final PositionType type) {
		clear();

		final List<? extends IConstantFractionalPosition> positions = type.getPositions(chartData, editPlace);
		final Integer id = CollectionUtils.lastBeforeEqual(positions, chartTimeHandler.timeFractional()).findId();
		if (id == null) {
			selectPlace = editPlace;
			emptySelect = type;
			return;
		}

		final IConstantFractionalPosition position = positions.get(id);
		if (position.equals(chartTimeHandler.timeFractional())) {
			setSelection(editPlace, type, id);
			return;
		}
		if (IConstantFractionalPositionWithEnd.class.isAssignableFrom(position.getClass())
				&& ((IConstantFractionalPositionWithEnd) position).endPosition()
						.compareTo(chartTimeHandler.timeFractional()) >= 0) {
			setSelection(editPlace, type, id);
			return;
		}

		selectPlace = editPlace;
		emptySelect = type;
	}

	public void previousItemType(final EditPlace editPlace) {
		final List<PositionType> cycle = typeCycles.get(editPlace.editMode);
		if (cycle == null) {
			return;
		}

		final PositionType currentlySelected = selectedTypeWithEmpty(editPlace);
		int previousItemId = cycle.indexOf(currentlySelected) - 1;
		if (previousItemId < 0) {
			previousItemId = cycle.size() - 1;
		}
		setEmptyType(editPlace, cycle.get(previousItemId));
	}

	public void nextItemType(final EditPlace editPlace) {
		final List<PositionType> cycle = typeCycles.get(editPlace.editMode);
		if (cycle == null) {
			return;
		}

		final PositionType currentlySelected = selectedTypeWithEmpty(editPlace);
		final int nextItemId = (cycle.indexOf(currentlySelected) + 1) % cycle.size();
		setEmptyType(editPlace, cycle.get(nextItemId));
	}
}
