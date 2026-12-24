package log.charter.data.undoSystem;

import static log.charter.data.undoSystem.UndoSystem.nextId;

import log.charter.data.ChartData;
import log.charter.gui.components.tabs.TextTab;
import log.charter.services.data.ChartTimeHandler;
import log.charter.services.editModes.EditMode.EditPlace;

public abstract class UndoState {
	public abstract UndoState undo(final ChartData data, ChartTimeHandler chartTimeHandler, final TextTab textTab,
			EditPlace editPlace);

	public final int id = nextId++;
}
