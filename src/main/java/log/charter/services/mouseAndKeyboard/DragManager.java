package log.charter.services.mouseAndKeyboard;

import static log.charter.util.CollectionUtils.contains;

import log.charter.data.types.PositionType;
import log.charter.data.types.PositionWithIdAndType;
import log.charter.gui.ChartPanel;
import log.charter.services.data.selection.ISelectionAccessor;
import log.charter.services.data.selection.SelectionManager;
import log.charter.services.mouseAndKeyboard.ChartPanelMouseButtonPressReleaseHandler.MouseButton;
import log.charter.services.mouseAndKeyboard.ChartPanelMouseButtonPressReleaseHandler.MouseButtonPressData;

public class DragManager {
	private SelectionManager selectionManager;

	public void init(final SelectionManager selectionManager) {
		this.selectionManager = selectionManager;
	}

	public PositionWithIdAndType getDragStart(final ChartPanel chartPanel) {
		final MouseButtonPressData pressData = chartPanel.mouseHandler.mouseButtonPressReleaseHandler
				.getPressPosition(MouseButton.LEFT_BUTTON);
		if (pressData == null || pressData.highlight.id == null || pressData.highlight.type == PositionType.NONE) {
			return null;
		}

		final ISelectionAccessor<?> selectionAccessor = selectionManager.accessor(chartPanel.editPlace(),
				pressData.highlight.type);
		if (selectionAccessor == null || !selectionAccessor.isSelected(chartPanel.editPlace())//
				|| contains(selectionAccessor.getSelectedWithTemporary(chartPanel),
						s -> s.id == pressData.highlight.id)) {
			return pressData.highlight;
		}

		return null;
	}
}
