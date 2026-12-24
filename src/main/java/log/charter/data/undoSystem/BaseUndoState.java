package log.charter.data.undoSystem;

import log.charter.data.ChartData;
import log.charter.data.song.position.FractionalPosition;
import log.charter.gui.components.tabs.TextTab;
import log.charter.services.data.ChartTimeHandler;
import log.charter.services.editModes.EditMode.EditPlace;

public class BaseUndoState extends UndoState {
	private final UndoState internalUndoState;
	private final FractionalPosition markerPosition;

	public BaseUndoState(final ChartData chartData, final ChartTimeHandler chartTimeHandler, final EditPlace editPlace,
			final String text) {
		switch (editPlace.editMode) {
			case GUITAR:
				internalUndoState = new GuitarModeUndoState(chartData, editPlace);
				break;
			case TEMPO_MAP:
				internalUndoState = new TempoMapUndoState(chartData, text);
				break;
			case SHOWLIGHTS:
				internalUndoState = new ShowlightsUndoState(chartData);
				break;
			case VOCALS:
				internalUndoState = new VocalUndoState(chartData, editPlace, text);
				break;
			default:
				throw new RuntimeException("wrong edit mode " + editPlace.editMode);
		}

		markerPosition = chartTimeHandler.timeFractional();
	}

	private BaseUndoState(final FractionalPosition markerPosition, final UndoState internalUndoState) {
		this.internalUndoState = internalUndoState;
		this.markerPosition = markerPosition;
	}

	@Override
	public UndoState undo(final ChartData chartData, final ChartTimeHandler chartTimeHandler, final TextTab textTab,
			final EditPlace editPlace) {
		final BaseUndoState redo = new BaseUndoState(markerPosition,
				internalUndoState.undo(chartData, chartTimeHandler, textTab, editPlace));

		chartTimeHandler.nextTime(markerPosition);

		return redo;
	}
}
