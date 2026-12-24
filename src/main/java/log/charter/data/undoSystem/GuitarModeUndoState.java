package log.charter.data.undoSystem;

import log.charter.data.ChartData;
import log.charter.gui.components.tabs.TextTab;
import log.charter.services.data.ChartTimeHandler;
import log.charter.services.editModes.EditMode.EditPlace;

public class GuitarModeUndoState extends UndoState {
	private final GuitarUndoState guitarUndoState;

	private GuitarModeUndoState(final GuitarUndoState guitarUndoState) {
		this.guitarUndoState = guitarUndoState;
	}

	public GuitarModeUndoState(final ChartData chartData, final EditPlace editPlace) {
		this(new GuitarUndoState(chartData, editPlace));
	}

	@Override
	public GuitarModeUndoState undo(final ChartData data, final ChartTimeHandler chartTimeHandler,
			final TextTab textTab, final EditPlace editPlace) {
		final GuitarModeUndoState redo = new GuitarModeUndoState(
				guitarUndoState.undo(data, chartTimeHandler, textTab, editPlace));
		return redo;
	}
}
