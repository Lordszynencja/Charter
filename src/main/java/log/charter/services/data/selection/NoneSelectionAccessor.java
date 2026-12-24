package log.charter.services.data.selection;

import static java.util.Collections.emptyList;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import log.charter.data.song.position.virtual.IVirtualConstantPosition;
import log.charter.data.types.PositionType;
import log.charter.gui.ChartPanel;
import log.charter.services.editModes.EditMode.EditPlace;

class NoneSelectionAccessor<T extends IVirtualConstantPosition> implements ISelectionAccessor<T> {
	@Override
	public PositionType type() {
		return PositionType.NONE;
	}

	@Override
	public List<Selection<T>> getSelected(final EditPlace editPlace) {
		return emptyList();
	}

	@Override
	public List<Selection<T>> getSelectedWithTemporary(final ChartPanel chartPanel) {
		return emptyList();
	}

	@Override
	public List<Integer> getSelectedIds(final PositionType forType) {
		return emptyList();
	}

	@Override
	public Set<Integer> getSelectedIdsSet(final PositionType forType) {
		return new HashSet<>();
	}

	@Override
	public List<T> getSelectedElements(final EditPlace editPlace) {
		return emptyList();
	}

	@Override
	public List<T> getSelectedElementsWithTemporary(final ChartPanel chartPanel) {
		return emptyList();
	}

	@Override
	public boolean isSelected(final EditPlace editPlace) {
		return false;
	}
}
