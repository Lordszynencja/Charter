package log.charter.data.undoSystem;

import log.charter.data.ChartData;
import log.charter.data.song.vocals.VocalPath;
import log.charter.gui.components.tabs.TextTab;
import log.charter.services.data.ChartTimeHandler;
import log.charter.services.editModes.EditMode.EditPlace;

public class VocalUndoState extends UndoState {
	private final int vocalPathId;
	private final VocalPath vocals;
	private final String text;

	private VocalUndoState(final ChartData data, final EditPlace editPlace, final String text, final boolean fromUndo) {
		final VocalPath tmpVocals = data.vocals(editPlace);
		vocalPathId = editPlace.vocalsId;
		vocals = fromUndo ? tmpVocals : new VocalPath(tmpVocals);
		this.text = text;
	}

	public VocalUndoState(final int vocalPathId, final VocalPath vocalPath, final String text) {
		this.vocalPathId = vocalPathId;
		vocals = new VocalPath(vocalPath);
		this.text = text;
	}

	public VocalUndoState(final ChartData data, final EditPlace editPlace, final String text) {
		this(data, editPlace, text, false);
	}

	@Override
	public VocalUndoState undo(final ChartData data, final ChartTimeHandler chartTimeHandler, final TextTab textTab,
			final EditPlace editPlace) {
		final VocalUndoState redo = new VocalUndoState(data, editPlace, textTab.getText(), true);

		if (data.songChart.vocalPaths.size() > vocalPathId) {
			data.songChart.vocalPaths.set(vocalPathId, vocals);
		}

		textTab.setText(text);

		return redo;
	}
}