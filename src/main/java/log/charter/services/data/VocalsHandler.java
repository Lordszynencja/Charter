package log.charter.services.data;

import java.util.List;

import log.charter.data.ChartData;
import log.charter.data.config.values.AudioConfig;
import log.charter.data.song.position.FractionalPosition;
import log.charter.data.song.position.fractional.IConstantFractionalPosition;
import log.charter.data.song.position.fractional.IConstantFractionalPositionWithEnd;
import log.charter.data.song.position.fractional.IConstantFractionalPositionWithEnd.ConstantFractionalPositionWithEnd;
import log.charter.data.song.position.time.ConstantPosition;
import log.charter.data.song.position.virtual.IVirtualConstantPosition;
import log.charter.data.song.vocals.Vocal;
import log.charter.data.song.vocals.Vocal.VocalFlag;
import log.charter.data.types.PositionType;
import log.charter.data.undoSystem.UndoSystem;
import log.charter.gui.CharterFrame;
import log.charter.gui.components.tabs.TextTab;
import log.charter.gui.components.tabs.selectionEditor.CurrentSelectionEditor;
import log.charter.gui.panes.songEdits.VocalPane;
import log.charter.services.data.ChartItemsHandler.Insertable;
import log.charter.services.data.fixers.ArrangementFixer;
import log.charter.services.data.selection.Selection;
import log.charter.services.data.selection.SelectionManager;
import log.charter.services.editModes.EditMode.EditPlace;
import log.charter.util.data.Fraction;

public class VocalsHandler {
	private ArrangementFixer arrangementFixer;
	private ChartData chartData;
	private CharterFrame charterFrame;
	private ChartItemsHandler chartItemsHandler;
	private ChartTimeHandler chartTimeHandler;
	private CurrentSelectionEditor currentSelectionEditor;
	private SelectionManager selectionManager;
	private TextTab textTab;
	private UndoSystem undoSystem;

	private Vocal lastVocalPlaced = null;

	public void insertVocal(final EditPlace editPlace) {
		final Insertable<Vocal> insertable = chartItemsHandler.getItemForInsert(chartData.vocals(editPlace).vocals);
		selectionManager.clear();

		if (insertable.item != null) {
			new VocalPane(insertable.itemId, insertable.item, chartData, charterFrame, selectionManager, undoSystem,
					editPlace);
			return;
		}

		final FractionalPosition vocalEndPosition = chartData.beats().getMinEndPositionAfter(insertable.position)
				.toFraction(chartData.beats()).position();

		final IConstantFractionalPositionWithEnd position = new ConstantFractionalPositionWithEnd(insertable.position,
				vocalEndPosition);
		new VocalPane(position, arrangementFixer, chartData, charterFrame, selectionManager, undoSystem, editPlace);
	}

	public void editVocals(final EditPlace editPlace) {
		final List<Selection<Vocal>> selected = selectionManager.getSelected(editPlace, PositionType.VOCAL);
		if (selected.isEmpty()) {
			return;
		}

		final Selection<Vocal> firstSelectedVocal = selected.remove(0);
		new VocalPane(firstSelectedVocal.id, firstSelectedVocal.selectable, chartData, charterFrame, selectionManager,
				undoSystem, editPlace, selected);
	}

	private void toggle(final EditPlace editPlace, final VocalFlag flag) {
		final List<Vocal> selected = selectionManager.getSelectedElements(editPlace, PositionType.VOCAL);
		if (selected.isEmpty()) {
			return;
		}

		undoSystem.addUndo(editPlace);

		for (final Vocal vocal : selected) {
			vocal.flag(vocal.flag() == flag ? VocalFlag.NONE : flag);
		}

		currentSelectionEditor.selectionChanged(false);
	}

	public void toggleWordPart(final EditPlace editPlace) {
		toggle(editPlace, VocalFlag.WORD_PART);
	}

	public void togglePhraseEnd(final EditPlace editPlace) {
		toggle(editPlace, VocalFlag.PHRASE_END);
	}

