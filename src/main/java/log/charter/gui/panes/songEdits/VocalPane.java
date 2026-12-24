package log.charter.gui.panes.songEdits;

import static log.charter.data.config.GraphicalConfig.inputSize;

import java.util.List;

import javax.swing.JCheckBox;

import log.charter.data.ChartData;
import log.charter.data.config.Localization.Label;
import log.charter.data.song.position.fractional.IConstantFractionalPositionWithEnd;
import log.charter.data.song.vocals.Vocal;
import log.charter.data.song.vocals.Vocal.VocalFlag;
import log.charter.data.types.PositionType;
import log.charter.data.undoSystem.UndoSystem;
import log.charter.gui.CharterFrame;
import log.charter.gui.components.containers.ParamsPane;
import log.charter.gui.components.simple.TextInputWithValidation;
import log.charter.services.data.fixers.ArrangementFixer;
import log.charter.services.data.selection.Selection;
import log.charter.services.data.selection.SelectionManager;
import log.charter.services.editModes.EditMode.EditPlace;

public class VocalPane extends ParamsPane {
	private static final long serialVersionUID = -4754359602173894487L;

	private String text;
	private boolean wordPart;
	private boolean phraseEnd;

	private final ArrangementFixer arrangementFixer;
	private final ChartData data;
	private final CharterFrame frame;
	private final SelectionManager selectionManager;
	private final UndoSystem undoSystem;
	private final EditPlace editPlace;

	private VocalPane(final Label label, final ArrangementFixer arrangementFixer, final ChartData chartData,
			final CharterFrame charterFrame, final SelectionManager selectionManager, final UndoSystem undoSystem,
			final EditPlace editPlace) {
		super(charterFrame, label, inputSize * 18);

		this.arrangementFixer = arrangementFixer;
		data = chartData;
		frame = charterFrame;
		this.selectionManager = selectionManager;
		this.undoSystem = undoSystem;
		this.editPlace = editPlace;
	}

	public VocalPane(final IConstantFractionalPositionWithEnd position, final ArrangementFixer arrangementFixer,
			final ChartData data, final CharterFrame frame, final SelectionManager selectionManager,
			final UndoSystem undoSystem, final EditPlace editPlace) {
		this(Label.VOCAL_PANE_CREATION, arrangementFixer, data, frame, selectionManager, undoSystem, editPlace);

		text = "";
		wordPart = false;
		phraseEnd = false;

		createElementsAndShow(() -> createAndExit(position));
	}

	public VocalPane(final int id, final Vocal vocal, final ChartData data, final CharterFrame frame,
			final SelectionManager selectionManager, final UndoSystem undoSystem, final EditPlace editPlace) {
		this(Label.VOCAL_PANE_EDIT, null, data, frame, selectionManager, undoSystem, editPlace);

		text = vocal.text();
		wordPart = vocal.flag() == VocalFlag.WORD_PART;
		phraseEnd = vocal.flag() == VocalFlag.PHRASE_END;

		createElementsAndShow(() -> saveAndExit(id, vocal));
	}

	public VocalPane(final int id, final Vocal vocal, final ChartData data, final CharterFrame frame,
			final SelectionManager selectionManager, final UndoSystem undoSystem, final EditPlace editPlace,
			final List<Selection<Vocal>> remainingVocals) {
		this(Label.VOCAL_PANE_EDIT, null, data, frame, selectionManager, undoSystem, editPlace);

		text = vocal.text();
		wordPart = vocal.flag() == VocalFlag.WORD_PART;
		phraseEnd = vocal.flag() == VocalFlag.PHRASE_END;

		createElementsAndShow(() -> saveAndExit(id, vocal, remainingVocals));
	}

	private void createElementsAndShow(final Runnable onSave) {
		final TextInputWithValidation input = addStringConfigValue(0, inputSize, inputSize * 7 / 2,
				Label.VOCAL_PANE_LYRIC, text, inputSize * 10, null, val -> text = val, true);
		input.setCaretPosition(text.length());

		addConfigCheckbox(1, inputSize, inputSize * 7 / 2, Label.VOCAL_PANE_WORD_PART, wordPart, val -> {
			wordPart = val;

			phraseEnd = false;
			final JCheckBox phraseEndCheckbox = (JCheckBox) getPart(5);
			phraseEndCheckbox.setSelected(false);
			phraseEndCheckbox.setEnabled(!val);
		});

		addConfigCheckbox(2, inputSize, inputSize * 7 / 2, Label.VOCAL_PANE_PHRASE_END, phraseEnd, val -> {
			phraseEnd = val;

			wordPart = false;
			final JCheckBox wordPartCheckbox = (JCheckBox) getPart(3);
			wordPartCheckbox.setSelected(false);
			wordPartCheckbox.setEnabled(!val);
		});

		this.setOnFinish(onSave, null);
		addDefaultFinish(4);
	}

	private VocalFlag flag() {
		return phraseEnd ? VocalFlag.PHRASE_END : wordPart ? VocalFlag.WORD_PART : VocalFlag.NONE;
	}

	private void createAndExit(final IConstantFractionalPositionWithEnd position) {
		if (text == null || "".equals(text)) {
			return;
		}

		undoSystem.addUndo(editPlace);
		selectionManager.clear();

		final int vocalId = data.vocals(editPlace).insertVocal(position, text, flag());
		arrangementFixer.fixLengths(data.vocals(editPlace).vocals);
		selectionManager.addSelection(editPlace, PositionType.VOCAL, vocalId);
	}

	private void changeValues(final Vocal vocal) {
		if (vocal.text().equals(text) && vocal.flag() == flag()) {
			return;
		}

		undoSystem.addUndo(editPlace);
		vocal.flag(flag());
		vocal.text(text);
	}

	private void saveAndExit(final int id, final Vocal vocal) {
		if (text == null || "".equals(text)) {
			undoSystem.addUndo(editPlace);
			data.vocals(editPlace).removeNote(id);
			selectionManager.clear();
			return;
		}

		changeValues(vocal);
	}

	private void showNewWindow(final List<Selection<Vocal>> remainingVocals) {
		final Selection<Vocal> nextSelectedVocal = remainingVocals.remove(0);
		new VocalPane(nextSelectedVocal.id, nextSelectedVocal.selectable, data, frame, selectionManager, undoSystem,
				editPlace, remainingVocals);
	}

	private void saveAndExit(final int id, final Vocal vocal, final List<Selection<Vocal>> remainingVocals) {
		if (text == null || "".equals(text)) {
			undoSystem.addUndo(editPlace);
			data.vocals(editPlace).removeNote(id);
			return;
		}

		changeValues(vocal);

		if (!remainingVocals.isEmpty()) {
			showNewWindow(remainingVocals);
		}
	}

}
