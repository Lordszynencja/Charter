package log.charter.gui.panes.songEdits;

import static log.charter.gui.components.utils.TextInputSelectAllOnFocus.addSelectTextOnFocus;

import java.util.List;

import javax.swing.JTextField;

import log.charter.data.ChartData;
import log.charter.data.config.Localization.Label;
import log.charter.data.song.Beat;
import log.charter.data.song.BeatsMap;
import log.charter.data.undoSystem.UndoSystem;
import log.charter.gui.CharterFrame;
import log.charter.gui.components.containers.ParamsPane;
import log.charter.gui.components.utils.validators.IntValueValidator;
import log.charter.services.editModes.EditMode.EditPlace;

public class AddBeatsAtTheStartPane extends ParamsPane {
	private static final long serialVersionUID = -4754359602173894487L;

	private final ChartData chartData;
	private final UndoSystem undoSystem;

	private final EditPlace editPlace;

	private int beatsToGenerate = 4;

	public AddBeatsAtTheStartPane(final ChartData chartData, final CharterFrame charterFrame,
			final UndoSystem undoSystem, final EditPlace editPlace) {
		super(charterFrame, Label.ADD_BEATS_PANE, 300);
		this.chartData = chartData;
		this.undoSystem = undoSystem;

		this.editPlace = editPlace;

		addLabel(0, 20, Label.ADD_BEATS_AMOUNT, 0);

		addIntConfigValue(1, 20, 0, null, beatsToGenerate, 100, //
				new IntValueValidator(1, 100), v -> beatsToGenerate = v, false);
		final JTextField input = (JTextField) getPart(-1);
		addSelectTextOnFocus(input);

		setOnFinish(this::saveAndExit, null);
		addDefaultFinish(3);
	}

	private void saveAndExit() {
		undoSystem.addUndo(editPlace);

		final BeatsMap beatsMap = chartData.songChart.beatsMap;
		final List<Beat> beats = beatsMap.beats;
		final Beat firstBeat = beats.get(0);
		final double bpm = beatsMap.findBPM(firstBeat, 0);

		final double firstBeatPosition = firstBeat.position();
		for (int i = 0; i < beatsToGenerate; i++) {
			final double position = firstBeatPosition - ((1 + i) * 60_000 / bpm);
			if (position >= 0) {
				final Beat beat = new Beat(position, firstBeat.beatsInMeasure, firstBeat.noteDenominator, false);
				beats.add(0, beat);
			}
		}

		beatsMap.fixFirstBeatInMeasures();
		chartData.songChart.moveContent(beatsToGenerate);
	}
}