	private class LyricsFromTextPlacer {
		private String remainingText = "";
		private String line = null;
		private String word = "";
		private boolean moreThanOneWord;
		private String syllable = "";
		private boolean moreThanOneSyllable;

		private void getLine() {
			final String text = textTab.getText().strip();
			if (text.isBlank()) {
				return;
			}

			final String[] lines = text.split("\r\n|\r|\n", 2);
			line = lines[0].strip();
			if (lines.length == 2) {
				remainingText = lines[1];
			}
		}

		private void getWord() {
			final String[] words = line.split(" +", 2);
			word = words[0];
			if (words.length == 2) {
				moreThanOneWord = true;
				remainingText = words[1] + "\n" + remainingText;
			}
		}

		private void getSyllable() {
			syllable = "";
			while (word.startsWith("-") || word.startsWith("+")) {
				syllable += word.substring(0, 1);
				word = word.substring(1);
			}

			if (!word.isBlank()) {
				final String[] syllables = word.split("[-+]", 2);
				syllable += syllables[0];
				if (syllables.length == 2) {
					moreThanOneSyllable = true;
					remainingText = syllables[1] + (moreThanOneWord ? " " : "\n") + remainingText;
				}
			}
		}

		private void addVocal(final EditPlace editPlace) {
			final double currentTimeMs = chartTimeHandler.time() - AudioConfig.delay;
			IVirtualConstantPosition vocalPosition = chartData.beats()
					.getPositionFromGridClosestTo(new ConstantPosition(currentTimeMs));
			VocalFlag flag = VocalFlag.NONE;

			if (moreThanOneSyllable) {
				flag = VocalFlag.WORD_PART;
			} else if (!moreThanOneWord) {
				flag = VocalFlag.PHRASE_END;
			}

			for (final Vocal vocal : chartData.vocals(editPlace).vocals) {
				if (vocal.position().equals(vocalPosition)) {
					vocalPosition = chartData.beats().addGrid(vocalPosition, 1).toFraction(chartData.beats());
				}
			}

			final FractionalPosition start = vocalPosition.toFraction(chartData.beats()).position();
			final FractionalPosition end = start.add(new Fraction(1, 16));
			final Vocal vocal = new Vocal(start, end, syllable, flag);

			chartData.vocals(editPlace).vocals.add(vocal);
			chartData.vocals(editPlace).vocals.sort(IConstantFractionalPosition::compareTo);

			lastVocalPlaced = vocal;
		}

		public void placeSyllable(final EditPlace editPlace) {
			getLine();
			if (line == null) {
				return;
			}
			getWord();
			if (word.isBlank()) {
				return;
			}
			getSyllable();
			if (syllable.isBlank()) {
				return;
			}

			undoSystem.addUndo(editPlace);
			addVocal(editPlace);
			arrangementFixer.fixLengths(chartData.vocals(editPlace).vocals);
			textTab.setText(remainingText);
		}
	}

	public void placeLyricFromText(final EditPlace editPlace) {
		new LyricsFromTextPlacer().placeSyllable(editPlace);
	}

	public void updateEndForLastPlacedVocal() {
		if (lastVocalPlaced == null) {
			return;
		}

		final double currentTimeMs = chartTimeHandler.time() - AudioConfig.delay;
		final FractionalPosition vocalEndPosition = FractionalPosition.fromTime(chartData.beats(), currentTimeMs);

		if (vocalEndPosition.compareTo(lastVocalPlaced.endPosition()) > 0) {
			lastVocalPlaced.endPosition(vocalEndPosition);
		}
	}

	public void setEndForLastVocalPlaced() {
		if (lastVocalPlaced == null) {
			return;
		}

		final double currentTimeMs = chartTimeHandler.time() - AudioConfig.delay;
		final FractionalPosition vocalEndPosition = chartData.beats()
				.getPositionFromGridBefore(new ConstantPosition(currentTimeMs))//
				.toFraction(chartData.beats()).position();

		if (vocalEndPosition.compareTo(lastVocalPlaced.endPosition()) > 0) {
			lastVocalPlaced.endPosition(vocalEndPosition);
		}

		lastVocalPlaced = null;
	}
}
