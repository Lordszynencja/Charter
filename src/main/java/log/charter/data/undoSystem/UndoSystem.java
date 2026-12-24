package log.charter.data.undoSystem;

import java.util.LinkedList;

import log.charter.data.ChartData;
import log.charter.gui.components.tabs.TextTab;
import log.charter.gui.components.utils.TitleUpdater;
import log.charter.services.data.ChartTimeHandler;
import log.charter.services.data.selection.SelectionManager;
import log.charter.services.editModes.EditMode.EditPlace;

public class UndoSystem {
	public static int nextId = 1;

	private ChartData chartData;
	private ChartTimeHandler chartTimeHandler;
	private SelectionManager selectionManager;
	private TitleUpdater titleUpdater;
	private TextTab textTab;

	private final LinkedList<UndoState> undo = new LinkedList<>();
	private final LinkedList<UndoState> redo = new LinkedList<>();
	private int savePosition = 0;

	private UndoState createUndoState(final EditPlace editPlace) {
		return new BaseUndoState(chartData, chartTimeHandler, editPlace, textTab.getText());
	}

	public void addUndo(final UndoState undoState) {
		savePosition++;

		undo.add(undoState);
		while (undo.size() > 100) {
			undo.removeFirst();
		}

		redo.clear();
		titleUpdater.updateTitle();
	}

	public void addUndo(final EditPlace editPlace) {
		addUndo(createUndoState(editPlace));
	}

	public void undo(final EditPlace editPlace) {
		if (chartData.isEmpty) {
			return;
		}
		if (undo.isEmpty()) {
			return;
		}

		selectionManager.clear();
		savePosition--;
		final UndoState lastUndo = undo.removeLast();
		redo.add(lastUndo.undo(chartData, chartTimeHandler, textTab, editPlace));
		titleUpdater.updateTitle();
	}

	public void redo(final EditPlace editPlace) {
		if (chartData.isEmpty) {
			return;
		}
		if (redo.isEmpty()) {
			return;
		}

		selectionManager.clear();
		savePosition++;
		undo.add(redo.removeLast().undo(chartData, chartTimeHandler, textTab, editPlace));
		titleUpdater.updateTitle();
	}

	public void clear() {
		undo.clear();
		redo.clear();
		savePosition = 0;
		titleUpdater.updateTitle();
	}

	public void onSave() {
		savePosition = 0;
		titleUpdater.updateTitle();
	}

	public boolean isSaved() {
		return savePosition == 0;
	}

	public int getLastUndoId() {
		return undo.isEmpty() ? -1 : undo.getLast().id;
	}

	public void removeRedo() {
		redo.clear();
	}
}
