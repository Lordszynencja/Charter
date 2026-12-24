package log.charter.services.data.copy.data;

import java.util.List;

import com.thoughtworks.xstream.annotations.XStreamAlias;

import log.charter.data.ChartData;
import log.charter.data.song.position.FractionalPosition;
import log.charter.data.types.PositionType;
import log.charter.services.data.copy.data.positions.CopiedToneChange;
import log.charter.services.data.selection.SelectionManager;
import log.charter.services.editModes.EditMode.EditPlace;

@XStreamAlias("toneChangesCopyData")
public class ToneChangesCopyData implements ICopyData {
	public final List<CopiedToneChange> toneChanges;

	public ToneChangesCopyData(final List<CopiedToneChange> toneChanges) {
		this.toneChanges = toneChanges;
	}

	@Override
	public PositionType type() {
		return PositionType.TONE_CHANGE;
	}

	@Override
	public boolean isEmpty() {
		return toneChanges.isEmpty();
	}

	@Override
	public void paste(final ChartData chartData, final SelectionManager selectionManager, final EditPlace editPlace,
			final FractionalPosition basePosition) {
		ICopyData.simplePasteFractional(chartData, selectionManager, editPlace, PositionType.TONE_CHANGE, basePosition,
				toneChanges);
	}

}
