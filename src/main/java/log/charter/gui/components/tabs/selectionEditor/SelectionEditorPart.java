package log.charter.gui.components.tabs.selectionEditor;

import java.util.List;

import log.charter.data.ChartData;
import log.charter.data.song.position.virtual.IVirtualPosition;
import log.charter.data.types.PositionType;
import log.charter.data.undoSystem.UndoSystem;
import log.charter.services.data.selection.SelectionManager;

public abstract class SelectionEditorPart<T extends IVirtualPosition> {
	private ChartData chartData;
	private SelectionManager selectionManager;
	private UndoSystem undoSystem;

	private final PositionType type;
	private boolean undoAdded = false;

	protected SelectionEditorPart(final PositionType type) {
		this.type = type;
	}

	protected void addUndo() {
		if (undoAdded) {
			return;
		}

		undoSystem.addUndo(chartData.defaultEditPlace());
		undoAdded = true;
	}

	protected List<T> getItems() {
		return selectionManager.getSelectedElements(chartData.defaultEditPlace(), type);
	}

	public abstract void addTo(final CurrentSelectionEditor currentSelectionEditor);

	public abstract void show(boolean visibility);

	public void selectionChanged() {
		undoAdded = false;
	}

	public abstract void recalculateSizes();
}
