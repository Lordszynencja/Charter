package log.charter.services.data.selection;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import log.charter.data.song.position.virtual.IVirtualConstantPosition;
import log.charter.data.types.PositionType;
import log.charter.gui.ChartPanel;
import log.charter.services.editModes.EditMode.EditPlace;

class SelectionAccessor<C extends IVirtualConstantPosition, P extends C, T extends P> implements ISelectionAccessor<T> {
	private final SelectionList<C, P, T> selectionList;

	SelectionAccessor(final SelectionList<C, P, T> selectionList) {
		this.selectionList = selectionList;
	}

	@Override
	public PositionType type() {
		return selectionList.type;
	}

	@Override
	public List<Selection<T>> getSelected(final EditPlace editPlace) {
		return selectionList.getSelected(editPlace);
	}

	@Override
	public List<Selection<T>> getSelectedWithTemporary(final ChartPanel chartPanel) {
		return selectionList.getSelectedWithTemporary(chartPanel);
	}

	@Override
	public List<Integer> getSelectedIds(final PositionType forType) {
		if (selectionList.type != forType) {
			return new ArrayList<>();
		}

		return new ArrayList<>(selectionList.getSelectedIds());
	}

	@Override
	public Set<Integer> getSelectedIdsSet(final PositionType forType) {
		if (selectionList.type != forType) {
			return new HashSet<>();
		}

		return new HashSet<>(selectionList.getSelectedIds());
	}

	@Override
	public List<T> getSelectedElements(final EditPlace editPlace) {
		return selectionList.getSelectedElements(editPlace);
	}

	@Override
	public List<T> getSelectedElementsWithTemporary(final ChartPanel chartPanel) {
		return selectionList.getSelectedElementsWithTemporary(chartPanel);
	}

	@Override
	public boolean isSelected(final EditPlace editPlace) {
		return !selectionList.getSelected(editPlace).isEmpty();
	}

}