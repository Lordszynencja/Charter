package log.charter.services.data.selection;

import java.util.List;
import java.util.Set;

import log.charter.data.song.position.virtual.IVirtualConstantPosition;
import log.charter.data.types.PositionType;
import log.charter.gui.ChartPanel;
import log.charter.services.editModes.EditMode.EditPlace;

public interface ISelectionAccessor<T extends IVirtualConstantPosition> {

	public PositionType type();

	public List<Selection<T>> getSelected(EditPlace editPlace);

	public List<Selection<T>> getSelectedWithTemporary(ChartPanel chartPanel);

	public List<Integer> getSelectedIds(final PositionType forType);

	public Set<Integer> getSelectedIdsSet(final PositionType forType);

	public List<T> getSelectedElements(EditPlace editPlace);

	public List<T> getSelectedElementsWithTemporary(ChartPanel chartPanel);

	public boolean isSelected(EditPlace editPlace);
}
